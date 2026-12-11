package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.EnvApprovalStatus;
import com.mineops.enums.IncidentStatus;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.IdentityRepositories.MiningSiteRepo;
import com.mineops.repository.WorkforceComplianceRepositories.*;
import com.mineops.service.SafetyAndEnvService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SafetyAndEnvServiceImpl implements SafetyAndEnvService {
    private final SafetyIncidentRepo incidentRepo;
    private final SafetyInspectionRepo inspectionRepo;
    private final CorrectiveActionRepo actionRepo;
    private final EnvironmentalRecordRepo envRepo;
    private final MiningSiteRepo siteRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<SafetyIncidentDto> listIncidents(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<SafetyIncidentEntity> list = eff != null ? incidentRepo.findByMiningSiteId(eff) : incidentRepo.findAll();
        return list.stream().map(MineOpsMapper::toIncidentDto).toList();
    }

    @Override
    public SafetyIncidentDto reportIncident(IncidentCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        SafetyIncidentEntity saved = incidentRepo.save(SafetyIncidentEntity.builder()
            .incidentCode("INC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .title(req.title())
            .description(req.description())
            .severity(req.severity())
            .status(IncidentStatus.REPORTED)
            .reportedBy(validators.currentUsername())
            .incidentDate(req.incidentDate())
            .build());
        auditHelper.record("REPORT_INCIDENT", "SAFETY_INCIDENT", saved.getId().toString(), null, saved.getIncidentCode());
        return MineOpsMapper.toIncidentDto(saved);
    }

    @Override
    public SafetyIncidentDto updateIncident(Long id, IncidentUpdate req) {
        SafetyIncidentEntity inc = incidentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Incident not found"));
        if (inc.getStatus() == IncidentStatus.CLOSED) {
            throw new ConflictException("Closed safety records are immutable and cannot be overwritten");
        }
        String prev = inc.getStatus().name();
        inc.setStatus(req.status());
        if (req.investigationNotes() != null) {
            inc.setInvestigationNotes(req.investigationNotes());
        }
        SafetyIncidentEntity saved = incidentRepo.save(inc);
        auditHelper.record("UPDATE_INCIDENT", "SAFETY_INCIDENT", id.toString(), prev, req.status().name());
        return MineOpsMapper.toIncidentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SafetyInspectionDto> listInspections(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<SafetyInspectionEntity> list = eff != null ? inspectionRepo.findByMiningSiteId(eff) : inspectionRepo.findAll();
        return list.stream().map(MineOpsMapper::toInspectionDto).toList();
    }

    @Override
    public SafetyInspectionDto createInspection(InspectionCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        SafetyInspectionEntity saved = inspectionRepo.save(SafetyInspectionEntity.builder()
            .inspectionCode("INSP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .inspectorName(req.inspectorName())
            .inspectionDate(req.inspectionDate())
            .complianceScore(req.complianceScore())
            .findings(req.findings())
            .status(req.status())
            .build());
        auditHelper.record("CREATE_INSPECTION", "SAFETY_INSPECTION", saved.getId().toString(), null, saved.getInspectionCode());
        return MineOpsMapper.toInspectionDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionDto> listCorrectiveActions(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<CorrectiveActionEntity> list = eff != null ? actionRepo.findByMiningSiteId(eff) : actionRepo.findAll();
        return list.stream().map(MineOpsMapper::toCorrectiveActionDto).toList();
    }

    @Override
    public CorrectiveActionDto createCorrectiveAction(CorrectiveActionCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        SafetyIncidentEntity inc = req.safetyIncidentId() != null ? incidentRepo.findById(req.safetyIncidentId()).orElse(null) : null;
        CorrectiveActionEntity saved = actionRepo.save(CorrectiveActionEntity.builder()
            .safetyIncident(inc)
            .miningSite(site)
            .actionTitle(req.actionTitle())
            .assignedTo(req.assignedTo())
            .dueDate(req.dueDate())
            .status("OPEN")
            .build());
        return MineOpsMapper.toCorrectiveActionDto(saved);
    }

    @Override
    public CorrectiveActionDto closeCorrectiveAction(Long id, String notes) {
        CorrectiveActionEntity ca = actionRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Corrective action not found"));
        ca.setStatus("COMPLETED");
        ca.setCompletionNotes(notes);
        return MineOpsMapper.toCorrectiveActionDto(actionRepo.save(ca));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvRecordDto> listEnvironmentalRecords(Long siteId) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        List<EnvironmentalRecordEntity> list = eff != null ? envRepo.findByMiningSiteId(eff) : envRepo.findAll();
        return list.stream().map(MineOpsMapper::toEnvDto).toList();
    }

    @Override
    public EnvRecordDto createEnvironmentalRecord(EnvRecordCreate req) {
        validators.enforceSiteAccessIfScoped(req.miningSiteId());
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        boolean exceeds = req.measuredValue().compareTo(req.thresholdLimit()) > 0;
        EnvironmentalRecordEntity saved = envRepo.save(EnvironmentalRecordEntity.builder()
            .recordCode("ENV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .miningSite(site)
            .monitoringType(req.monitoringType())
            .measuredValue(req.measuredValue())
            .measurementUnit(req.measurementUnit())
            .thresholdLimit(req.thresholdLimit())
            .monitoringDate(req.monitoringDate())
            .recordedBy(validators.currentUsername())
            .approvalStatus(exceeds ? EnvApprovalStatus.NON_COMPLIANT_ACTION_REQUIRED : EnvApprovalStatus.PENDING_REVIEW)
            .remarks(req.remarks())
            .build());
        auditHelper.record("CREATE_ENV_RECORD", "ENVIRONMENTAL_RECORD", saved.getId().toString(), null, saved.getRecordCode());
        return MineOpsMapper.toEnvDto(saved);
    }

    @Override
    public EnvRecordDto approveEnvironmentalRecord(Long id, EnvApprovalStatus status) {
        EnvironmentalRecordEntity rec = envRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Environmental record not found"));
        String prev = rec.getApprovalStatus().name();
        rec.setApprovalStatus(status);
        rec.setApprovedBy(validators.currentUsername());
        EnvironmentalRecordEntity saved = envRepo.save(rec);
        auditHelper.record("REVIEW_ENV_RECORD", "ENVIRONMENTAL_RECORD", id.toString(), prev, status.name());
        return MineOpsMapper.toEnvDto(saved);
    }
}
