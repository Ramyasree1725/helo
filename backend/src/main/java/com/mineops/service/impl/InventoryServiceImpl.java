package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.SupplyChainRepositories.*;
import com.mineops.service.InventoryService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {
    private final WarehouseRepo warehouseRepo;
    private final MaterialCategoryRepo categoryRepo;
    private final MaterialRepo materialRepo;
    private final InventoryRepo inventoryRepo;
    private final InventoryMovementRepo movementRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<WarehouseDto> listWarehouses() {
        Long eff = validators.resolveEffectiveSiteFilter(null);
        return warehouseRepo.findAll().stream()
            .filter(w -> eff == null || w.getMiningSite().getId().equals(eff))
            .map(MineOpsMapper::toWarehouseDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialDto> listMaterials() {
        return materialRepo.findAll().stream().map(MineOpsMapper::toMaterialDto).toList();
    }

    @Override
    public MaterialDto createMaterial(MaterialRequest req) {
        if (materialRepo.existsBySku(req.sku())) {
            throw new ConflictException("Duplicate material SKU: " + req.sku());
        }
        MaterialCategoryEntity cat = categoryRepo.findById(req.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Material category not found"));
        MaterialEntity saved = materialRepo.save(MaterialEntity.builder()
            .sku(req.sku())
            .name(req.name())
            .category(cat)
            .unitOfMeasure(req.unitOfMeasure())
            .unitCost(req.unitCost())
            .reorderLevel(req.reorderLevel())
            .build());
        auditHelper.record("CREATE_MATERIAL", "MATERIAL", saved.getId().toString(), null, saved.getSku());
        return MineOpsMapper.toMaterialDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryDto> listInventory(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<InventoryEntity> list = eff != null ? inventoryRepo.findByWarehouseMiningSiteId(eff) : inventoryRepo.findAll();
        return list.stream().map(MineOpsMapper::toInventoryDto).toList();
    }

    @Override
    public InventoryDto adjustStock(StockAdjustRequest req) {
        WarehouseEntity wh = warehouseRepo.findById(req.warehouseId()).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        validators.enforceSiteAccessIfScoped(wh.getMiningSite().getId());
        MaterialEntity mat = materialRepo.findById(req.materialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));

        InventoryEntity inv = inventoryRepo.findByWarehouseIdAndMaterialId(wh.getId(), mat.getId())
            .orElseGet(() -> inventoryRepo.save(InventoryEntity.builder()
                .warehouse(wh)
                .material(mat)
                .quantityOnHand(0)
                .build()));

        int prev = inv.getQuantityOnHand();
        int next = prev + req.quantityDelta();
        if (next < 0) {
            throw new BadRequestException("Stock quantity cannot become negative for SKU " + mat.getSku() + " (current=" + prev + ", delta=" + req.quantityDelta() + ")");
        }
        inv.setQuantityOnHand(next);
        InventoryEntity saved = inventoryRepo.save(inv);

        movementRepo.save(InventoryMovementEntity.builder()
            .inventory(saved)
            .movementType(req.movementType())
            .quantityChange(req.quantityDelta())
            .balanceAfter(next)
            .referenceCode(req.referenceCode() != null ? req.referenceCode() : "MANUAL")
            .performedBy(validators.currentUsername())
            .notes(req.notes())
            .build());

        auditHelper.record("STOCK_MOVEMENT", "INVENTORY", saved.getId().toString(), String.valueOf(prev), String.valueOf(next));
        return MineOpsMapper.toInventoryDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryMovementDto> listMovements() {
        return movementRepo.findTop100ByOrderByCreatedAtDesc().stream().map(MineOpsMapper::toMovementDto).toList();
    }
}
