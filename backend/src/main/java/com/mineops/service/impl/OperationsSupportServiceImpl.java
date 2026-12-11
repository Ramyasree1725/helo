package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.*;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.FinanceAuditRepositories.*;
import com.mineops.repository.IdentityRepositories.*;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.repository.SupplyChainRepositories.*;
import com.mineops.repository.WorkforceComplianceRepositories.*;
import com.mineops.service.OperationsSupportService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OperationsSupportServiceImpl implements OperationsSupportService {
    private final TransportVehicleRepo vehicleRepo;
    private final DispatchRecordRepo dispatchRepo;
    private final ExpenseRepo expenseRepo;
    private final BudgetRepo budgetRepo;
    private final InvoiceRepo invoiceRepo;
    private final DocumentRepo documentRepo;
    private final AuditLogRepo auditLogRepo;
    private final MiningSiteRepo siteRepo;
    private final DepartmentRepo departmentRepo;
    private final EmployeeRepo employeeRepo;
    private final EquipmentRepo equipmentRepo;
    private final MaintenanceRequestRepo maintReqRepo;
    private final ProductionRecordRepo prodRepo;
    private final ProductionTargetRepo targetRepo;
    private final InventoryRepo inventoryRepo;
    private final PurchaseRequestRepo prRepo;
    private final SafetyIncidentRepo incidentRepo;
    private final EnvironmentalRecordRepo envRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<TransportVehicleDto> listVehicles() {
        return vehicleRepo.findAll().stream().map(MineOpsMapper::toVehicleDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DispatchDto> listDispatches(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<DispatchRecordEntity> list = eff != null ? dispatchRepo.findByMiningSiteId(eff) : dispatchRepo.findAll();
        return list.stream().map(MineOpsMapper::toDispatchDto).toList();
    }

    @Override
    public DispatchDto createDispatch(DispatchCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        TransportVehicleEntity vehicle = vehicleRepo.findById(req.vehicleId()).orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        DispatchRecordEntity saved = dispatchRepo.save(DispatchRecordEntity.builder()
            .dispatchNumber("DSP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .vehicle(vehicle)
            .mineralName(req.mineralName())
            .quantityTons(req.quantityTons())
            .destination(req.destination())
            .dispatchDate(req.dispatchDate())
            .transportExpense(req.transportExpense())
            .status(DispatchStatus.SCHEDULED)
            .build());
        if (req.transportExpense().compareTo(BigDecimal.ZERO) > 0) {
            createExpense(new ExpenseCreate(site.getId(), ExpenseCategory.TRANSPORTATION, req.transportExpense(), req.dispatchDate(), "Transport dispatch " + saved.getDispatchNumber() + " to " + req.destination()));
        }
        auditHelper.record("CREATE_DISPATCH", "DISPATCH_RECORD", saved.getId().toString(), null, saved.getDispatchNumber());
        return MineOpsMapper.toDispatchDto(saved);
    }

    @Override
    public DispatchDto updateDispatchStatus(Long id, DispatchStatus status) {
        DispatchRecordEntity d = dispatchRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Dispatch record not found"));
        String prev = d.getStatus().name();
        d.setStatus(status);
        DispatchRecordEntity saved = dispatchRepo.save(d);
        auditHelper.record("UPDATE_DISPATCH", "DISPATCH_RECORD", id.toString(), prev, status.name());
        return MineOpsMapper.toDispatchDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDto> listExpenses(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<ExpenseEntity> list = eff != null ? expenseRepo.findByMiningSiteId(eff) : expenseRepo.findAll();
        return list.stream().map(MineOpsMapper::toExpenseDto).toList();
    }

    @Override
    public ExpenseDto createExpense(ExpenseCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        ExpenseEntity saved = expenseRepo.save(ExpenseEntity.builder()
            .expenseCode("EXP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .category(req.category())
            .amount(req.amount())
            .expenseDate(req.expenseDate())
            .description(req.description())
            .recordedBy(validators.currentUsername())
            .build());
        budgetRepo.findFirstByMiningSiteIdAndCategoryOrderByIdDesc(site.getId(), req.category())
            .ifPresent(b -> {
                b.setUtilizedAmount(b.getUtilizedAmount().add(req.amount()));
                budgetRepo.save(b);
            });
        auditHelper.record("CREATE_EXPENSE", "EXPENSE", saved.getId().toString(), null, saved.getExpenseCode() + " $" + req.amount());
        return MineOpsMapper.toExpenseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetDto> listBudgets(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<BudgetEntity> list = eff != null ? budgetRepo.findByMiningSiteId(eff) : budgetRepo.findAll();
        return list.stream().map(MineOpsMapper::toBudgetDto).toList();
    }

    @Override
    public BudgetDto createBudget(BudgetCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        BudgetEntity saved = budgetRepo.save(BudgetEntity.builder()
            .miningSite(site)
            .fiscalPeriod(req.fiscalPeriod())
            .category(req.category())
            .allocatedAmount(req.allocatedAmount())
            .utilizedAmount(BigDecimal.ZERO)
            .build());
        auditHelper.record("CREATE_BUDGET", "BUDGET", saved.getId().toString(), null, req.fiscalPeriod() + " $" + req.allocatedAmount());
        return MineOpsMapper.toBudgetDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> listInvoices(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<InvoiceEntity> list = eff != null ? invoiceRepo.findByMiningSiteId(eff) : invoiceRepo.findAll();
        return list.stream().map(MineOpsMapper::toInvoiceDto).toList();
    }

    @Override
    public InvoiceDto createInvoice(InvoiceCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        InvoiceEntity saved = invoiceRepo.save(InvoiceEntity.builder()
            .invoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .vendorOrParty(req.vendorOrParty())
            .miningSite(site)
            .amount(req.amount())
            .invoiceDate(req.invoiceDate())
            .dueDate(req.dueDate())
            .status(InvoiceStatus.PENDING)
            .build());
        auditHelper.record("CREATE_INVOICE", "INVOICE", saved.getId().toString(), null, saved.getInvoiceNumber());
        return MineOpsMapper.toInvoiceDto(saved);
    }

    @Override
    public InvoiceDto updateInvoiceStatus(Long id, InvoiceStatus status) {
        InvoiceEntity inv = invoiceRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        String prev = inv.getStatus().name();
        inv.setStatus(status);
        InvoiceEntity saved = invoiceRepo.save(inv);
        auditHelper.record("UPDATE_INVOICE", "INVOICE", id.toString(), prev, status.name());
        return MineOpsMapper.toInvoiceDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> listDocuments() {
        return documentRepo.findAll().stream().map(MineOpsMapper::toDocumentDto).toList();
    }

    @Override
    public DocumentDto uploadDocument(DocumentCreate req) {
        DocumentEntity saved = documentRepo.save(DocumentEntity.builder()
            .documentCode("DOC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .title(req.title())
            .category(req.category())
            .associatedEntityType(req.associatedEntityType())
            .associatedEntityId(req.associatedEntityId())
            .fileName(req.fileName())
            .versionNumber(1)
            .expiryDate(req.expiryDate())
            .status(DocumentStatus.PENDING_APPROVAL)
            .uploadedBy(validators.currentUsername())
            .build());
        auditHelper.record("UPLOAD_DOCUMENT", "DOCUMENT", saved.getId().toString(), null, saved.getDocumentCode());
        return MineOpsMapper.toDocumentDto(saved);
    }

    @Override
    public DocumentDto approveDocument(Long id, DocumentStatus status) {
        DocumentEntity doc = documentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        doc.setStatus(status);
        doc.setApprovedBy(validators.currentUsername());
        return MineOpsMapper.toDocumentDto(documentRepo.save(doc));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogDto> listAuditLogs() {
        return auditLogRepo.findTop150ByOrderByCreatedAtDesc().stream().map(MineOpsMapper::toAuditDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> buildExecutiveDashboard(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<MiningSiteEntity> sites = siteRepo.findAll();
        List<EmployeeEntity> employees = employeeRepo.findAll().stream()
            .filter(e -> eff == null || e.getAssignedSite().getId().equals(eff)).toList();
        List<EquipmentEntity> equipment = eff != null ? equipmentRepo.findByAssignedSiteId(eff) : equipmentRepo.findAll();
        List<ProductionRecordEntity> prod = eff != null ? prodRepo.findByMiningSiteId(eff) : prodRepo.findAll();
        List<InventoryEntity> inv = eff != null ? inventoryRepo.findByWarehouseMiningSiteId(eff) : inventoryRepo.findAll();
        List<PurchaseRequestEntity> prs = eff != null ? prRepo.findByMiningSiteId(eff) : prRepo.findAll();
        List<MaintenanceRequestEntity> mrs = eff != null ? maintReqRepo.findByEquipmentAssignedSiteId(eff) : maintReqRepo.findAll();
        List<ExpenseEntity> expenses = eff != null ? expenseRepo.findByMiningSiteId(eff) : expenseRepo.findAll();
        List<SafetyIncidentEntity> incidents = eff != null ? incidentRepo.findByMiningSiteId(eff) : incidentRepo.findAll();
        List<EnvironmentalRecordEntity> envs = eff != null ? envRepo.findByMiningSiteId(eff) : envRepo.findAll();

        BigDecimal totalPlanned = prod.stream().map(ProductionRecordEntity::getPlannedQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalActual = prod.stream().map(ProductionRecordEntity::getActualQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal achievementPct = totalPlanned.compareTo(BigDecimal.ZERO) > 0
            ? totalActual.multiply(BigDecimal.valueOf(100)).divide(totalPlanned, 1, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        int totalInventoryUnits = inv.stream().mapToInt(InventoryEntity::getQuantityOnHand).sum();
        BigDecimal totalExpense = expenses.stream().map(ExpenseEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long openSafety = incidents.stream().filter(i -> i.getStatus() != IncidentStatus.CLOSED && i.getStatus() != IncidentStatus.RESOLVED).count();
        long envNonCompliant = envs.stream().filter(e -> e.getApprovalStatus() == EnvApprovalStatus.NON_COMPLIANT_ACTION_REQUIRED).count();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalMiningSites", sites.size());
        kpis.put("activeMiningSites", sites.stream().filter(s -> s.getOperationalStatus() == SiteStatus.ACTIVE).count());
        kpis.put("totalEmployees", employees.size());
        kpis.put("totalEquipment", equipment.size());
        kpis.put("availableEquipment", equipment.stream().filter(e -> e.getCurrentStatus() == EquipmentStatus.AVAILABLE || e.getCurrentStatus() == EquipmentStatus.IN_OPERATION).count());
        kpis.put("equipmentUnderMaintenance", equipment.stream().filter(e -> e.getCurrentStatus() == EquipmentStatus.UNDER_MAINTENANCE).count());
        kpis.put("dailyProductionQty", prod.stream().limit(3).map(ProductionRecordEntity::getActualQuantity).reduce(BigDecimal.ZERO, BigDecimal::add));
        kpis.put("monthlyProductionQty", totalActual);
        kpis.put("productionAchievementPct", achievementPct);
        kpis.put("totalMaterialInventory", totalInventoryUnits);
        kpis.put("pendingPurchaseRequests", prs.stream().filter(p -> p.getStatus() == PurchaseRequestStatus.SUBMITTED).count());
        kpis.put("operationalExpenses", totalExpense);
        kpis.put("pendingMaintenanceRequests", mrs.stream().filter(m -> m.getStatus() != MaintenanceStatus.COMPLETED && m.getStatus() != MaintenanceStatus.REJECTED).count());
        kpis.put("openSafetyObservations", openSafety);
        kpis.put("environmentalStatus", envNonCompliant == 0 ? "COMPLIANT" : envNonCompliant + " ACTION_REQ");

        DateTimeFormatter ym = DateTimeFormatter.ofPattern("yyyy-MM");
        List<Map<String, Object>> monthlyProduction = prod.stream()
            .collect(Collectors.groupingBy(p -> p.getProductionDate().format(ym), TreeMap::new, Collectors.reducing(BigDecimal.ZERO, ProductionRecordEntity::getActualQuantity, BigDecimal::add)))
            .entrySet().stream().map(e -> Map.<String, Object>of("month", e.getKey(), "actual", e.getValue())).toList();

        List<Map<String, Object>> siteProduction = prod.stream()
            .collect(Collectors.groupingBy(p -> p.getMiningSite().getSiteName(), Collectors.reducing(BigDecimal.ZERO, ProductionRecordEntity::getActualQuantity, BigDecimal::add)))
            .entrySet().stream().map(e -> Map.<String, Object>of("site", e.getKey(), "quantity", e.getValue())).toList();

        List<Map<String, Object>> equipmentUtil = equipment.stream()
            .collect(Collectors.groupingBy(e -> e.getCategory().getName(), Collectors.averagingDouble(e -> e.getUtilizationPercent().doubleValue())))
            .entrySet().stream().map(e -> Map.<String, Object>of("category", e.getKey(), "utilization", Math.round(e.getValue() * 10.0) / 10.0)).toList();

        List<Map<String, Object>> monthlyExpenses = expenses.stream()
            .collect(Collectors.groupingBy(ex -> ex.getCategory().name(), Collectors.reducing(BigDecimal.ZERO, ExpenseEntity::getAmount, BigDecimal::add)))
            .entrySet().stream().map(e -> Map.<String, Object>of("category", e.getKey(), "amount", e.getValue())).toList();

        List<Map<String, Object>> workforceByDept = employees.stream()
            .collect(Collectors.groupingBy(emp -> emp.getDepartment().getName(), Collectors.counting()))
            .entrySet().stream().map(e -> Map.<String, Object>of("department", e.getKey(), "count", e.getValue())).toList();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("kpis", kpis);
        out.put("monthlyProduction", monthlyProduction);
        out.put("siteProduction", siteProduction);
        out.put("equipmentUtilization", equipmentUtil);
        out.put("expensesByCategory", monthlyExpenses);
        out.put("workforceByDepartment", workforceByDept);
        out.put("recentActivities", auditLogRepo.findTop150ByOrderByCreatedAtDesc().stream().limit(8).map(MineOpsMapper::toAuditDto).toList());
        return out;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportProductionCsv(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<ProductionRecordEntity> rows = eff != null ? prodRepo.findByMiningSiteId(eff) : prodRepo.findAll();
        StringBuilder sb = new StringBuilder("Ref,Site,Mineral,Date,Shift,Planned,Actual,Variance,Unit,Status\n");
        for (ProductionRecordEntity p : rows) {
            sb.append(p.getProductionRef()).append(",")
              .append(p.getMiningSite().getSiteCode()).append(",")
              .append(p.getMineral().getMineralName()).append(",")
              .append(p.getProductionDate()).append(",")
              .append(p.getShiftName()).append(",")
              .append(p.getPlannedQuantity()).append(",")
              .append(p.getActualQuantity()).append(",")
              .append(p.getVarianceQuantity()).append(",")
              .append(p.getMeasurementUnit()).append(",")
              .append(p.getStatus()).append("\n");
        }
        return sb.toString();
    }
}
