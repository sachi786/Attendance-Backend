package com.example.demo.dtos;

import lombok.*;

import java.time.LocalDateTime;

// ============= ATTENDANCE SESSION DTO =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSessionDto {
    private Boolean isSessionActive;
    private Boolean isClockedIn;
    private Boolean isOnBreak;
    private AttendanceDto todayAttendance;
    private LocalDateTime currentBreakStart;
    private Integer totalBreakMinutes;
}
