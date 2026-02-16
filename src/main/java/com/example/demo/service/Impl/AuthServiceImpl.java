package com.example.demo.service.Impl;

import com.example.demo.dtos.UserDto;
import com.example.demo.entities.Provider;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto registerUser(UserDto userDto) {

        validateRegistrationInput(userDto);

        // normalize email
        userDto.setEmail(userDto.getEmail().trim().toLowerCase());

        // encode password ONLY ONCE
        String encodedPassword = passwordEncoder.encode(userDto.getPassword());
        userDto.setPassword(encodedPassword);

        // defaults
        userDto.setEnable(true);
        userDto.setProvider(Provider.LOCAL);

        UserDto savedUser = userService.createUser(userDto);

        // never return password
        savedUser.setPassword(null);
        return savedUser;
    }


    public UserDto loginUser(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BadCredentialsException("Email and Password are required");
        }

        email = email.trim().toLowerCase();
        // Do NOT trim password - passwords can have leading/trailing spaces

        UserDto user = userService.getUserByEmail(email);

        if (!user.isEnable()) {
            throw new DisabledException("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        user.setPassword(null);
        return user;
    }

    private void validateRegistrationInput(UserDto userDto) {

        if (userDto == null) {
            throw new IllegalArgumentException("User data required");
        }

        if (userDto.getName() == null || userDto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name required");
        }

        if (userDto.getEmail() == null || userDto.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email required");
        }

        if (userDto.getPassword() == null || userDto.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password required");
        }

        if (userDto.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
    }
}