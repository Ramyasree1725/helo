package com.mineops.controller;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.*;
import com.mineops.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OperationsAndSupplyController {
    private final ProductionService productionService;
    private final EquipmentAndMaintenanceService equipmentService;
    private final InventoryService inventoryService;
    private final ProcurementService procurementService;

    // Production
    @GetMapping("/production")
    public ApiResponse<Page<ProductionRecordDto>> listProduction(
            @RequestParam(required = false) Long siteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(productionService.listProduction(siteId, PageRequest.of(page, size, Sort.by("productionDate").descending())));
    }

    @PostMapping("/production")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<ProductionRecordDto>> recordProduction(@Valid @RequestBody ProductionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Production recorded", productionService.recordProduction(req)));
    }

    @PatchMapping("/production/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER')")
    public ApiResponse<ProductionRecordDto> updateProductionStatus(@PathVariable Long id, @RequestParam ProductionStatus status) {
        return ApiResponse.ok("Production status updated", productionService.updateProductionStatus(id, status));
    }

    @GetMapping("/production/targets")
    public ApiResponse<List<ProductionTargetDto>> listTargets() {
        return ApiResponse.ok(productionService.listTargets());
    }

    @PostMapping("/production/targets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','PRODUCTION_MANAGER')")
    public ResponseEntity<ApiResponse<ProductionTargetDto>> createTarget(@Valid @RequestBody ProductionTargetRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Production target set", productionService.createTarget(req)));
    }

    // Equipment
    @GetMapping("/equipment/categories")
    public ApiResponse<List<EquipmentCategoryDto>> listEqCategories() {
        return ApiResponse.ok(equipmentService.listCategories());
    }

    @GetMapping("/equipment")
    public ApiResponse<List<EquipmentDto>> listEquipment(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(equipmentService.listEquipment(siteId));
    }

    @PostMapping("/equipment")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','EQUIPMENT_MANAGER')")
    public ResponseEntity<ApiResponse<EquipmentDto>> createEquipment(@Valid @RequestBody EquipmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Equipment registered", equipmentService.createEquipment(req)));
    }

    @PatchMapping("/equipment/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','EQUIPMENT_MANAGER')")
    public ApiResponse<EquipmentDto> updateEquipmentStatus(@PathVariable Long id, @RequestParam EquipmentStatus status) {
        return ApiResponse.ok("Equipment status updated", equipmentService.updateStatus(id, status));
    }

    // Maintenance
    @GetMapping("/maintenance")
    public ApiResponse<List<MaintenanceRequestDto>> listMaintenance(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(equipmentService.listMaintenanceRequests(siteId));
    }

    @PostMapping("/maintenance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','EQUIPMENT_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<MaintenanceRequestDto>> createMaintenance(@Valid @RequestBody MaintenanceRequestCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Maintenance request submitted", equipmentService.createMaintenanceRequest(req)));
    }

    @PatchMapping("/maintenance/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','EQUIPMENT_MANAGER')")
    public ApiResponse<MaintenanceRequestDto> transitionMaintenance(@PathVariable Long id, @Valid @RequestBody MaintenanceActionDto action) {
        return ApiResponse.ok("Maintenance workflow updated", equipmentService.transitionMaintenance(id, action));
    }

    // Inventory
    @GetMapping("/inventory/warehouses")
    public ApiResponse<List<WarehouseDto>> listWarehouses() {
        return ApiResponse.ok(inventoryService.listWarehouses());
    }

    @GetMapping("/inventory/materials")
    public ApiResponse<List<MaterialDto>> listMaterials() {
        return ApiResponse.ok(inventoryService.listMaterials());
    }

    @PostMapping("/inventory/materials")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<MaterialDto>> createMaterial(@Valid @RequestBody MaterialRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Material registered", inventoryService.createMaterial(req)));
    }

    @GetMapping("/inventory")
    public ApiResponse<List<InventoryDto>> listInventory(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(inventoryService.listInventory(siteId));
    }

    @PostMapping("/inventory/adjust")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','MINE_MANAGER')")
    public ApiResponse<InventoryDto> adjustStock(@Valid @RequestBody StockAdjustRequest req) {
        return ApiResponse.ok("Inventory updated", inventoryService.adjustStock(req));
    }

    @GetMapping("/inventory/movements")
    public ApiResponse<List<InventoryMovementDto>> listMovements() {
        return ApiResponse.ok(inventoryService.listMovements());
    }

    // Suppliers & Procurement
    @GetMapping("/suppliers")
    public ApiResponse<List<SupplierDto>> listSuppliers() {
        return ApiResponse.ok(procurementService.listSuppliers());
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','FINANCE_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierDto>> createSupplier(@Valid @RequestBody SupplierRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Supplier registered", procurementService.createSupplier(req)));
    }

    @GetMapping("/procurement/requests")
    public ApiResponse<List<PurchaseRequestDto>> listPurchaseRequests(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(procurementService.listPurchaseRequests(siteId));
    }

    @PostMapping("/procurement/requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','MINE_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<PurchaseRequestDto>> createPr(@Valid @RequestBody PurchaseRequestCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Purchase request submitted", procurementService.createPurchaseRequest(req)));
    }

    @PatchMapping("/procurement/requests/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','INVENTORY_MANAGER','FINANCE_MANAGER')")
    public ApiResponse<PurchaseRequestDto> updatePrStatus(@PathVariable Long id, @RequestParam PurchaseRequestStatus status) {
        return ApiResponse.ok("Purchase request status updated", procurementService.updatePurchaseRequestStatus(id, status));
    }

    @GetMapping("/procurement/orders")
    public ApiResponse<List<PurchaseOrderDto>> listPos(@RequestParam(required = false) Long siteId) {
        return ApiResponse.ok(procurementService.listPurchaseOrders(siteId));
    }

    @PostMapping("/procurement/orders")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','FINANCE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> createPo(@Valid @RequestBody PurchaseOrderCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Purchase order created", procurementService.createPurchaseOrder(req)));
    }

    @PatchMapping("/procurement/orders/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MINE_MANAGER','INVENTORY_MANAGER','FINANCE_MANAGER')")
    public ApiResponse<PurchaseOrderDto> updatePoStatus(@PathVariable Long id, @RequestParam PurchaseOrderStatus status) {
        return ApiResponse.ok("PO status updated", procurementService.updatePurchaseOrderStatus(id, status));
    }

    @PostMapping("/procurement/orders/{id}/receive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','SITE_STAFF')")
    public ResponseEntity<ApiResponse<GoodsReceiptDto>> receiveGoods(@PathVariable Long id, @Valid @RequestBody GrnRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Goods receipt posted", procurementService.receiveGoods(id, req)));
    }

    @GetMapping("/procurement/receipts")
    public ApiResponse<List<GoodsReceiptDto>> listReceipts() {
        return ApiResponse.ok(procurementService.listGoodsReceipts());
    }
}
