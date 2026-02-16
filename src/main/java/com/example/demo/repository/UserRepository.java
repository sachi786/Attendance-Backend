package com.example.demo.repository;

import com.example.demo.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);//get data
    boolean existsByEmail(String email);// check email

    Optional<Object> findByEmailIgnoreCase(String lowerCase);
}
