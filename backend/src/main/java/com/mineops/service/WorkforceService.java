package com.mineops.service;

import com.mineops.dto.MineOpsDtos.*;
import com.mineops.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface WorkforceService {
    Page<EmployeeDto> listEmployees(Long siteId, String search, Pageable pageable);
    EmployeeDto createEmployee(EmployeeRequest request);
    List<AttendanceDto> listAttendance();
    AttendanceDto recordAttendance(AttendanceRequest request);
    List<LeaveRequestDto> listLeaveRequests();
    LeaveRequestDto createLeaveRequest(LeaveRequestCreate request);
    LeaveRequestDto updateLeaveStatus(Long id, LeaveStatus status);
    List<ShiftRecordDto> listShifts();
    ShiftRecordDto createShift(ShiftRecordRequest request);
}
