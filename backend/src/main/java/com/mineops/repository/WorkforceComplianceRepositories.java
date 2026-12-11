package com.mineops.repository;

import com.mineops.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkforceComplianceRepositories {
    public interface EmployeeRepo extends JpaRepository<EmployeeEntity, Long> {
        boolean existsByEmployeeCode(String employeeCode);
        boolean existsByEmail(String email);
        Page<EmployeeEntity> findByAssignedSiteId(Long siteId, Pageable pageable);
        Page<EmployeeEntity> findByFullNameContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(String name, String code, Pageable pageable);
    }

    public interface AttendanceRepo extends JpaRepository<AttendanceEntity, Long> {
        Optional<AttendanceEntity> findByEmployeeIdAndAttendanceDate(Long empId, LocalDate date);
    }

    public interface LeaveRequestRepo extends JpaRepository<LeaveRequestEntity, Long> {}

    public interface ShiftRecordRepo extends JpaRepository<ShiftRecordEntity, Long> {}

    public interface SafetyIncidentRepo extends JpaRepository<SafetyIncidentEntity, Long> {
        boolean existsByIncidentCode(String code);
        List<SafetyIncidentEntity> findByMiningSiteId(Long siteId);
    }

    public interface SafetyInspectionRepo extends JpaRepository<SafetyInspectionEntity, Long> {
        List<SafetyInspectionEntity> findByMiningSiteId(Long siteId);
    }

    public interface CorrectiveActionRepo extends JpaRepository<CorrectiveActionEntity, Long> {
        List<CorrectiveActionEntity> findByMiningSiteId(Long siteId);
    }

    public interface EnvironmentalRecordRepo extends JpaRepository<EnvironmentalRecordEntity, Long> {
        boolean existsByRecordCode(String recordCode);
        List<EnvironmentalRecordEntity> findByMiningSiteId(Long siteId);
    }
}
