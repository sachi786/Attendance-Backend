package com.example.demo.dtos;

import lombok.*;

// ============= BREAK REQUEST =============
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BreakRequest {
    private String notes;
}
