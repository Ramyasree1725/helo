package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.EquipmentStatus;
import java.util.List;

public interface EquipmentAndMaintenanceService {
    List<EquipmentCategoryDto> listCategories();
    List<EquipmentDto> listEquipment(Long siteId);
    EquipmentDto createEquipment(EquipmentRequest request);
    EquipmentDto updateStatus(Long id, EquipmentStatus status);
    List<MaintenanceRequestDto> listMaintenanceRequests(Long siteId);
    MaintenanceRequestDto createMaintenanceRequest(MaintenanceRequestCreate request);
    MaintenanceRequestDto transitionMaintenance(Long id, MaintenanceActionDto action);
}
