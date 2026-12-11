package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.*;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.FinanceAuditRepositories.ExpenseRepo;
import com.mineops.repository.IdentityRepositories.MiningSiteRepo;
import com.mineops.repository.SupplyChainRepositories.*;
import com.mineops.service.InventoryService;
import com.mineops.service.ProcurementService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcurementServiceImpl implements ProcurementService {
    private final SupplierRepo supplierRepo;
    private final MaterialRepo materialRepo;
    private final MiningSiteRepo siteRepo;
    private final WarehouseRepo warehouseRepo;
    private final PurchaseRequestRepo prRepo;
    private final PurchaseOrderRepo poRepo;
    private final GoodsReceiptRepo grnRepo;
    private final ExpenseRepo expenseRepo;
    private final InventoryService inventoryService;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<SupplierDto> listSuppliers() {
        return supplierRepo.findAll().stream().map(MineOpsMapper::toSupplierDto).toList();
    }

    @Override
    public SupplierDto createSupplier(SupplierRequest req) {
        if (supplierRepo.existsBySupplierCode(req.supplierCode())) {
            throw new ConflictException("Duplicate supplier code: " + req.supplierCode());
        }
        if (req.gstin() != null && !req.gstin().isBlank() && supplierRepo.existsByGstin(req.gstin())) {
            throw new ConflictException("Duplicate GSTIN: " + req.gstin());
        }
        SupplierEntity saved = supplierRepo.save(SupplierEntity.builder()
            .supplierCode(req.supplierCode())
            .supplierName(req.supplierName())
            .companyName(req.companyName())
            .contactPerson(req.contactPerson())
            .email(req.email())
            .phone(req.phone())
            .address(req.address())
            .gstin(req.gstin())
            .status("ACTIVE")
            .build());
        auditHelper.record("CREATE_SUPPLIER", "SUPPLIER", saved.getId().toString(), null, saved.getCompanyName());
        return MineOpsMapper.toSupplierDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseRequestDto> listPurchaseRequests(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<PurchaseRequestEntity> list = eff != null ? prRepo.findByMiningSiteId(eff) : prRepo.findAll();
        return list.stream().map(MineOpsMapper::toPrDto).toList();
    }

    @Override
    public PurchaseRequestDto createPurchaseRequest(PurchaseRequestCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        PurchaseRequestEntity pr = PurchaseRequestEntity.builder()
            .prNumber("PR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .requestedBy(validators.currentUsername())
            .status(PurchaseRequestStatus.SUBMITTED)
            .justification(req.justification())
            .build();
        for (PoLineInput line : req.items()) {
            MaterialEntity mat = materialRepo.findById(line.materialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            pr.getItems().add(PurchaseRequestItemEntity.builder()
                .purchaseRequest(pr)
                .material(mat)
                .requestedQty(line.quantity())
                .build());
        }
        PurchaseRequestEntity saved = prRepo.save(pr);
        auditHelper.record("CREATE_PURCHASE_REQUEST", "PURCHASE_REQUEST", saved.getId().toString(), null, saved.getPrNumber());
        return MineOpsMapper.toPrDto(saved);
    }

    @Override
    public PurchaseRequestDto updatePurchaseRequestStatus(Long id, PurchaseRequestStatus status) {
        PurchaseRequestEntity pr = prRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
        String prev = pr.getStatus().name();
        pr.setStatus(status);
        pr.setApprovedBy(validators.currentUsername());
        PurchaseRequestEntity saved = prRepo.save(pr);
        auditHelper.record("UPDATE_PURCHASE_REQUEST", "PURCHASE_REQUEST", id.toString(), prev, status.name());
        return MineOpsMapper.toPrDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderDto> listPurchaseOrders(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<PurchaseOrderEntity> list = eff != null ? poRepo.findByWarehouseMiningSiteId(eff) : poRepo.findAll();
        return list.stream().map(MineOpsMapper::toPoDto).toList();
    }

    @Override
    public PurchaseOrderDto createPurchaseOrder(PurchaseOrderCreate req) {
        SupplierEntity sup = supplierRepo.findById(req.supplierId()).orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        WarehouseEntity wh = warehouseRepo.findById(req.warehouseId()).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        validators.enforceSiteAccessIfScoped(wh.getMiningSite().getId());

        PurchaseRequestEntity linkedPr = null;
        if (req.purchaseRequestId() != null) {
            linkedPr = prRepo.findById(req.purchaseRequestId()).orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
            if (linkedPr.getStatus() != PurchaseRequestStatus.APPROVED) {
                throw new BadRequestException("Purchase request must be APPROVED before generating PO");
            }
        }

        PurchaseOrderEntity po = PurchaseOrderEntity.builder()
            .poNumber("PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .purchaseRequest(linkedPr)
            .supplier(sup)
            .warehouse(wh)
            .status(PurchaseOrderStatus.SUBMITTED)
            .totalAmount(BigDecimal.ZERO)
            .build();

        BigDecimal total = BigDecimal.ZERO;
        for (PoLineInput line : req.items()) {
            MaterialEntity mat = materialRepo.findById(line.materialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            BigDecimal lineTotal = mat.getUnitCost().multiply(BigDecimal.valueOf(line.quantity()));
            total = total.add(lineTotal);
            po.getItems().add(PurchaseOrderItemEntity.builder()
                .purchaseOrder(po)
                .material(mat)
                .orderedQty(line.quantity())
                .receivedQty(0)
                .unitPrice(mat.getUnitCost())
                .build());
        }
        po.setTotalAmount(total);
        PurchaseOrderEntity saved = poRepo.save(po);
        auditHelper.record("CREATE_PO", "PURCHASE_ORDER", saved.getId().toString(), null, saved.getPoNumber() + " total=" + total);
        return MineOpsMapper.toPoDto(saved);
    }

    @Override
    public PurchaseOrderDto updatePurchaseOrderStatus(Long id, PurchaseOrderStatus status) {
        PurchaseOrderEntity po = poRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Purchase order not found"));
        if (po.getStatus() == PurchaseOrderStatus.RECEIVED || po.getStatus() == PurchaseOrderStatus.CANCELLED) {
            throw new ConflictException("Closed or cancelled PO cannot change status");
        }
        String prev = po.getStatus().name();
        po.setStatus(status);
        if (status == PurchaseOrderStatus.APPROVED || status == PurchaseOrderStatus.ORDERED) {
            po.setApprovedBy(validators.currentUsername());
        }
        PurchaseOrderEntity saved = poRepo.save(po);
        auditHelper.record("UPDATE_PO_STATUS", "PURCHASE_ORDER", id.toString(), prev, status.name());
        return MineOpsMapper.toPoDto(saved);
    }

    @Override
    public GoodsReceiptDto receiveGoods(Long poId, GrnRequest req) {
        PurchaseOrderEntity po = poRepo.findById(poId).orElseThrow(() -> new ResourceNotFoundException("Purchase order not found"));
        if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.ORDERED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new BadRequestException("PO must be APPROVED, ORDERED, or PARTIALLY_RECEIVED before receiving goods");
        }
        int totalReceivedNow = 0;
        BigDecimal receivedValue = BigDecimal.ZERO;

        for (GrnLineInput line : req.items()) {
            PurchaseOrderItemEntity item = po.getItems().stream()
                .filter(i -> i.getMaterial().getId().equals(line.materialId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Material ID " + line.materialId() + " not present on PO " + po.getPoNumber()));
            int remaining = item.getOrderedQty() - item.getReceivedQty();
            if (line.receivedQty() > remaining) {
                throw new BadRequestException("Received quantity exceeds remaining open quantity (" + remaining + ") for SKU " + item.getMaterial().getSku());
            }
            item.setReceivedQty(item.getReceivedQty() + line.receivedQty());
            totalReceivedNow += line.receivedQty();
            receivedValue = receivedValue.add(item.getUnitPrice().multiply(BigDecimal.valueOf(line.receivedQty())));

            inventoryService.adjustStock(new StockAdjustRequest(
                po.getWarehouse().getId(),
                item.getMaterial().getId(),
                StockMovementType.GOODS_RECEIPT,
                line.receivedQty(),
                po.getPoNumber(),
                "GRN Receipt"
            ));
        }

        boolean allReceived = po.getItems().stream().allMatch(i -> i.getReceivedQty() >= i.getOrderedQty());
        po.setStatus(allReceived ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
        poRepo.save(po);

        GoodsReceiptEntity grn = grnRepo.save(GoodsReceiptEntity.builder()
            .grnNumber("GRN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .purchaseOrder(po)
            .receivedBy(validators.currentUsername())
            .receivedQtyTotal(totalReceivedNow)
            .notes(req.notes())
            .build());

        if (receivedValue.compareTo(BigDecimal.ZERO) > 0) {
            expenseRepo.save(ExpenseEntity.builder()
                .expenseCode("EXP-PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .miningSite(po.getWarehouse().getMiningSite())
                .category(ExpenseCategory.PROCUREMENT)
                .amount(receivedValue)
                .expenseDate(LocalDate.now())
                .description("Goods receipt " + grn.getGrnNumber() + " against " + po.getPoNumber())
                .recordedBy(validators.currentUsername())
                .build());
        }

        auditHelper.record("GOODS_RECEIPT", "PURCHASE_ORDER", po.getId().toString(), null, grn.getGrnNumber() + " qty=" + totalReceivedNow);
        return new GoodsReceiptDto(grn.getId(), grn.getGrnNumber(), po.getPoNumber(), grn.getReceivedBy(), grn.getReceivedQtyTotal(), grn.getNotes(), grn.getReceivedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoodsReceiptDto> listGoodsReceipts() {
        return grnRepo.findAll().stream()
            .map(g -> new GoodsReceiptDto(g.getId(), g.getGrnNumber(), g.getPurchaseOrder().getPoNumber(), g.getReceivedBy(), g.getReceivedQtyTotal(), g.getNotes(), g.getReceivedAt()))
            .toList();
    }
}
