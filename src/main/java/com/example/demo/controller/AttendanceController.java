package com.example.demo.controller;

import com.example.demo.dtos.*;
import com.example.demo.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
public class AttendanceController {

    private final AttendanceService attendanceService;

    // ================= GET ATTENDANCE SESSION =================
    @GetMapping("/session")
    public ResponseEntity<?> getAttendanceSession() {
        try {
            String userEmail = getCurrentUserEmail();  // Now using email instead of userId
            AttendanceSessionDto session = attendanceService.getAttendanceSessionByEmail(userEmail);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", session);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch session: " + e.getMessage()));
        }
    }

    // ================= CLOCK IN =================
    @PostMapping("/clock-in")
    public ResponseEntity<?> clockIn(@RequestBody(required = false) ClockInRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceDto attendance = attendanceService.clockInByEmail(userEmail, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Clocked in successfully");
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to clock in: " + e.getMessage()));
        }
    }

    // ================= CLOCK OUT =================
    @PostMapping("/clock-out")
    public ResponseEntity<?> clockOut(@RequestBody(required = false) ClockOutRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceDto attendance = attendanceService.clockOutByEmail(userEmail, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Clocked out successfully");
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to clock out: " + e.getMessage()));
        }
    }

    // ================= BREAK IN =================
    @PostMapping("/break-in")
    public ResponseEntity<?> breakIn(@RequestBody(required = false) BreakRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceDto attendance = attendanceService.breakInByEmail(userEmail, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Break started successfully");
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to start break: " + e.getMessage()));
        }
    }

    // ================= BREAK OUT =================
    @PostMapping("/break-out")
    public ResponseEntity<?> breakOut(@RequestBody(required = false) BreakRequest request) {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceDto attendance = attendanceService.breakOutByEmail(userEmail, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Break ended successfully");
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to end break: " + e.getMessage()));
        }
    }

    // ================= GET TODAY'S ATTENDANCE =================
    @GetMapping("/today")
    public ResponseEntity<?> getTodayAttendance() {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceDto attendance = attendanceService.getTodayAttendanceByEmail(userEmail);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("No attendance record found for today"));
        }
    }

    // ================= GET ATTENDANCE HISTORY =================
    @GetMapping("/history")
    public ResponseEntity<?> getAttendanceHistory() {
        try {
            String userEmail = getCurrentUserEmail();
            List<AttendanceDto> history = attendanceService.getAttendanceHistoryByEmail(userEmail);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", history);
            response.put("count", history.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch history: " + e.getMessage()));
        }
    }

    // ================= GET ATTENDANCE BY DATE RANGE =================
    @GetMapping("/range")
    public ResponseEntity<?> getAttendanceByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate
    ) {
        try {
            String userEmail = getCurrentUserEmail();
            List<AttendanceDto> records = attendanceService
                    .getAttendanceByDateRangeByEmail(userEmail, startDate, endDate);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", records);
            response.put("count", records.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid date format. Use yyyy-MM-dd"));
        }
    }

    // ================= GET MONTHLY REPORT =================
    @GetMapping("/report")
    public ResponseEntity<?> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year
    ) {
        try {
            String userEmail = getCurrentUserEmail();
            AttendanceReportDto report = attendanceService.getMonthlyReportByEmail(userEmail, month, year);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", report);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Failed to generate report: " + e.getMessage()));
        }
    }

    // ================= CHECK CLOCK IN STATUS =================
    @GetMapping("/status")
    public ResponseEntity<?> getClockInStatus() {
        try {
            String userEmail = getCurrentUserEmail();
            boolean isClockedIn = attendanceService.isUserClockedInByEmail(userEmail);
            boolean isOnBreak = attendanceService.isUserOnBreakByEmail(userEmail);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("isClockedIn", isClockedIn);
            response.put("isOnBreak", isOnBreak);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to check status: " + e.getMessage()));
        }
    }

    // ================= GET ATTENDANCE BY ID =================
    @GetMapping("/{attendanceId}")
    public ResponseEntity<?> getAttendanceById(@PathVariable String attendanceId) {
        try {
            AttendanceDto attendance = attendanceService.getAttendanceById(attendanceId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", attendance);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("Attendance record not found"));
        }
    }

    // ================= HELPER METHODS =================

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Returns email from JWT
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}