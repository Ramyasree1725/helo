package com.mineops.service.impl;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.entity.*;
import com.mineops.enums.EmploymentStatus;
import com.mineops.enums.LeaveStatus;
import com.mineops.exception.MineOpsExceptions.*;
import com.mineops.mapper.MineOpsMapper;
import com.mineops.repository.IdentityRepositories.*;
import com.mineops.repository.WorkforceComplianceRepositories.*;
import com.mineops.service.WorkforceService;
import com.mineops.util.AuditHelper;
import com.mineops.validation.MineOpsValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkforceServiceImpl implements WorkforceService {
    private final EmployeeRepo employeeRepo;
    private final DepartmentRepo departmentRepo;
    private final MiningSiteRepo siteRepo;
    private final AttendanceRepo attendanceRepo;
    private final LeaveRequestRepo leaveRepo;
    private final ShiftRecordRepo shiftRepo;
    private final AuditHelper auditHelper;
    private final MineOpsValidators validators;

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDto> listEmployees(Long siteId, String search, Pageable pageable) {
        Long eff = validators.resolveEffectiveSiteFilter(siteId);
        Page<EmployeeEntity> page;
        if (search != null && !search.isBlank()) {
            page = employeeRepo.findByFullNameContainingIgnoreCaseOrEmployeeCodeContainingIgnoreCase(search, search, pageable);
        } else if (eff != null) {
            page = employeeRepo.findByAssignedSiteId(eff, pageable);
        } else {
            page = employeeRepo.findAll(pageable);
        }
        return page.map(MineOpsMapper::toEmployeeDto);
    }

    @Override
    public EmployeeDto createEmployee(EmployeeRequest req) {
        validators.enforceSiteAccessIfScoped(req.assignedSiteId());
        if (employeeRepo.existsByEmployeeCode(req.employeeCode())) {
            throw new ConflictException("Employee ID already exists: " + req.employeeCode());
        }
        if (employeeRepo.existsByEmail(req.email())) {
            throw new ConflictException("Employee email already exists: " + req.email());
        }
        DepartmentEntity dept = departmentRepo.findById(req.departmentId()).orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        MiningSiteEntity site = siteRepo.findById(req.assignedSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));

        EmployeeEntity saved = employeeRepo.save(EmployeeEntity.builder()
            .employeeCode(req.employeeCode())
            .fullName(req.fullName())
            .email(req.email())
            .phone(req.phone())
            .department(dept)
            .designation(req.designation())
            .assignedSite(site)
            .joiningDate(req.joiningDate())
            .employmentStatus(EmploymentStatus.ACTIVE)
            .monthlySalary(req.monthlySalary())
            .build());
        auditHelper.record("CREATE_EMPLOYEE", "EMPLOYEE", saved.getId().toString(), null, saved.getEmployeeCode());
        return MineOpsMapper.toEmployeeDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceDto> listAttendance() {
        return attendanceRepo.findAll().stream().map(MineOpsMapper::toAttendanceDto).toList();
    }

    @Override
    public AttendanceDto recordAttendance(AttendanceRequest req) {
        EmployeeEntity emp = employeeRepo.findById(req.employeeId()).orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        AttendanceEntity att = attendanceRepo.findByEmployeeIdAndAttendanceDate(req.employeeId(), req.attendanceDate())
            .orElse(AttendanceEntity.builder().employee(emp).attendanceDate(req.attendanceDate()).build());
        att.setStatus(req.status());
        att.setHoursWorked(req.hoursWorked());
        att.setRemarks(req.remarks());
        AttendanceEntity saved = attendanceRepo.save(att);
        return MineOpsMapper.toAttendanceDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestDto> listLeaveRequests() {
        return leaveRepo.findAll().stream().map(MineOpsMapper::toLeaveDto).toList();
    }

    @Override
    public LeaveRequestDto createLeaveRequest(LeaveRequestCreate req) {
        EmployeeEntity emp = employeeRepo.findById(req.employeeId()).orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        LeaveRequestEntity saved = leaveRepo.save(LeaveRequestEntity.builder()
            .employee(emp)
            .startDate(req.startDate())
            .endDate(req.endDate())
            .leaveType(req.leaveType())
            .reason(req.reason())
            .status(LeaveStatus.PENDING)
            .build());
        return MineOpsMapper.toLeaveDto(saved);
    }

    @Override
    public LeaveRequestDto updateLeaveStatus(Long id, LeaveStatus status) {
        LeaveRequestEntity lr = leaveRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
        lr.setStatus(status);
        lr.setApprovedBy(validators.currentUsername());
        return MineOpsMapper.toLeaveDto(leaveRepo.save(lr));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftRecordDto> listShifts() {
        return shiftRepo.findAll().stream().map(MineOpsMapper::toShiftDto).toList();
    }

    @Override
    public ShiftRecordDto createShift(ShiftRecordRequest req) {
        EmployeeEntity emp = employeeRepo.findById(req.employeeId()).orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        MiningSiteEntity site = siteRepo.findById(req.miningSiteId()).orElseThrow(() -> new ResourceNotFoundException("Site not found"));
        ShiftRecordEntity saved = shiftRepo.save(ShiftRecordEntity.builder()
            .employee(emp)
            .miningSite(site)
            .shiftDate(req.shiftDate())
            .shiftName(req.shiftName())
            .supervisorName(req.supervisorName())
            .build());
        return MineOpsMapper.toShiftDto(saved);
    }
}
