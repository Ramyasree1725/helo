package com.mineops.repository;

import com.mineops.entity.*;
import com.mineops.enums.EquipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public class OperationsRepositories {
    public interface MineralRepo extends JpaRepository<MineralEntity, Long> {
        boolean existsByResourceCode(String resourceCode);
    }

    public interface ResourceRecordRepo extends JpaRepository<ResourceRecordEntity, Long> {
        List<ResourceRecordEntity> findByMiningSiteId(Long siteId);
    }

    public interface ProductionTargetRepo extends JpaRepository<ProductionTargetEntity, Long> {}

    public interface ProductionRecordRepo extends JpaRepository<ProductionRecordEntity, Long> {
        boolean existsByProductionRef(String productionRef);
        Page<ProductionRecordEntity> findByMiningSiteId(Long siteId, Pageable pageable);
        List<ProductionRecordEntity> findByMiningSiteId(Long siteId);
    }

    public interface EquipmentCategoryRepo extends JpaRepository<EquipmentCategoryEntity, Long> {
        boolean existsByName(String name);
    }

    public interface EquipmentRepo extends JpaRepository<EquipmentEntity, Long> {
        boolean existsByEquipmentCode(String equipmentCode);
        boolean existsBySerialNumber(String serialNumber);
        List<EquipmentEntity> findByAssignedSiteId(Long siteId);
        long countByCurrentStatus(EquipmentStatus status);
    }

    public interface MaintenanceRequestRepo extends JpaRepository<MaintenanceRequestEntity, Long> {
        boolean existsByRequestNumber(String requestNumber);
        List<MaintenanceRequestEntity> findByEquipmentAssignedSiteId(Long siteId);
    }

    public interface MaintenanceRecordRepo extends JpaRepository<MaintenanceRecordEntity, Long> {}
}
