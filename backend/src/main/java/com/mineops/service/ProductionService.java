package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.ProductionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductionService {
    Page<ProductionRecordDto> listProduction(Long siteId, Pageable pageable);
    ProductionRecordDto recordProduction(ProductionRequest request);
    ProductionRecordDto updateProductionStatus(Long id, ProductionStatus status);
    List<ProductionTargetDto> listTargets();
    ProductionTargetDto createTarget(ProductionTargetRequest request);
}
