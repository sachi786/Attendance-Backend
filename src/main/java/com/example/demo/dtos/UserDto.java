package com.example.demo.dtos;

import com.example.demo.entities.Provider;
import lombok.*; // Required for @Data

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static java.time.Instant.now;

@Data                // Generates Getters, Setters, toString, equals, and hashCode
@NoArgsConstructor   // Generates the default constructor
@AllArgsConstructor  // Generates the constructor with all fields
public class UserDto {

    private UUID id;
    private String name;
    private String email;
    private String password;
    private String image;
    private boolean enable = true;
    private Instant createdAt = now();
    private Instant updatedAt = now();
    private Provider provider = Provider.LOCAL;
    private Set<RoleDto> roles = new HashSet<>();
}
