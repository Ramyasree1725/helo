package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.SiteStatus;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.IdentityRepositories.*;
import com.mineops.repository.OperationsRepositories.*;
import com.mineops.service.SiteAndMineralService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SiteAndMineralServiceImpl implements SiteAndMineralService {
    private final MiningSiteRepo siteRepo;
    private final DepartmentRepo departmentRepo;
    private final MineralRepo mineralRepo;
    private final ResourceRecordRepo resourceRecordRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<MiningSiteDto> listSites() {
        Long scoped = validators.resolveEffectiveSiteFilter(null);
        return siteRepo.findAll().stream()
            .filter(s -> scoped == null || s.getId().equals(scoped))
            .map(MineOpsMapper::toSiteDto)
            .toList();
    }

    @Override
    public MiningSiteDto createSite(MiningSiteRequest req) {
        if (siteRepo.existsBySiteCode(req.siteCode())) {
            throw new ConflictException("Mining site code already exists: " + req.siteCode());
        }
        MiningSiteEntity saved = siteRepo.save(MiningSiteEntity.builder()
            .siteCode(req.siteCode())
            .siteName(req.siteName())
            .siteAddress(req.siteAddress())
            .miningCategory(req.miningCategory())
            .siteManagerName(req.siteManagerName())
            .registrationDetails(req.registrationDetails())
            .establishmentDate(req.establishmentDate())
            .contactInfo(req.contactInfo())
            .operationalStatus(SiteStatus.ACTIVE)
            .build());
        auditHelper.record("CREATE_SITE", "MINING_SITE", saved.getId().toString(), null, saved.getSiteCode() + " - " + saved.getSiteName());
        return MineOpsMapper.toSiteDto(saved);
    }

    @Override
    public MiningSiteDto updateSite(Long id, MiningSiteRequest req) {
        validators.enforceSiteAccessIfScoped(id);
        MiningSiteEntity site = siteRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
        if (!site.getSiteCode().equals(req.siteCode()) && siteRepo.existsBySiteCode(req.siteCode())) {
            throw new ConflictException("Mining site code already exists: " + req.siteCode());
        }
        site.setSiteCode(req.siteCode());
        site.setSiteName(req.siteName());
        site.setSiteAddress(req.siteAddress());
        site.setMiningCategory(req.miningCategory());
        site.setSiteManagerName(req.siteManagerName());
        site.setRegistrationDetails(req.registrationDetails());
        site.setEstablishmentDate(req.establishmentDate());
        site.setContactInfo(req.contactInfo());
        MiningSiteEntity saved = siteRepo.save(site);
        auditHelper.record("UPDATE_SITE", "MINING_SITE", id.toString(), null, saved.getSiteName());
        return MineOpsMapper.toSiteDto(saved);
    }

    @Override
    public MiningSiteDto toggleSiteStatus(Long id, SiteStatus status) {
        MiningSiteEntity site = siteRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Site not found: " + id));
        String prev = site.getOperationalStatus().name();
        site.setOperationalStatus(status);
        MiningSiteEntity saved = siteRepo.save(site);
        auditHelper.record("STATUS_CHANGE_SITE", "MINING_SITE", id.toString(), prev, status.name());
        return MineOpsMapper.toSiteDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> listDepartments(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<DepartmentEntity> list = eff != null ? departmentRepo.findBySiteId(eff) : departmentRepo.findAll();
        return list.stream().map(MineOpsMapper::toDepartmentDto).toList();
    }

    @Override
    public DepartmentDto createDepartment(DepartmentRequest req) {
        validators.enforceSiteAccessIfScoped(req.siteId());
        if (departmentRepo.existsByCode(req.code())) {
            throw new ConflictException("Department code already exists: " + req.code());
        }
        MiningSiteEntity site = siteRepo.findById(req.siteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        DepartmentEntity saved = departmentRepo.save(DepartmentEntity.builder()
            .code(req.code())
            .name(req.name())
            .site(site)
            .headName(req.headName())
            .build());
        auditHelper.record("CREATE_DEPARTMENT", "DEPARTMENT", saved.getId().toString(), null, saved.getCode());
        return MineOpsMapper.toDepartmentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MineralDto> listMinerals() {
        return mineralRepo.findAll().stream().map(MineOpsMapper::toMineralDto).toList();
    }

    @Override
    public MineralDto createMineral(MineralRequest req) {
        if (mineralRepo.existsByResourceCode(req.resourceCode())) {
            throw new ConflictException("Resource code already exists: " + req.resourceCode());
        }
        MineralEntity saved = mineralRepo.save(MineralEntity.builder()
            .resourceCode(req.resourceCode())
            .mineralName(req.mineralName())
            .mineralCategory(req.mineralCategory())
            .measurementUnit(req.measurementUnit())
            .classification(req.classification())
            .build());
        auditHelper.record("CREATE_MINERAL", "MINERAL", saved.getId().toString(), null, saved.getResourceCode());
        return MineOpsMapper.toMineralDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResourceRecordDto> listResourceRecords(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<ResourceRecordEntity> list = eff != null ? resourceRecordRepo.findByMiningSiteId(eff) : resourceRecordRepo.findAll();
        return list.stream().map(MineOpsMapper::toResourceRecordDto).toList();
    }

    @Override
    public ResourceRecordDto createResourceRecord(ResourceRecordRequest req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        MineralEntity mineral = mineralRepo.findById(req.mineralId()).orElseThrow(() -> new ResourceNotFoundException("Mineral not found"));
        ResourceRecordEntity saved = resourceRecordRepo.save(ResourceRecordEntity.builder()
            .miningSite(site)
            .mineral(mineral)
            .estimatedQuantity(req.estimatedQuantity())
            .recordedProductionQty(BigDecimal.ZERO)
            .recordStatus(req.recordStatus())
            .build());
        auditHelper.record("CREATE_RESOURCE_RECORD", "RESOURCE_RECORD", saved.getId().toString(), null, mineral.getMineralName() + " @ " + site.getSiteCode());
        return MineOpsMapper.toResourceRecordDto(saved);
    }
}
