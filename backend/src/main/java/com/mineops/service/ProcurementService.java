package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.PurchaseOrderStatus;
import com.mineops.enums.PurchaseRequestStatus;
import java.util.List;

public interface ProcurementService {
    List<SupplierDto> listSuppliers();
    SupplierDto createSupplier(SupplierRequest request);
    List<PurchaseRequestDto> listPurchaseRequests(Long siteId);
    PurchaseRequestDto createPurchaseRequest(PurchaseRequestCreate request);
    PurchaseRequestDto updatePurchaseRequestStatus(Long id, PurchaseRequestStatus status);
    List<PurchaseOrderDto> listPurchaseOrders(Long siteId);
    PurchaseOrderDto createPurchaseOrder(PurchaseOrderCreate request);
    PurchaseOrderDto updatePurchaseOrderStatus(Long id, PurchaseOrderStatus status);
    GoodsReceiptDto receiveGoods(Long poId, GrnRequest request);
    List<GoodsReceiptDto> listGoodsReceipts();
}
