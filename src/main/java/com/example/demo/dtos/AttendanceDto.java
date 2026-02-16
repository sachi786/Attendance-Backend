package com.example.demo.dtos;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

// ============= ATTENDANCE DTO =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceDto {
    private UUID id;
    private UUID userId;
    private String userName;
    private String userEmail;
    private LocalDate date;
    private LocalDateTime clockIn;
    private LocalDateTime clockOut;
    private Long durationMinutes;
    private String formattedDuration;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Break tracking fields
    private Integer totalBreakMinutes;
    private String formattedBreakTime;
    private Boolean isOnBreak;
    private LocalDateTime currentBreakStart;
}

