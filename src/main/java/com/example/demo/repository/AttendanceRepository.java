package com.example.demo.repository;

import com.example.demo.entities.Attendance;
import com.example.demo.entities.AttendanceStatus;
import com.example.demo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    // Aaj ka attendance check karne ke liye
    Optional<Attendance> findByUserAndDate(User user, LocalDate date);

    // User ki saari attendance history
    List<Attendance> findByUserOrderByDateDesc(User user);

    // User ki specific date range mein attendance
    List<Attendance> findByUserAndDateBetweenOrderByDateDesc(
            User user,
            LocalDate startDate,
            LocalDate endDate
    );

    // Check if user already clocked in today
    @Query("SELECT a FROM Attendance a WHERE a.user = :user AND a.date = :date AND a.status = :status")
    Optional<Attendance> findTodayActiveAttendance(
            @Param("user") User user,
            @Param("date") LocalDate date,
            @Param("status") AttendanceStatus status
    );

    // Monthly attendance count
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.user = :user AND MONTH(a.date) = :month AND YEAR(a.date) = :year")
    Long countMonthlyAttendance(
            @Param("user") User user,
            @Param("month") int month,
            @Param("year") int year
    );

    // Status wise count
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.user = :user AND a.status = :status AND MONTH(a.date) = :month AND YEAR(a.date) = :year")
    Long countByStatusInMonth(
            @Param("user") User user,
            @Param("status") AttendanceStatus status,
            @Param("month") int month,
            @Param("year") int year
    );

    // Total working minutes in a month
    @Query("SELECT COALESCE(SUM(a.durationMinutes), 0) FROM Attendance a WHERE a.user = :user AND MONTH(a.date) = :month AND YEAR(a.date) = :year")
    Long sumWorkingMinutesInMonth(
            @Param("user") User user,
            @Param("month") int month,
            @Param("year") int year
    );
}