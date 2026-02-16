package com.example.demo.service;

import com.example.demo.dtos.UserDto;

public interface AuthService {
    // Register user
    UserDto registerUser(UserDto userDto);

    // Login user
    UserDto loginUser(String email, String password);
}