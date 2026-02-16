package com.example.demo.service.Impl;

import com.example.demo.Helper.UserHelper;
import com.example.demo.dtos.*;
import com.example.demo.entities.Attendance;
import com.example.demo.entities.AttendanceStatus;
import com.example.demo.entities.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // ================= GET ATTENDANCE SESSION (BY EMAIL) =================
    @Override
    public AttendanceSessionDto getAttendanceSessionByEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();
        Optional<Attendance> todayAttendance = attendanceRepository.findByUserAndDate(user, today);

        if (todayAttendance.isEmpty()) {
            // No attendance session for today
            return AttendanceSessionDto.builder()
                    .isSessionActive(false)
                    .isClockedIn(false)
                    .isOnBreak(false)
                    .todayAttendance(null)
                    .currentBreakStart(null)
                    .totalBreakMinutes(0)
                    .build();
        }

        Attendance attendance = todayAttendance.get();
        boolean isClockedIn = attendance.getClockOut() == null;

        return AttendanceSessionDto.builder()
                .isSessionActive(true)
                .isClockedIn(isClockedIn)
                .isOnBreak(attendance.getIsOnBreak() != null && attendance.getIsOnBreak())
                .todayAttendance(convertToDto(attendance))
                .currentBreakStart(attendance.getCurrentBreakStart())
                .totalBreakMinutes(attendance.getTotalBreakMinutes() != null ? attendance.getTotalBreakMinutes() : 0)
                .build();
    }

    // ================= CLOCK IN (BY EMAIL) =================
    @Override
    @Transactional
    public AttendanceDto clockInByEmail(String userEmail, ClockInRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        // Check if already clocked in today
        Optional<Attendance> existingAttendance = attendanceRepository
                .findByUserAndDate(user, today);

        if (existingAttendance.isPresent()) {
            Attendance attendance = existingAttendance.get();
            if (attendance.getClockOut() == null) {
                throw new IllegalStateException("Already clocked in for today");
            }
            throw new IllegalStateException("Already completed attendance for today");
        }

        // Create new attendance record
        Attendance attendance = Attendance.builder()
                .user(user)
                .date(today)
                .clockIn(LocalDateTime.now())
                .status(AttendanceStatus.PRESENT)
                .notes(request != null ? request.getNotes() : null)
                .totalBreakMinutes(0)
                .isOnBreak(false)
                .build();

        Attendance savedAttendance = attendanceRepository.save(attendance);
        return convertToDto(savedAttendance);
    }

    // ================= CLOCK OUT (BY EMAIL) =================
    @Override
    @Transactional
    public AttendanceDto clockOutByEmail(String userEmail, ClockOutRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        // Find today's attendance
        Attendance attendance = attendanceRepository.findByUserAndDate(user, today)
                .orElseThrow(() -> new ResourceNotFoundException("No clock-in record found for today. Please clock in first."));

        // Check if already clocked out
        if (attendance.getClockOut() != null) {
            throw new IllegalStateException("Already clocked out for today");
        }

        // If on break, end the break first
        if (attendance.getIsOnBreak() != null && attendance.getIsOnBreak()) {
            attendance.endBreak();
        }

        // Update clock out time
        attendance.setClockOut(LocalDateTime.now());
        attendance.calculateDuration();
        attendance.setStatus(AttendanceStatus.COMPLETED);

        // Update notes if provided
        if (request != null && request.getNotes() != null && !request.getNotes().isEmpty()) {
            String existingNotes = attendance.getNotes() != null ? attendance.getNotes() : "";
            String separator = existingNotes.isEmpty() ? "" : " | ";
            attendance.setNotes(existingNotes + separator + "Clock-out: " + request.getNotes());
        }

        Attendance updatedAttendance = attendanceRepository.save(attendance);
        return convertToDto(updatedAttendance);
    }

    // ================= BREAK IN (BY EMAIL) =================
    @Override
    @Transactional
    public AttendanceDto breakInByEmail(String userEmail, BreakRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        // Find today's attendance
        Attendance attendance = attendanceRepository.findByUserAndDate(user, today)
                .orElseThrow(() -> new ResourceNotFoundException("No clock-in record found for today. Please clock in first."));

        // Check if already clocked out
        if (attendance.getClockOut() != null) {
            throw new IllegalStateException("Cannot start break after clocking out");
        }

        // Check if already on break
        if (attendance.getIsOnBreak() != null && attendance.getIsOnBreak()) {
            throw new IllegalStateException("Already on break");
        }

        // Start break
        attendance.startBreak();

        // Add notes if provided
        if (request != null && request.getNotes() != null && !request.getNotes().isEmpty()) {
            String existingNotes = attendance.getNotes() != null ? attendance.getNotes() : "";
            String separator = existingNotes.isEmpty() ? "" : " | ";
            attendance.setNotes(existingNotes + separator + "Break started: " + request.getNotes());
        }

        Attendance updatedAttendance = attendanceRepository.save(attendance);
        return convertToDto(updatedAttendance);
    }

    // ================= BREAK OUT (BY EMAIL) =================
    @Override
    @Transactional
    public AttendanceDto breakOutByEmail(String userEmail, BreakRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        // Find today's attendance
        Attendance attendance = attendanceRepository.findByUserAndDate(user, today)
                .orElseThrow(() -> new ResourceNotFoundException("No clock-in record found for today. Please clock in first."));

        // Check if on break
        if (attendance.getIsOnBreak() == null || !attendance.getIsOnBreak()) {
            throw new IllegalStateException("Not currently on break");
        }

        // End break
        attendance.endBreak();

        // Add notes if provided
        if (request != null && request.getNotes() != null && !request.getNotes().isEmpty()) {
            String existingNotes = attendance.getNotes() != null ? attendance.getNotes() : "";
            String separator = existingNotes.isEmpty() ? "" : " | ";
            attendance.setNotes(existingNotes + separator + "Break ended: " + request.getNotes());
        }

        Attendance updatedAttendance = attendanceRepository.save(attendance);
        return convertToDto(updatedAttendance);
    }

    // ================= GET TODAY'S ATTENDANCE (BY EMAIL) =================
    @Override
    public AttendanceDto getTodayAttendanceByEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByUserAndDate(user, today)
                .orElseThrow(() -> new ResourceNotFoundException("No attendance record found for today"));

        return convertToDto(attendance);
    }

    // ================= GET ATTENDANCE HISTORY (BY EMAIL) =================
    @Override
    public List<AttendanceDto> getAttendanceHistoryByEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        List<Attendance> attendances = attendanceRepository.findByUserOrderByDateDesc(user);

        return attendances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ================= GET ATTENDANCE BY DATE RANGE (BY EMAIL) =================
    @Override
    public List<AttendanceDto> getAttendanceByDateRangeByEmail(String userEmail, String startDate, String endDate) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start = LocalDate.parse(startDate, formatter);
        LocalDate end = LocalDate.parse(endDate, formatter);

        List<Attendance> attendances = attendanceRepository
                .findByUserAndDateBetweenOrderByDateDesc(user, start, end);

        return attendances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ================= GET MONTHLY REPORT (BY EMAIL) =================
    @Override
    public AttendanceReportDto getMonthlyReportByEmail(String userEmail, int month, int year) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        // Get all attendance records for the month
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        List<Attendance> attendances = attendanceRepository
                .findByUserAndDateBetweenOrderByDateDesc(user, startDate, endDate);

        // Calculate statistics
        int presentDays = (int) attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT ||
                        a.getStatus() == AttendanceStatus.COMPLETED)
                .count();

        int absentDays = (int) attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();

        int halfDays = (int) attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY)
                .count();

        int leaveDays = (int) attendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE)
                .count();

        long totalMinutes = attendances.stream()
                .filter(a -> a.getDurationMinutes() != null)
                .mapToLong(Attendance::getDurationMinutes)
                .sum();

        long totalHours = totalMinutes / 60;
        long remainingMinutes = totalMinutes % 60;
        String formattedTotal = String.format("%d hours %d minutes", totalHours, remainingMinutes);

        double avgHoursPerDay = presentDays > 0 ? (double) totalMinutes / presentDays / 60.0 : 0.0;

        List<AttendanceDto> attendanceDtos = attendances.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return AttendanceReportDto.builder()
                .userName(user.getName())
                .userEmail(user.getEmail())
                .totalPresentDays(presentDays)
                .totalAbsentDays(absentDays)
                .totalHalfDays(halfDays)
                .totalLeaveDays(leaveDays)
                .totalWorkingMinutes(totalMinutes)
                .totalWorkingHours(formattedTotal)
                .averageHoursPerDay(Math.round(avgHoursPerDay * 100.0) / 100.0)
                .attendanceRecords(attendanceDtos)
                .build();
    }

    // ================= CHECK IF USER IS CLOCKED IN (BY EMAIL) =================
    @Override
    public boolean isUserClockedInByEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        return attendanceRepository.findByUserAndDate(user, today)
                .map(attendance -> attendance.getClockOut() == null)
                .orElse(false);
    }

    // ================= CHECK IF USER IS ON BREAK (BY EMAIL) =================
    @Override
    public boolean isUserOnBreakByEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        LocalDate today = LocalDate.now();

        return attendanceRepository.findByUserAndDate(user, today)
                .map(attendance -> attendance.getIsOnBreak() != null && attendance.getIsOnBreak())
                .orElse(false);
    }

    // ================= GET ATTENDANCE BY ID =================
    @Override
    public AttendanceDto getAttendanceById(String attendanceId) {
        UUID id = UserHelper.parseUUID(attendanceId);
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));
        return convertToDto(attendance);
    }

    private AttendanceDto convertToDto(Attendance attendance) {

        AttendanceDto dto = new AttendanceDto();

        dto.setId(attendance.getId());

        if (attendance.getUser() != null) {
            dto.setUserId(attendance.getUser().getId());
            dto.setUserName(attendance.getUser().getName());
            dto.setUserEmail(attendance.getUser().getEmail());
        }

        dto.setDate(attendance.getDate());
        dto.setClockIn(attendance.getClockIn());
        dto.setClockOut(attendance.getClockOut());
        dto.setDurationMinutes(attendance.getDurationMinutes());
        dto.setFormattedDuration(attendance.getFormattedDuration());
        dto.setNotes(attendance.getNotes());
        dto.setCreatedAt(attendance.getCreatedAt());
        dto.setUpdatedAt(attendance.getUpdatedAt());

        dto.setStatus(
                attendance.getStatus() != null
                        ? attendance.getStatus().name()
                        : null
        );

        dto.setTotalBreakMinutes(attendance.getTotalBreakMinutes());
        dto.setFormattedBreakTime(attendance.getFormattedBreakTime());
        dto.setIsOnBreak(attendance.getIsOnBreak());
        dto.setCurrentBreakStart(attendance.getCurrentBreakStart());

        return dto;
    }

}