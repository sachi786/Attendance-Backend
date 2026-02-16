package com.example.demo.entities;

public enum AttendanceStatus {
    PRESENT,        // Clock in ho gaya, clock out pending
    COMPLETED,      // Clock in aur clock out done
    ABSENT,         // Absent marked
    HALF_DAY,       // Half day
    ON_LEAVE        // Leave pe hai
}