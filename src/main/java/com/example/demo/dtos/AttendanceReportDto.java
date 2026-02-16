package com.example.demo.dtos;

import lombok.*;

// ============= ATTENDANCE REPORT DTO =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceReportDto {
    private String userName;
    private String userEmail;
    private Integer totalPresentDays;
    private Integer totalAbsentDays;
    private Integer totalHalfDays;
    private Integer totalLeaveDays;
    private Long totalWorkingMinutes;
    private String totalWorkingHours;
    private Double averageHoursPerDay;
    private java.util.List<AttendanceDto> attendanceRecords;
}
