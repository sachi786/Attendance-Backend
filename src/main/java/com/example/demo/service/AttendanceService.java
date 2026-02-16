package com.example.demo.service;

import com.example.demo.dtos.*;

import java.util.List;

public interface AttendanceService {

    // ============= EMAIL-BASED METHODS (Primary) =============

    // Session Management
    AttendanceSessionDto getAttendanceSessionByEmail(String userEmail);

    // Clock In/Out Operations
    AttendanceDto clockInByEmail(String userEmail, ClockInRequest request);
    AttendanceDto clockOutByEmail(String userEmail, ClockOutRequest request);

    // Break Operations
    AttendanceDto breakInByEmail(String userEmail, BreakRequest request);
    AttendanceDto breakOutByEmail(String userEmail, BreakRequest request);

    // Attendance Queries
    AttendanceDto getTodayAttendanceByEmail(String userEmail);
    List<AttendanceDto> getAttendanceHistoryByEmail(String userEmail);
    List<AttendanceDto> getAttendanceByDateRangeByEmail(String userEmail, String startDate, String endDate);
    AttendanceReportDto getMonthlyReportByEmail(String userEmail, int month, int year);

    // Status Checks
    boolean isUserClockedInByEmail(String userEmail);
    boolean isUserOnBreakByEmail(String userEmail);

    // ============= UUID-BASED METHODS (For compatibility) =============

    AttendanceDto getAttendanceById(String attendanceId);
}