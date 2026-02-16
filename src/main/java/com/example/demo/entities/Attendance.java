package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "attendances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "clock_in", nullable = false)
    private LocalDateTime clockIn;

    @Column(name = "clock_out")
    private LocalDateTime clockOut;

    @Column(name = "duration_minutes")
    private Long durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status;

    @Column(length = 500)
    private String notes;

    // Break tracking fields
    @Column(name = "total_break_minutes")
    private Integer totalBreakMinutes;

    @Column(name = "is_on_break")
    private Boolean isOnBreak;

    @Column(name = "current_break_start")
    private LocalDateTime currentBreakStart;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Initialize default values
    @PrePersist
    protected void onCreate() {
        if (totalBreakMinutes == null) {
            totalBreakMinutes = 0;
        }
        if (isOnBreak == null) {
            isOnBreak = false;
        }
    }

    // Calculate duration when clock out happens
    public void calculateDuration() {
        if (clockIn != null && clockOut != null) {
            Duration duration = Duration.between(clockIn, clockOut);
            long totalMinutes = duration.toMinutes();

            // Subtract break time from working time
            if (totalBreakMinutes != null) {
                totalMinutes -= totalBreakMinutes;
            }

            this.durationMinutes = Math.max(0, totalMinutes); // Ensure non-negative
        }
    }

    // Helper method to format duration
    public String getFormattedDuration() {
        if (durationMinutes == null) return "N/A";
        long hours = durationMinutes / 60;
        long mins = durationMinutes % 60;
        return String.format("%d hours %d minutes", hours, mins);
    }

    // Helper method to format break time
    public String getFormattedBreakTime() {
        if (totalBreakMinutes == null || totalBreakMinutes == 0) return "No breaks";
        long hours = totalBreakMinutes / 60;
        long mins = totalBreakMinutes % 60;
        return String.format("%d hours %d minutes", hours, mins);
    }

    // Start a break
    public void startBreak() {
        this.isOnBreak = true;
        this.currentBreakStart = LocalDateTime.now();
    }

    // End a break
    public void endBreak() {
        if (isOnBreak && currentBreakStart != null) {
            Duration breakDuration = Duration.between(currentBreakStart, LocalDateTime.now());
            long breakMinutes = breakDuration.toMinutes();

            if (totalBreakMinutes == null) {
                totalBreakMinutes = 0;
            }
            totalBreakMinutes += (int) breakMinutes;

            this.isOnBreak = false;
            this.currentBreakStart = null;
        }
    }
}