package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import java.util.List;

public interface InventoryService {
    List<WarehouseDto> listWarehouses();
    List<MaterialDto> listMaterials();
    MaterialDto createMaterial(MaterialRequest request);
    List<InventoryDto> listInventory(Long siteId);
    InventoryDto adjustStock(StockAdjustRequest request);
    List<InventoryMovementDto> listMovements();
}
