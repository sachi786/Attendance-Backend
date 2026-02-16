package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
   @Id
   @GeneratedValue(strategy = GenerationType.UUID)
   @Column(name = "role_id")
   private UUID id;  //  Changed from Long to UUID
   @Column(unique = true, nullable = false)
   private String name;
   @ManyToMany(mappedBy = "roles")
   @Builder.Default  //  Added to fix Lombok warning
   private Set<User> users = new HashSet<>();
   public String getName() {
      return name;
   }
}