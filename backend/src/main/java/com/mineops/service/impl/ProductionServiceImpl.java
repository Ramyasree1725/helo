package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.ProductionStatus;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.IdentityRepositories.MiningSiteRepo;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.service.ProductionService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductionServiceImpl implements ProductionService {
    private final ProductionRecordRepo prodRepo;
    private final ProductionTargetRepo targetRepo;
    private final MiningSiteRepo siteRepo;
    private final MineralRepo mineralRepo;
    private final ResourceRecordRepo resourceRecordRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionRecordDto> listProduction(Long siteId, Pageable pageable) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        Page<ProductionRecordEntity> page = eff != null ? prodRepo.findByMiningSiteId(eff, pageable) : prodRepo.findAll(pageable);
        return page.map(MineOpsMapper::toProductionDto);
    }

    @Override
    public ProductionRecordDto recordProduction(ProductionRequest req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Mining site not found"));
        MineralEntity mineral = mineralRepo.findById(req.mineralId()).orElseThrow(() -> new ResourceNotFoundException("Mineral not found"));

        BigDecimal variance = req.actualQuantity().subtract(req.plannedQuantity());
        String ref = "PROD-" + req.productionDate().toString().replace("-", "") + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        ProductionRecordEntity saved = prodRepo.save(ProductionRecordEntity.builder()
            .productionRef(ref)
            .miningSite(site)
            .mineral(mineral)
            .productionDate(req.productionDate())
            .shiftName(req.shiftName())
            .plannedQuantity(req.plannedQuantity())
            .actualQuantity(req.actualQuantity())
            .varianceQuantity(variance)
            .measurementUnit(mineral.getMeasurementUnit())
            .recordedBy(validators.currentUsername())
            .remarks(req.remarks())
            .status(ProductionStatus.SUBMITTED)
            .build());
        auditHelper.record("CREATE_PRODUCTION", "PRODUCTION_RECORD", saved.getId().toString(), null, ref + " actual=" + req.actualQuantity());
        return MineOpsMapper.toProductionDto(saved);
    }

    @Override
    public ProductionRecordDto updateProductionStatus(Long id, ProductionStatus status) {
        ProductionRecordEntity rec = prodRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Production record not found"));
        validators.enforceSiteAccessIfScoped(rec.getMiningSite().getId());
        if (rec.getStatus() == ProductionStatus.APPROVED || rec.getStatus() == ProductionStatus.REJECTED) {
            throw new ConflictException("Closed production records cannot be overwritten: " + rec.getProductionRef());
        }
        String prev = rec.getStatus().name();
        rec.setStatus(status);
        rec.setApprovedBy(validators.currentUsername());
        ProductionRecordEntity saved = prodRepo.save(rec);
        if (status == ProductionStatus.APPROVED) {
            resourceRecordRepo.findByMiningSiteId(rec.getMiningSite().getId()).stream()
                .filter(rr -> rr.getMineral().getId().equals(rec.getMineral().getId()))
                .findFirst()
                .ifPresent(rr -> {
                    rr.setRecordedProductionQty(rr.getRecordedProductionQty().add(rec.getActualQuantity()));
                    resourceRecordRepo.save(rr);
                });
        }
        auditHelper.record("APPROVE_PRODUCTION", "PRODUCTION_RECORD", id.toString(), prev, status.name());
        return MineOpsMapper.toProductionDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductionTargetDto> listTargets() {
        Long eff = validators.resolveEffectiveSiteFilter(null);
        return targetRepo.findAll().stream()
            .filter(t -> eff == null || t.getMiningSite().getId().equals(eff))
            .map(MineOpsMapper::toTargetDto)
            .toList();
    }

    @Override
    public ProductionTargetDto createTarget(ProductionTargetRequest req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        MineralEntity mineral = mineralRepo.findById(req.mineralId()).orElseThrow(() -> new ResourceNotFoundException("Mineral not found"));
        ProductionTargetEntity saved = targetRepo.save(ProductionTargetEntity.builder()
            .miningSite(site)
            .mineral(mineral)
            .targetMonth(req.targetMonth())
            .targetQuantity(req.targetQuantity())
            .measurementUnit(req.measurementUnit())
            .build());
        auditHelper.record("CREATE_TARGET", "PRODUCTION_TARGET", saved.getId().toString(), null, req.targetMonth() + ": " + req.targetQuantity());
        return MineOpsMapper.toTargetDto(saved);
    }
}
