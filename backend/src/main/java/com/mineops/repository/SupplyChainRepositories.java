package com.mineops.repository;

import com.mineops.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public class SupplyChainRepositories {
    public interface WarehouseRepo extends JpaRepository<WarehouseEntity, Long> {
        boolean existsByCode(String code);
    }

    public interface MaterialCategoryRepo extends JpaRepository<MaterialCategoryEntity, Long> {
        boolean existsByName(String name);
    }

    public interface MaterialRepo extends JpaRepository<MaterialEntity, Long> {
        boolean existsBySku(String sku);
    }

    public interface InventoryRepo extends JpaRepository<InventoryEntity, Long> {
        Optional<InventoryEntity> findByWarehouseIdAndMaterialId(Long warehouseId, Long materialId);
        List<InventoryEntity> findByWarehouseMiningSiteId(Long siteId);
    }

    public interface InventoryMovementRepo extends JpaRepository<InventoryMovementEntity, Long> {
        List<InventoryMovementEntity> findTop100ByOrderByCreatedAtDesc();
    }

    public interface SupplierRepo extends JpaRepository<SupplierEntity, Long> {
        boolean existsBySupplierCode(String supplierCode);
        boolean existsByGstin(String gstin);
    }

    public interface PurchaseRequestRepo extends JpaRepository<PurchaseRequestEntity, Long> {
        boolean existsByPrNumber(String prNumber);
        List<PurchaseRequestEntity> findByMiningSiteId(Long siteId);
    }

    public interface PurchaseOrderRepo extends JpaRepository<PurchaseOrderEntity, Long> {
        boolean existsByPoNumber(String poNumber);
        List<PurchaseOrderEntity> findByWarehouseMiningSiteId(Long siteId);
    }

    public interface GoodsReceiptRepo extends JpaRepository<GoodsReceiptEntity, Long> {}
}
