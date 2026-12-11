package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.EnvApprovalStatus;
import java.util.List;

public interface SafetyAndEnvService {
    List<SafetyIncidentDto> listIncidents(Long siteId);
    SafetyIncidentDto reportIncident(IncidentCreate request);
    SafetyIncidentDto updateIncident(Long id, IncidentUpdate request);
    List<SafetyInspectionDto> listInspections(Long siteId);
    SafetyInspectionDto createInspection(InspectionCreate request);
    List<CorrectiveActionDto> listCorrectiveActions(Long siteId);
    CorrectiveActionDto createCorrectiveAction(CorrectiveActionCreate request);
    CorrectiveActionDto closeCorrectiveAction(Long id, String notes);
    List<EnvRecordDto> listEnvironmentalRecords(Long siteId);
    EnvRecordDto createEnvironmentalRecord(EnvRecordCreate request);
    EnvRecordDto approveEnvironmentalRecord(Long id, EnvApprovalStatus status);
}
