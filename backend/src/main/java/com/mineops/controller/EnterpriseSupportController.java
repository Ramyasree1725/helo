package com.mineops.controller;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.*;
import com.mineops.service.OperationsSupportService;
import com.mineops.service.SafetyAndEnvService;
import com.mineops.service.WorkforceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EnterpriseSupportController {
    private final WorkforceService workforceService;
    private final SafetyAndEnvService safetyEnvService;
    private final OperationsSupportService supportService;

    // Employees & Attendance
    @GetMapping("/employees")
    public ApiResponse<Page<EmployeeDto>> listEmployees(
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(workforceService.listEmployees(siteId, search, PageRequest.of(page, size, Sort.by("employeeCode").ascending())));
    }

    @PostMapping("/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> createEmployee(@Valid @RequestBody EmployeeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Employee created", workforceService.createEmployee(req)));
    }

    @GetMapping("/attendance")
    public ApiResponse<List<AttendanceDto>> listAttendance() {
        return ApiResponse.ok(workforceService.listAttendance());
    }

    @PostMapping("/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<AttendanceDto>> recordAttendance(@Valid @RequestBody AttendanceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Attendance saved", workforceService.recordAttendance(req)));
    }

    @GetMapping("/attendance/leaves")
    public ApiResponse<List<LeaveRequestDto>> listLeaves() {
        return ApiResponse.ok(workforceService.listLeaveRequests());
    }

    @PostMapping("/attendance/leaves")
    public ResponseEntity<ApiResponse<LeaveRequestDto>> createLeave(@Valid @RequestBody LeaveRequestCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Leave request submitted", workforceService.createLeaveRequest(req)));
    }

    @PatchMapping("/attendance/leaves/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MINE_MANAGER')")
    public ApiResponse<LeaveRequestDto> updateLeave(@PathVariable Long id, @RequestParam LeaveStatus status) {
        return ApiResponse.ok("Leave request updated", workforceService.updateLeaveStatus(id, status));
    }

    @GetMapping("/attendance/shifts")
    public ApiResponse<List<ShiftRecordDto>> listShifts() {
        return ApiResponse.ok(workforceService.listShifts());
    }

    @PostMapping("/attendance/shifts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MINE_MANAGER','PRODUCTION_MANAGER')")
    public ResponseEntity<ApiResponse<ShiftRecordDto>> createShift(@Valid @RequestBody ShiftRecordRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Shift scheduled", workforceService.createShift(req)));
    }

    // Safety & Compliance
    @GetMapping("/safety/incidents")
    public ApiResponse<List<SafetyIncidentDto>> listIncidents(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(safetyEnvService.listIncidents(siteId));
    }

    @PostMapping("/safety/incidents")
    public ResponseEntity<ApiResponse<SafetyIncidentDto>> reportIncident(@Valid @RequestBody IncidentCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Incident recorded", safetyEnvService.reportIncident(req)));
    }

    @PatchMapping("/safety/incidents/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER')")
    public ApiResponse<SafetyIncidentDto> updateIncident(@PathVariable Long id, @Valid @RequestBody IncidentUpdate req) {
        return ApiResponse.ok("Incident updated", safetyEnvService.updateIncident(id, req));
    }

    @GetMapping("/safety/inspections")
    public ApiResponse<List<SafetyInspectionDto>> listInspections(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(safetyEnvService.listInspections(siteId));
    }

    @PostMapping("/safety/inspections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<SafetyInspectionDto>> createInspection(@Valid @RequestBody InspectionCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Inspection logged", safetyEnvService.createInspection(req)));
    }

    @GetMapping("/safety/corrective-actions")
    public ApiResponse<List<CorrectiveActionDto>> listActions(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(safetyEnvService.listCorrectiveActions(siteId));
    }

    @PostMapping("/safety/corrective-actions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<CorrectiveActionDto>> createAction(@Valid @RequestBody CorrectiveActionCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Corrective action assigned", safetyEnvService.createCorrectiveAction(req)));
    }

    @PatchMapping("/safety/corrective-actions/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER')")
    public ApiResponse<CorrectiveActionDto> closeAction(@PathVariable Long id, @RequestParam String notes) {
        return ApiResponse.ok("Corrective action completed", safetyEnvService.closeCorrectiveAction(id, notes));
    }

    // Environment
    @GetMapping("/environment")
    public ApiResponse<List<EnvRecordDto>> listEnv(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(safetyEnvService.listEnvironmentalRecords(siteId));
    }

    @PostMapping("/environment")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<EnvRecordDto>> createEnv(@Valid @RequestBody EnvRecordCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Environmental record captured", safetyEnvService.createEnvironmentalRecord(req)));
    }

    @PatchMapping("/environment/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SAFETY_OFFICER','MINE_MANAGER')")
    public ApiResponse<EnvRecordDto> approveEnv(@PathVariable Long id, @RequestParam EnvApprovalStatus status) {
        return ApiResponse.ok("Environmental record reviewed", safetyEnvService.approveEnvironmentalRecord(id, status));
    }

    // Transportation & Dispatch
    @GetMapping("/transportation/vehicles")
    public ApiResponse<List<TransportVehicleDto>> listVehicles() {
        return ApiResponse.ok(supportService.listVehicles());
    }

    @GetMapping("/transportation/dispatches")
    public ApiResponse<List<DispatchDto>> listDispatches(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(supportService.listDispatches(siteId));
    }

    @PostMapping("/transportation/dispatches")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER','INVENTORY_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<DispatchDto>> createDispatch(@Valid @RequestBody DispatchCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Dispatch created", supportService.createDispatch(req)));
    }

    @PatchMapping("/transportation/dispatches/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','INVENTORY_MANAGER')")
    public ApiResponse<DispatchDto> updateDispatchStatus(@PathVariable Long id, @RequestParam DispatchStatus status) {
        return ApiResponse.ok("Dispatch status updated", supportService.updateDispatchStatus(id, status));
    }

    // Finance (BigDecimal)
    @GetMapping("/finance/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MINE_MANAGER','EQUIPMENT_MANAGER','INVENTORY_MANAGER')")
    public ApiResponse<List<ExpenseDto>> listExpenses(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(supportService.listExpenses(siteId));
    }

    @PostMapping("/finance/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MINE_MANAGER')")
    public ResponseEntity<ApiResponse<ExpenseDto>> createExpense(@Valid @RequestBody ExpenseCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Expense registered", supportService.createExpense(req)));
    }

    @GetMapping("/finance/budgets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MINE_MANAGER')")
    public ApiResponse<List<BudgetDto>> listBudgets(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(supportService.listBudgets(siteId));
    }

    @PostMapping("/finance/budgets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ResponseEntity<ApiResponse<BudgetDto>> createBudget(@Valid @RequestBody BudgetCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Budget allocated", supportService.createBudget(req)));
    }

    @GetMapping("/finance/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','INVENTORY_MANAGER')")
    public ApiResponse<List<InvoiceDto>> listInvoices(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(supportService.listInvoices(siteId));
    }

    @PostMapping("/finance/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ResponseEntity<ApiResponse<InvoiceDto>> createInvoice(@Valid @RequestBody InvoiceCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Invoice recorded", supportService.createInvoice(req)));
    }

    @PatchMapping("/finance/invoices/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<InvoiceDto> updateInvoiceStatus(@PathVariable Long id, @RequestParam InvoiceStatus status) {
        return ApiResponse.ok("Invoice updated", supportService.updateInvoiceStatus(id, status));
    }

    // Documents
    @GetMapping("/documents")
    public ApiResponse<List<DocumentDto>> listDocuments() {
        return ApiResponse.ok(supportService.listDocuments());
    }

    @PostMapping("/documents")
    public ResponseEntity<ApiResponse<DocumentDto>> uploadDocument(@Valid @RequestBody DocumentCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Document registered", supportService.uploadDocument(req)));
    }

    @PatchMapping("/documents/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','SAFETY_OFFICER','FINANCE_MANAGER')")
    public ApiResponse<DocumentDto> approveDocument(@PathVariable Long id, @RequestParam DocumentStatus status) {
        return ApiResponse.ok("Document status updated", supportService.approveDocument(id, status));
    }

    // Reports & Dashboard
    @GetMapping("/reports/dashboard")
    public ApiResponse<Map<String, Object>> dashboard(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(supportService.buildExecutiveDashboard(siteId));
    }

    @GetMapping("/reports/production/csv")
    public ResponseEntity<String> exportCsv(@RequestParam(required = false) Long siteId) {
        String csv = supportService.exportProductionCsv(siteId);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=mineops-production-report.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(csv);
    }

    // Audit Logs
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','SAFETY_OFFICER','FINANCE_MANAGER')")
    public ApiResponse<List<AuditLogDto>> auditLogs() {
        return ApiResponse.ok(supportService.listAuditLogs());
    }
}
