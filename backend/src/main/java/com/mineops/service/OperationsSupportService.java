package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.DispatchStatus;
import com.mineops.enums.DocumentStatus;
import com.mineops.enums.InvoiceStatus;

import java.util.List;
import java.util.Map;

public interface OperationsSupportService {
    List<TransportVehicleDto> listVehicles();
    List<DispatchDto> listDispatches(Long siteId);
    DispatchDto createDispatch(DispatchCreate request);
    DispatchDto updateDispatchStatus(Long id, DispatchStatus status);
    List<ExpenseDto> listExpenses(Long siteId);
    ExpenseDto createExpense(ExpenseCreate request);
    List<BudgetDto> listBudgets(Long siteId);
    BudgetDto createBudget(BudgetCreate request);
    List<InvoiceDto> listInvoices(Long siteId);
    InvoiceDto createInvoice(InvoiceCreate request);
    InvoiceDto updateInvoiceStatus(Long id, InvoiceStatus status);
    List<DocumentDto> listDocuments();
    DocumentDto uploadDocument(DocumentCreate request);
    DocumentDto approveDocument(Long id, DocumentStatus status);
    List<AuditLogDto> listAuditLogs();
    Map<String, Object> buildExecutiveDashboard(Long siteId);
    String exportProductionCsv(Long siteId);
}
