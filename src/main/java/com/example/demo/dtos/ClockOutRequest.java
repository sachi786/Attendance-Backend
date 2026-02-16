package com.example.demo.dtos;

import lombok.*;

// ============= CLOCK OUT REQUEST =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClockOutRequest {
    private String notes;
}
