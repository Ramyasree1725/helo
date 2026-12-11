package com.mineops.mapper;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;

public class MineOpsMapper {
    public static AuthUserDto toUserDto(UserEntity u) {
        return new AuthUserDto(
            u.getId(), u.getFullName(), u.getEmail(),
            u.getRoles().stream().map(r -> r.getName().name()).sorted().toList(),
            u.getAssignedSiteId(), u.getActive()
        );
    }

    public static MiningSiteDto toSiteDto(MiningSiteEntity s) {
        return new MiningSiteDto(s.getId(), s.getSiteCode(), s.getSiteName(), s.getSiteAddress(), s.getMiningCategory(), s.getSiteManagerName(), s.getRegistrationDetails(), s.getOperationalStatus(), s.getEstablishmentDate(), s.getContactInfo());
    }

    public static DepartmentDto toDepartmentDto(DepartmentEntity d) {
        return new DepartmentDto(d.getId(), d.getCode(), d.getName(), d.getSite().getId(), d.getSite().getSiteName(), d.getHeadName());
    }

    public static MineralDto toMineralDto(MineralEntity m) {
        return new MineralDto(m.getId(), m.getResourceCode(), m.getMineralName(), m.getMineralCategory(), m.getMeasurementUnit(), m.getClassification());
    }

    public static ResourceRecordDto toResourceRecordDto(ResourceRecordEntity r) {
        return new ResourceRecordDto(r.getId(), r.getMiningSite().getId(), r.getMiningSite().getSiteName(), r.getMineral().getId(), r.getMineral().getMineralName(), r.getEstimatedQuantity(), r.getRecordedProductionQty(), r.getRecordStatus());
    }

    public static ProductionRecordDto toProductionDto(ProductionRecordEntity p) {
        return new ProductionRecordDto(p.getId(), p.getProductionRef(), p.getMiningSite().getId(), p.getMiningSite().getSiteName(), p.getMineral().getId(), p.getMineral().getMineralName(), p.getProductionDate(), p.getShiftName(), p.getPlannedQuantity(), p.getActualQuantity(), p.getVarianceQuantity(), p.getMeasurementUnit(), p.getRecordedBy(), p.getApprovedBy(), p.getRemarks(), p.getStatus());
    }

    public static ProductionTargetDto toTargetDto(ProductionTargetEntity t) {
        return new ProductionTargetDto(t.getId(), t.getMiningSite().getId(), t.getMiningSite().getSiteName(), t.getMineral().getId(), t.getMineral().getMineralName(), t.getTargetMonth(), t.getTargetQuantity(), t.getMeasurementUnit());
    }

    public static EquipmentDto toEquipmentDto(EquipmentEntity e) {
        return new EquipmentDto(e.getId(), e.getEquipmentCode(), e.getEquipmentName(), e.getCategory().getId(), e.getCategory().getName(), e.getManufacturer(), e.getModel(), e.getSerialNumber(), e.getPurchaseDate(), e.getPurchaseValue(), e.getAssignedSite().getId(), e.getAssignedSite().getSiteName(), e.getCurrentStatus(), e.getWarrantyExpiry(), e.getUtilizationPercent());
    }

    public static MaintenanceRequestDto toMaintenanceDto(MaintenanceRequestEntity m) {
        return new MaintenanceRequestDto(m.getId(), m.getRequestNumber(), m.getEquipment().getId(), m.getEquipment().getEquipmentCode(), m.getEquipment().getEquipmentName(), m.getDescription(), m.getPriority(), m.getTechnicianName(), m.getScheduledDate(), m.getEstimatedCost(), m.getStatus(), m.getRequestedBy(), m.getApprovedBy(), m.getCreatedAt());
    }

    public static WarehouseDto toWarehouseDto(WarehouseEntity w) {
        return new WarehouseDto(w.getId(), w.getCode(), w.getName(), w.getMiningSite().getId(), w.getMiningSite().getSiteName(), w.getLocation());
    }

    public static MaterialDto toMaterialDto(MaterialEntity m) {
        return new MaterialDto(m.getId(), m.getSku(), m.getName(), m.getCategory().getId(), m.getCategory().getName(), m.getUnitOfMeasure(), m.getUnitCost(), m.getReorderLevel());
    }

    public static InventoryDto toInventoryDto(InventoryEntity inv) {
        java.math.BigDecimal val = inv.getMaterial().getUnitCost().multiply(java.math.BigDecimal.valueOf(inv.getQuantityOnHand()));
        return new InventoryDto(inv.getId(), inv.getWarehouse().getId(), inv.getWarehouse().getCode(), inv.getWarehouse().getMiningSite().getId(), inv.getMaterial().getId(), inv.getMaterial().getSku(), inv.getMaterial().getName(), inv.getMaterial().getUnitOfMeasure(), inv.getMaterial().getUnitCost(), inv.getMaterial().getReorderLevel(), inv.getQuantityOnHand(), val, inv.getQuantityOnHand() <= inv.getMaterial().getReorderLevel());
    }

    public static InventoryMovementDto toMovementDto(InventoryMovementEntity mv) {
        return new InventoryMovementDto(mv.getId(), mv.getInventory().getId(), mv.getInventory().getWarehouse().getCode(), mv.getInventory().getMaterial().getSku(), mv.getInventory().getMaterial().getName(), mv.getMovementType(), mv.getQuantityChange(), mv.getBalanceAfter(), mv.getReferenceCode(), mv.getPerformedBy(), mv.getNotes(), mv.getCreatedAt());
    }

    public static SupplierDto toSupplierDto(SupplierEntity s) {
        return new SupplierDto(s.getId(), s.getSupplierCode(), s.getSupplierName(), s.getCompanyName(), s.getContactPerson(), s.getEmail(), s.getPhone(), s.getAddress(), s.getGstin(), s.getStatus());
    }

    public static PurchaseRequestDto toPrDto(PurchaseRequestEntity pr) {
        return new PurchaseRequestDto(pr.getId(), pr.getPrNumber(), pr.getMiningSite().getId(), pr.getMiningSite().getSiteName(), pr.getRequestedBy(), pr.getApprovedBy(), pr.getStatus(), pr.getJustification(),
            pr.getItems().stream().map(i -> new PurchaseRequestItemDto(i.getMaterial().getId(), i.getMaterial().getSku(), i.getMaterial().getName(), i.getRequestedQty())).toList(),
            pr.getCreatedAt());
    }

    public static PurchaseOrderDto toPoDto(PurchaseOrderEntity po) {
        return new PurchaseOrderDto(po.getId(), po.getPoNumber(), po.getSupplier().getId(), po.getSupplier().getCompanyName(), po.getWarehouse().getId(), po.getWarehouse().getCode(), po.getWarehouse().getMiningSite().getId(), po.getStatus(), po.getTotalAmount(), po.getApprovedBy(),
            po.getItems().stream().map(i -> new PurchaseOrderItemDto(i.getId(), i.getMaterial().getId(), i.getMaterial().getSku(), i.getMaterial().getName(), i.getOrderedQty(), i.getReceivedQty(), i.getUnitPrice())).toList(),
            po.getCreatedAt());
    }

    public static EmployeeDto toEmployeeDto(EmployeeEntity e) {
        return new EmployeeDto(e.getId(), e.getEmployeeCode(), e.getFullName(), e.getEmail(), e.getPhone(), e.getDepartment().getId(), e.getDepartment().getName(), e.getDesignation(), e.getAssignedSite().getId(), e.getAssignedSite().getSiteName(), e.getJoiningDate(), e.getEmploymentStatus(), e.getMonthlySalary());
    }

    public static AttendanceDto toAttendanceDto(AttendanceEntity a) {
        return new AttendanceDto(a.getId(), a.getEmployee().getId(), a.getEmployee().getEmployeeCode(), a.getEmployee().getFullName(), a.getAttendanceDate(), a.getStatus(), a.getHoursWorked(), a.getRemarks());
    }

    public static LeaveRequestDto toLeaveDto(LeaveRequestEntity l) {
        return new LeaveRequestDto(l.getId(), l.getEmployee().getId(), l.getEmployee().getEmployeeCode(), l.getEmployee().getFullName(), l.getStartDate(), l.getEndDate(), l.getLeaveType(), l.getReason(), l.getStatus(), l.getApprovedBy());
    }

    public static ShiftRecordDto toShiftDto(ShiftRecordEntity s) {
        return new ShiftRecordDto(s.getId(), s.getEmployee().getId(), s.getEmployee().getFullName(), s.getMiningSite().getId(), s.getMiningSite().getSiteName(), s.getShiftDate(), s.getShiftName(), s.getSupervisorName());
    }

    public static SafetyIncidentDto toIncidentDto(SafetyIncidentEntity i) {
        return new SafetyIncidentDto(i.getId(), i.getIncidentCode(), i.getMiningSite().getId(), i.getMiningSite().getSiteName(), i.getTitle(), i.getDescription(), i.getSeverity(), i.getStatus(), i.getReportedBy(), i.getIncidentDate(), i.getInvestigationNotes());
    }

    public static SafetyInspectionDto toInspectionDto(SafetyInspectionEntity i) {
        return new SafetyInspectionDto(i.getId(), i.getInspectionCode(), i.getMiningSite().getId(), i.getMiningSite().getSiteName(), i.getInspectorName(), i.getInspectionDate(), i.getComplianceScore(), i.getFindings(), i.getStatus());
    }

    public static CorrectiveActionDto toCorrectiveActionDto(CorrectiveActionEntity c) {
        return new CorrectiveActionDto(c.getId(), c.getSafetyIncident() != null ? c.getSafetyIncident().getId() : null, c.getMiningSite().getId(), c.getMiningSite().getSiteName(), c.getActionTitle(), c.getAssignedTo(), c.getDueDate(), c.getStatus(), c.getCompletionNotes());
    }

    public static EnvRecordDto toEnvDto(EnvironmentalRecordEntity e) {
        return new EnvRecordDto(e.getId(), e.getRecordCode(), e.getMiningSite().getId(), e.getMiningSite().getSiteName(), e.getMonitoringType(), e.getMeasuredValue(), e.getMeasurementUnit(), e.getThresholdLimit(), e.getMonitoringDate(), e.getRecordedBy(), e.getApprovedBy(), e.getApprovalStatus(), e.getRemarks());
    }

    public static TransportVehicleDto toVehicleDto(TransportVehicleEntity v) {
        return new TransportVehicleDto(v.getId(), v.getVehicleCode(), v.getRegistrationNumber(), v.getVehicleType(), v.getCapacityTons(), v.getAssignedSite().getId(), v.getAssignedSite().getSiteName(), v.getStatus());
    }

    public static DispatchDto toDispatchDto(DispatchRecordEntity d) {
        return new DispatchDto(d.getId(), d.getDispatchNumber(), d.getMiningSite().getId(), d.getMiningSite().getSiteName(), d.getVehicle().getId(), d.getVehicle().getVehicleCode(), d.getMineralName(), d.getQuantityTons(), d.getDestination(), d.getDispatchDate(), d.getTransportExpense(), d.getStatus());
    }

    public static ExpenseDto toExpenseDto(ExpenseEntity e) {
        return new ExpenseDto(e.getId(), e.getExpenseCode(), e.getMiningSite().getId(), e.getMiningSite().getSiteName(), e.getCategory(), e.getAmount(), e.getExpenseDate(), e.getDescription(), e.getRecordedBy());
    }

    public static BudgetDto toBudgetDto(BudgetEntity b) {
        return new BudgetDto(b.getId(), b.getMiningSite().getId(), b.getMiningSite().getSiteName(), b.getFiscalPeriod(), b.getCategory(), b.getAllocatedAmount(), b.getUtilizedAmount());
    }

    public static InvoiceDto toInvoiceDto(InvoiceEntity i) {
        return new InvoiceDto(i.getId(), i.getInvoiceNumber(), i.getVendorOrParty(), i.getMiningSite().getId(), i.getMiningSite().getSiteName(), i.getAmount(), i.getInvoiceDate(), i.getDueDate(), i.getStatus());
    }

    public static DocumentDto toDocumentDto(DocumentEntity d) {
        return new DocumentDto(d.getId(), d.getDocumentCode(), d.getTitle(), d.getCategory(), d.getAssociatedEntityType(), d.getAssociatedEntityId(), d.getFileName(), d.getVersionNumber(), d.getExpiryDate(), d.getStatus(), d.getUploadedBy(), d.getApprovedBy());
    }

    public static AuditLogDto toAuditDto(AuditLogEntity a) {
        return new AuditLogDto(a.getId(), a.getActorUserId(), a.getActorUsername(), a.getAction(), a.getEntityType(), a.getEntityId(), a.getPreviousValue(), a.getUpdatedValue(), a.getIpAddress(), a.getCreatedAt());
    }
}
