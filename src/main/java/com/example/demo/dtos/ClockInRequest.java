package com.example.demo.dtos;

import lombok.*;

// ============= CLOCK IN REQUEST =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClockInRequest {
    private String notes;
}
