package com.mineops;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.*;
import com.mineops.exception.MineOpsExceptions.BadRequestException;
import com.mineops.exception.MineOpsExceptions.ConflictException;
import com.mineops.repository.IdentityRepositories.MiningSiteRepo;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.repository.SupplyChainRepositories.*;
import com.mineops.service.impl.InventoryServiceImpl;
import com.mineops.service.impl.ProductionServiceImpl;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MineOpsServiceUnitTest {

    @Mock private WarehouseRepo warehouseRepo;
    @Mock private MaterialCategoryRepo matCatRepo;
    @Mock private MaterialRepo materialRepo;
    @Mock private InventoryRepo inventoryRepo;
    @Mock private InventoryMovementRepo movementRepo;
    @Mock private AuditHelper auditHelper;
    @Mock private MineOpsValidators validators;

    @InjectMocks private InventoryServiceImpl inventoryService;

    @Mock private ProductionRecordRepo prodRepo;
    @Mock private ProductionTargetRepo targetRepo;
    @Mock private MiningSiteRepo siteRepo;
    @Mock private MineralRepo mineralRepo;
    @Mock private ResourceRecordRepo resourceRecordRepo;

    @InjectMocks private ProductionServiceImpl productionService;

    @Test
    void rejectsNegativeInventoryAdjustment() {
        MiningSiteEntity site = MiningSiteEntity.builder().id(1L).siteCode("S1").siteName("Site 1").build();
        WarehouseEntity wh = WarehouseEntity.builder().id(1L).code("WH1").miningSite(site).build();
        MaterialCategoryEntity cat = MaterialCategoryEntity.builder().id(1L).name("Spares").build();
        MaterialEntity mat = MaterialEntity.builder().id(1L).sku("SKU-1").name("Filter").category(cat).unitCost(BigDecimal.TEN).reorderLevel(5).build();
        InventoryEntity inv = InventoryEntity.builder().id(1L).warehouse(wh).material(mat).quantityOnHand(3).build();

        when(warehouseRepo.findById(1L)).thenReturn(Optional.of(wh));
        when(materialRepo.findById(1L)).thenReturn(Optional.of(mat));
        when(inventoryRepo.findByWarehouseIdAndMaterialId(1L, 1L)).thenReturn(Optional.of(inv));

        StockAdjustRequest req = new StockAdjustRequest(1L, 1L, StockMovementType.ISSUE, -5, "REF-1", "Issue exceeding stock");
        assertThrows(BadRequestException.class, () -> inventoryService.adjustStock(req));
    }

    @Test
    void preventsModifyingClosedProductionRecord() {
        MiningSiteEntity site = MiningSiteEntity.builder().id(1L).siteCode("S1").siteName("Site 1").build();
        ProductionRecordEntity rec = ProductionRecordEntity.builder()
            .id(10L).productionRef("PROD-LOCKED").miningSite(site).status(ProductionStatus.APPROVED).build();
        when(prodRepo.findById(10L)).thenReturn(Optional.of(rec));

        assertThrows(ConflictException.class, () -> productionService.updateProductionStatus(10L, ProductionStatus.REJECTED));
    }
}
