package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.EquipmentStatus;
import com.mineops.enums.ExpenseCategory;
import com.mineops.enums.MaintenanceStatus;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.FinanceAuditRepositories.ExpenseRepo;
import com.mineops.repository.IdentityRepositories.MiningSiteRepo;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.service.EquipmentAndMaintenanceService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class EquipmentAndMaintenanceServiceImpl implements EquipmentAndMaintenanceService {
    private final EquipmentCategoryRepo categoryRepo;
    private final EquipmentRepo equipmentRepo;
    private final MaintenanceRequestRepo maintReqRepo;
    private final MaintenanceRecordRepo maintRecordRepo;
    private final MiningSiteRepo siteRepo;
    private final ExpenseRepo expenseRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentCategoryDto> listCategories() {
        return categoryRepo.findAll().stream()
            .map(c -> new EquipmentCategoryDto(c.getId(), c.getName(), c.getDescription()))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentDto> listEquipment(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<EquipmentEntity> list = eff != null ? equipmentRepo.findByAssignedSiteId(eff) : equipmentRepo.findAll();
        return list.stream().map(MineOpsMapper::toEquipmentDto).toList();
    }

    @Override
    public EquipmentDto createEquipment(EquipmentRequest req) {
        validators.enforceSiteAccessIfScoped(req.assignedSiteId());
        if (equipmentRepo.existsByEquipmentCode(req.equipmentCode())) {
            throw new ConflictException("Equipment ID/code already exists: " + req.equipmentCode());
        }
        if (equipmentRepo.existsBySerialNumber(req.serialNumber())) {
            throw new ConflictException("Serial number already registered: " + req.serialNumber());
        }
        EquipmentCategoryEntity cat = categoryRepo.findById(req.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Equipment category not found"));
        MiningSiteEntity site = siteRepo.findById(req.assignedSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));

        EquipmentEntity saved = equipmentRepo.save(EquipmentEntity.builder()
            .equipmentCode(req.equipmentCode())
            .equipmentName(req.equipmentName())
            .category(cat)
            .manufacturer(req.manufacturer())
            .model(req.model())
            .serialNumber(req.serialNumber())
            .purchaseDate(req.purchaseDate())
            .purchaseValue(req.purchaseValue())
            .assignedSite(site)
            .currentStatus(EquipmentStatus.AVAILABLE)
            .warrantyExpiry(req.warrantyExpiry())
            .utilizationPercent(req.utilizationPercent() != null ? req.utilizationPercent() : BigDecimal.valueOf(78.00))
            .build());
        auditHelper.record("REGISTER_EQUIPMENT", "EQUIPMENT", saved.getId().toString(), null, saved.getEquipmentCode() + " @ " + site.getSiteCode());
        return MineOpsMapper.toEquipmentDto(saved);
    }

    @Override
    public EquipmentDto updateStatus(Long id, EquipmentStatus status) {
        EquipmentEntity eq = equipmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));
        validators.enforceSiteAccessIfScoped(eq.getAssignedSite().getId());
        String prev = eq.getCurrentStatus().name();
        eq.setCurrentStatus(status);
        EquipmentEntity saved = equipmentRepo.save(eq);
        auditHelper.record("UPDATE_EQUIPMENT_STATUS", "EQUIPMENT", id.toString(), prev, status.name());
        return MineOpsMapper.toEquipmentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> listMaintenanceRequests(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<MaintenanceRequestEntity> list = eff != null ? maintReqRepo.findByEquipmentAssignedSiteId(eff) : maintReqRepo.findAll();
        return list.stream().map(MineOpsMapper::toMaintenanceDto).toList();
    }

    @Override
    public MaintenanceRequestDto createMaintenanceRequest(MaintenanceRequestCreate req) {
        EquipmentEntity eq = equipmentRepo.findById(req.equipmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Maintenance request must reference registered equipment"));
        validators.enforceSiteAccessIfScoped(eq.getAssignedSite().getId());
        String num = "MNT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        MaintenanceRequestEntity saved = maintReqRepo.save(MaintenanceRequestEntity.builder()
            .requestNumber(num)
            .equipment(eq)
            .description(req.description())
            .priority(req.priority())
            .technicianName(req.technicianName())
            .scheduledDate(req.scheduledDate() != null ? req.scheduledDate() : LocalDate.now().plusDays(1))
            .estimatedCost(req.estimatedCost() != null ? req.estimatedCost() : BigDecimal.ZERO)
            .status(MaintenanceStatus.REQUESTED)
            .requestedBy(validators.currentUsername())
            .build());
        auditHelper.record("CREATE_MAINT_REQUEST", "MAINTENANCE_REQUEST", saved.getId().toString(), null, num + " eq=" + eq.getEquipmentCode());
        return MineOpsMapper.toMaintenanceDto(saved);
    }

    @Override
    public MaintenanceRequestDto transitionMaintenance(Long id, MaintenanceActionDto action) {
        MaintenanceRequestEntity mr = maintReqRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found"));
        EquipmentEntity eq = mr.getEquipment();
        validators.enforceSiteAccessIfScoped(eq.getAssignedSite().getId());
        if (mr.getStatus() == MaintenanceStatus.COMPLETED || mr.getStatus() == MaintenanceStatus.REJECTED) {
            throw new ConflictException("Closed maintenance request cannot be modified");
        }
        String prev = mr.getStatus().name();
        mr.setStatus(action.status());
        if (action.technicianName() != null && !action.technicianName().isBlank()) {
            mr.setTechnicianName(action.technicianName());
        }
        if (action.status() == MaintenanceStatus.APPROVED || action.status() == MaintenanceStatus.REJECTED || action.status() == MaintenanceStatus.COMPLETED) {
            mr.setApprovedBy(validators.currentUsername());
        }
        if (action.status() == MaintenanceStatus.IN_PROGRESS) {
            eq.setCurrentStatus(EquipmentStatus.UNDER_MAINTENANCE);
            equipmentRepo.save(eq);
        } else if (action.status() == MaintenanceStatus.COMPLETED) {
            eq.setCurrentStatus(EquipmentStatus.AVAILABLE);
            equipmentRepo.save(eq);
            BigDecimal cost = action.actualCost() != null ? action.actualCost() : (mr.getEstimatedCost() != null ? mr.getEstimatedCost() : BigDecimal.ZERO);
            maintRecordRepo.save(MaintenanceRecordEntity.builder()
                .maintenanceRequest(mr)
                .equipment(eq)
                .serviceSummary(action.serviceSummary() != null ? action.serviceSummary() : "Completed scheduled service")
                .technicianName(mr.getTechnicianName() != null ? mr.getTechnicianName() : validators.currentUsername())
                .actualCost(cost)
                .completedAt(LocalDateTime.now())
                .build());
            if (cost.compareTo(BigDecimal.ZERO) > 0) {
                expenseRepo.save(ExpenseEntity.builder()
                    .expenseCode("EXP-MNT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                    .miningSite(eq.getAssignedSite())
                    .category(ExpenseCategory.MAINTENANCE)
                    .amount(cost)
                    .expenseDate(LocalDate.now())
                    .description("Maintenance completion for " + eq.getEquipmentCode() + " (" + mr.getRequestNumber() + ")")
                    .recordedBy(validators.currentUsername())
                    .build());
            }
        }
        MaintenanceRequestEntity saved = maintReqRepo.save(mr);
        auditHelper.record("UPDATE_MAINTENANCE", "MAINTENANCE_REQUEST", id.toString(), prev, action.status().name());
        return MineOpsMapper.toMaintenanceDto(saved);
    }
}
