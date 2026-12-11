package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.SiteStatus;
import java.util.List;

public interface SiteAndMineralService {
    List<MiningSiteDto> listSites();
    MiningSiteDto createSite(MiningSiteRequest request);
    MiningSiteDto updateSite(Long id, MiningSiteRequest request);
    MiningSiteDto toggleSiteStatus(Long id, SiteStatus status);
    List<DepartmentDto> listDepartments(Long siteId);
    DepartmentDto createDepartment(DepartmentRequest request);
    List<MineralDto> listMinerals();
    MineralDto createMineral(MineralRequest request);
    List<ResourceRecordDto> listResourceRecords(Long siteId);
    ResourceRecordDto createResourceRecord(ResourceRecordRequest request);
}
