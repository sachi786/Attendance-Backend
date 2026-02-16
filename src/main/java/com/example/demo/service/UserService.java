package com.example.demo.service;

import com.example.demo.dtos.UserDto;

public interface UserService {

    UserDto createUser(UserDto userDto);

    UserDto updateUser(UserDto userDto, String userId);

    // NEW METHOD: Update user by email
    UserDto updateUserByEmail(UserDto userDto, String email);

    void deleteUser(String userId);

    Iterable<UserDto> getAllUsers();

    UserDto getUserById(String userId);

    UserDto getUserByEmail(String email);
}