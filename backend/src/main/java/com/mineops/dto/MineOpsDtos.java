package com.mineops.dto;

import com.mineops.enums.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class MineOpsDtos {
    public record ApiResponse<T>(boolean success, String message, T data) {
        public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, "OK", data); }
        public static <T> ApiResponse<T> ok(String msg, T data) { return new ApiResponse<>(true, msg, data); }
    }

    // Auth & Users
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthUserDto(Long id, String fullName, String email, List<String> roles, Long assignedSiteId, Boolean active) {}
    public record AuthResponse(String accessToken, AuthUserDto user) {}
    public record CreateUserRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password, @NotNull RoleType role, Long assignedSiteId, String phone) {}
    public record UpdateUserRequest(@NotBlank String fullName, RoleType role, Long assignedSiteId, Boolean active, String phone) {}
    public record PasswordResetRequest(@NotBlank @Email String email, String token, @NotBlank @Size(min = 6) String newPassword) {}

    // Mining Sites & Departments
    public record MiningSiteRequest(@NotBlank String siteCode, @NotBlank String siteName, @NotBlank String siteAddress, @NotBlank String miningCategory, String siteManagerName, String registrationDetails, LocalDate establishmentDate, String contactInfo) {}
    public record MiningSiteDto(Long id, String siteCode, String siteName, String siteAddress, String miningCategory, String siteManagerName, String registrationDetails, SiteStatus operationalStatus, LocalDate establishmentDate, String contactInfo) {}
    public record DepartmentRequest(@NotBlank String code, @NotBlank String name, @NotNull Long siteId, String headName) {}
    public record DepartmentDto(Long id, String code, String name, Long siteId, String siteName, String headName) {}

    // Minerals & Resources
    public record MineralRequest(@NotBlank String resourceCode, @NotBlank String mineralName, @NotBlank String mineralCategory, @NotBlank String measurementUnit, @NotNull MineralClassification classification) {}
    public record MineralDto(Long id, String resourceCode, String mineralName, String mineralCategory, String measurementUnit, MineralClassification classification) {}
    public record ResourceRecordRequest(@NotNull Long miningSiteId, @NotNull Long mineralId, @NotNull @DecimalMin("0.00") BigDecimal estimatedQuantity, @NotBlank String recordStatus) {}
    public record ResourceRecordDto(Long id, Long miningSiteId, String siteName, Long mineralId, String mineralName, BigDecimal estimatedQuantity, BigDecimal recordedProductionQty, String recordStatus) {}

    // Production
    public record ProductionRequest(@NotNull Long miningSiteId, @NotNull Long mineralId, @NotNull LocalDate productionDate, @NotBlank String shiftName, @NotNull @DecimalMin("0.00") BigDecimal plannedQuantity, @NotNull @DecimalMin("0.00") BigDecimal actualQuantity, String remarks) {}
    public record ProductionRecordDto(Long id, String productionRef, Long miningSiteId, String siteName, Long mineralId, String mineralName, LocalDate productionDate, String shiftName, BigDecimal plannedQuantity, BigDecimal actualQuantity, BigDecimal varianceQuantity, String measurementUnit, String recordedBy, String approvedBy, String remarks, ProductionStatus status) {}
    public record ProductionTargetRequest(@NotNull Long miningSiteId, @NotNull Long mineralId, @NotBlank String targetMonth, @NotNull @DecimalMin("0.01") BigDecimal targetQuantity, @NotBlank String measurementUnit) {}
    public record ProductionTargetDto(Long id, Long miningSiteId, String siteName, Long mineralId, String mineralName, String targetMonth, BigDecimal targetQuantity, String measurementUnit) {}

    // Equipment & Maintenance
    public record EquipmentCategoryDto(Long id, String name, String description) {}
    public record EquipmentRequest(@NotBlank String equipmentCode, @NotBlank String equipmentName, @NotNull Long categoryId, @NotBlank String manufacturer, @NotBlank String model, @NotBlank String serialNumber, @NotNull LocalDate purchaseDate, @NotNull @DecimalMin("0.01") BigDecimal purchaseValue, @NotNull Long assignedSiteId, LocalDate warrantyExpiry, BigDecimal utilizationPercent) {}
    public record EquipmentDto(Long id, String equipmentCode, String equipmentName, Long categoryId, String categoryName, String manufacturer, String model, String serialNumber, LocalDate purchaseDate, BigDecimal purchaseValue, Long assignedSiteId, String siteName, EquipmentStatus currentStatus, LocalDate warrantyExpiry, BigDecimal utilizationPercent) {}
    public record MaintenanceRequestCreate(@NotNull Long equipmentId, @NotBlank String description, @NotNull MaintenancePriority priority, String technicianName, LocalDate scheduledDate, @DecimalMin("0.00") BigDecimal estimatedCost) {}
    public record MaintenanceActionDto(@NotNull MaintenanceStatus status, String technicianName, BigDecimal actualCost, String serviceSummary) {}
    public record MaintenanceRequestDto(Long id, String requestNumber, Long equipmentId, String equipmentCode, String equipmentName, String description, MaintenancePriority priority, String technicianName, LocalDate scheduledDate, BigDecimal estimatedCost, MaintenanceStatus status, String requestedBy, String approvedBy, LocalDateTime createdAt) {}

    // Inventory & Warehouses
    public record WarehouseDto(Long id, String code, String name, Long siteId, String siteName, String location) {}
    public record MaterialRequest(@NotBlank String sku, @NotBlank String name, @NotNull Long categoryId, @NotBlank String unitOfMeasure, @NotNull @DecimalMin("0.01") BigDecimal unitCost, @NotNull @Min(0) Integer reorderLevel) {}
    public record MaterialDto(Long id, String sku, String name, Long categoryId, String categoryName, String unitOfMeasure, BigDecimal unitCost, Integer reorderLevel) {}
    public record StockAdjustRequest(@NotNull Long warehouseId, @NotNull Long materialId, @NotNull StockMovementType movementType, @NotNull Integer quantityDelta, String referenceCode, String notes) {}
    public record InventoryDto(Long id, Long warehouseId, String warehouseCode, Long siteId, Long materialId, String sku, String materialName, String unitOfMeasure, BigDecimal unitCost, Integer reorderLevel, Integer quantityOnHand, BigDecimal totalValue, boolean lowStock) {}
    public record InventoryMovementDto(Long id, Long inventoryId, String warehouseCode, String sku, String materialName, StockMovementType movementType, Integer quantityChange, Integer balanceAfter, String referenceCode, String performedBy, String notes, LocalDateTime createdAt) {}

    // Suppliers & Procurement
    public record SupplierRequest(@NotBlank String supplierCode, @NotBlank String supplierName, @NotBlank String companyName, @NotBlank String contactPerson, @NotBlank @Email String email, @NotBlank String phone, String address, String gstin) {}
    public record SupplierDto(Long id, String supplierCode, String supplierName, String companyName, String contactPerson, String email, String phone, String address, String gstin, String status) {}
    public record PoLineInput(@NotNull Long materialId, @NotNull @Min(1) Integer quantity) {}
    public record PurchaseRequestCreate(@NotNull Long miningSiteId, @NotBlank String justification, @NotEmpty List<PoLineInput> items) {}
    public record PurchaseRequestItemDto(Long materialId, String sku, String materialName, Integer requestedQty) {}
    public record PurchaseRequestDto(Long id, String prNumber, Long miningSiteId, String siteName, String requestedBy, String approvedBy, PurchaseRequestStatus status, String justification, List<PurchaseRequestItemDto> items, LocalDateTime createdAt) {}
    public record PurchaseOrderCreate(Long purchaseRequestId, @NotNull Long supplierId, @NotNull Long warehouseId, @NotEmpty List<PoLineInput> items) {}
    public record PurchaseOrderItemDto(Long id, Long materialId, String sku, String materialName, Integer orderedQty, Integer receivedQty, BigDecimal unitPrice) {}
    public record PurchaseOrderDto(Long id, String poNumber, Long supplierId, String supplierName, Long warehouseId, String warehouseCode, Long siteId, PurchaseOrderStatus status, BigDecimal totalAmount, String approvedBy, List<PurchaseOrderItemDto> items, LocalDateTime createdAt) {}
    public record GrnLineInput(@NotNull Long materialId, @NotNull @Min(1) Integer receivedQty) {}
    public record GrnRequest(@NotEmpty List<GrnLineInput> items, String notes) {}
    public record GoodsReceiptDto(Long id, String grnNumber, String poNumber, String receivedBy, Integer receivedQtyTotal, String notes, LocalDateTime receivedAt) {}

    // Workforce
    public record EmployeeRequest(@NotBlank String employeeCode, @NotBlank String fullName, @NotBlank @Email String email, String phone, @NotNull Long departmentId, @NotBlank String designation, @NotNull Long assignedSiteId, @NotNull LocalDate joiningDate, @NotNull @DecimalMin("0.01") BigDecimal monthlySalary) {}
    public record EmployeeDto(Long id, String employeeCode, String fullName, String email, String phone, Long departmentId, String departmentName, String designation, Long assignedSiteId, String siteName, LocalDate joiningDate, EmploymentStatus employmentStatus, BigDecimal monthlySalary) {}
    public record AttendanceRequest(@NotNull Long employeeId, @NotNull LocalDate attendanceDate, @NotBlank String status, @DecimalMin("0.0") BigDecimal hoursWorked, String remarks) {}
    public record AttendanceDto(Long id, Long employeeId, String employeeCode, String employeeName, LocalDate attendanceDate, String status, BigDecimal hoursWorked, String remarks) {}
    public record LeaveRequestCreate(@NotNull Long employeeId, @NotNull LocalDate startDate, @NotNull LocalDate endDate, @NotBlank String leaveType, String reason) {}
    public record LeaveRequestDto(Long id, Long employeeId, String employeeCode, String employeeName, LocalDate startDate, LocalDate endDate, String leaveType, String reason, LeaveStatus status, String approvedBy) {}
    public record ShiftRecordRequest(@NotNull Long employeeId, @NotNull Long miningSiteId, @NotNull LocalDate shiftDate, @NotBlank String shiftName, String supervisorName) {}
    public record ShiftRecordDto(Long id, Long employeeId, String employeeName, Long miningSiteId, String siteName, LocalDate shiftDate, String shiftName, String supervisorName) {}

    // Safety & Environment
    public record IncidentCreate(@NotNull Long miningSiteId, @NotBlank String title, @NotBlank String description, @NotNull IncidentSeverity severity, @NotNull LocalDate incidentDate) {}
    public record IncidentUpdate(@NotNull IncidentStatus status, String investigationNotes) {}
    public record SafetyIncidentDto(Long id, String incidentCode, Long miningSiteId, String siteName, String title, String description, IncidentSeverity severity, IncidentStatus status, String reportedBy, LocalDate incidentDate, String investigationNotes) {}
    public record InspectionCreate(@NotNull Long miningSiteId, @NotBlank String inspectorName, @NotNull LocalDate inspectionDate, @NotNull @Min(0) @Max(100) Integer complianceScore, String findings, @NotBlank String status) {}
    public record SafetyInspectionDto(Long id, String inspectionCode, Long miningSiteId, String siteName, String inspectorName, LocalDate inspectionDate, Integer complianceScore, String findings, String status) {}
    public record CorrectiveActionCreate(Long safetyIncidentId, @NotNull Long miningSiteId, @NotBlank String actionTitle, @NotBlank String assignedTo, @NotNull LocalDate dueDate) {}
    public record CorrectiveActionDto(Long id, Long safetyIncidentId, Long miningSiteId, String siteName, String actionTitle, String assignedTo, LocalDate dueDate, String status, String completionNotes) {}
    public record EnvRecordCreate(@NotNull Long miningSiteId, @NotNull EnvMonitoringType monitoringType, @NotNull BigDecimal measuredValue, @NotBlank String measurementUnit, @NotNull BigDecimal thresholdLimit, @NotNull LocalDate monitoringDate, String remarks) {}
    public record EnvRecordDto(Long id, String recordCode, Long miningSiteId, String siteName, EnvMonitoringType monitoringType, BigDecimal measuredValue, String measurementUnit, BigDecimal thresholdLimit, LocalDate monitoringDate, String recordedBy, String approvedBy, EnvApprovalStatus approvalStatus, String remarks) {}

    // Transport, Finance, Documents & Audit
    public record DispatchCreate(@NotNull Long miningSiteId, @NotNull Long vehicleId, @NotBlank String mineralName, @NotNull @DecimalMin("0.01") BigDecimal quantityTons, @NotBlank String destination, @NotNull LocalDate dispatchDate, @NotNull @DecimalMin("0.00") BigDecimal transportExpense) {}
    public record DispatchDto(Long id, String dispatchNumber, Long miningSiteId, String siteName, Long vehicleId, String vehicleCode, String mineralName, BigDecimal quantityTons, String destination, LocalDate dispatchDate, BigDecimal transportExpense, DispatchStatus status) {}
    public record TransportVehicleDto(Long id, String vehicleCode, String registrationNumber, String vehicleType, BigDecimal capacityTons, Long assignedSiteId, String siteName, String status) {}
    public record ExpenseCreate(@NotNull Long miningSiteId, @NotNull ExpenseCategory category, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull LocalDate expenseDate, @NotBlank String description) {}
    public record ExpenseDto(Long id, String expenseCode, Long miningSiteId, String siteName, ExpenseCategory category, BigDecimal amount, LocalDate expenseDate, String description, String recordedBy) {}
    public record BudgetCreate(@NotNull Long miningSiteId, @NotBlank String fiscalPeriod, @NotNull ExpenseCategory category, @NotNull @DecimalMin("0.01") BigDecimal allocatedAmount) {}
    public record BudgetDto(Long id, Long miningSiteId, String siteName, String fiscalPeriod, ExpenseCategory category, BigDecimal allocatedAmount, BigDecimal utilizedAmount) {}
    public record InvoiceCreate(@NotBlank String vendorOrParty, @NotNull Long miningSiteId, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull LocalDate invoiceDate, @NotNull LocalDate dueDate) {}
    public record InvoiceDto(Long id, String invoiceNumber, String vendorOrParty, Long miningSiteId, String siteName, BigDecimal amount, LocalDate invoiceDate, LocalDate dueDate, InvoiceStatus status) {}
    public record DocumentCreate(@NotBlank String title, @NotNull DocumentCategory category, @NotBlank String associatedEntityType, @NotNull Long associatedEntityId, @NotBlank String fileName, LocalDate expiryDate) {}
    public record DocumentDto(Long id, String documentCode, String title, DocumentCategory category, String associatedEntityType, Long associatedEntityId, String fileName, Integer versionNumber, LocalDate expiryDate, DocumentStatus status, String uploadedBy, String approvedBy) {}
    public record AuditLogDto(Long id, Long actorUserId, String actorUsername, String action, String entityType, String entityId, String previousValue, String updatedValue, String ipAddress, LocalDateTime createdAt) {}
}
