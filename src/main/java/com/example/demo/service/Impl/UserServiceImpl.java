package com.example.demo.service.Impl;

import com.example.demo.Helper.UserHelper;
import com.example.demo.dtos.UserDto;
import com.example.demo.entities.Provider;
import com.example.demo.entities.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    // ================= CREATE USER =================
    @Override
    @Transactional
    public UserDto createUser(UserDto userDto) {

        if (userDto.getEmail() == null || userDto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = modelMapper.map(userDto, User.class);

        // Set provider
        user.setProvider(
                userDto.getProvider() != null ? userDto.getProvider() : Provider.LOCAL
        );

        // DO NOT encode password here - AuthService already handles encoding
        // This prevents double encoding when called from registerUser()
        // Password is already encoded in AuthServiceImpl.registerUser()

        // Save user
        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserDto.class);
    }

    // ================= GET USER BY EMAIL =================
    @Override
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User email not found"));
        return modelMapper.map(user, UserDto.class);
    }

    // ================= DELETE USER =================
    @Override
    @Transactional
    public void deleteUser(String userId) {
        UUID uID = UserHelper.parseUUID(userId);
        User user = userRepository.findById(uID)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    // ================= UPDATE USER BY ID =================
    @Override
    @Transactional
    public UserDto updateUser(UserDto userDto, String userId) {
        UUID uID = UserHelper.parseUUID(userId);

        User existingUser = userRepository.findById(uID)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with given Id"));

        // Update fields only if they are not null
        if (userDto.getName() != null) existingUser.setName(userDto.getName());
        if (userDto.getImage() != null) existingUser.setImage(userDto.getImage());
        if (userDto.getProvider() != null) existingUser.setProvider(userDto.getProvider());

        // Encode password if provided (for direct user updates)
        if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        existingUser.setEnable(userDto.isEnable());

        // updatedAt will be handled automatically by entity @PreUpdate

        User updatedUser = userRepository.save(existingUser);
        return modelMapper.map(updatedUser, UserDto.class);
    }

    // ================= UPDATE USER BY EMAIL (NEW METHOD) =================
    @Override
    @Transactional
    public UserDto updateUserByEmail(UserDto userDto, String email) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        System.out.println("=== UPDATE USER BY EMAIL ===");
        System.out.println("Received UserDto: " + userDto);
        System.out.println("Name: " + userDto.getName());
        System.out.println("Image: " + (userDto.getImage() != null ? userDto.getImage().substring(0, Math.min(50, userDto.getImage().length())) + "..." : "null"));
        System.out.println("Password: " + (userDto.getPassword() != null ? "***provided***" : "null"));

        // Update name if provided and not blank
        if (userDto.getName() != null && !userDto.getName().isBlank()) {
            System.out.println("Updating name to: " + userDto.getName());
            existingUser.setName(userDto.getName());
        }

        // CRITICAL FIX: Update image even if it's an empty string or base64 data
        // Check if image field is present in the request (not just null)
        if (userDto.getImage() != null) {
            System.out.println("Updating image (length: " + userDto.getImage().length() + ")");
            existingUser.setImage(userDto.getImage());
        }

        if (userDto.getProvider() != null) {
            existingUser.setProvider(userDto.getProvider());
        }

        // Encode password if provided (for password updates from profile page)
        if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
            System.out.println("Updating password");
            existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        // Note: Not updating 'enable' field here to prevent accidental account disabling
        // If you need to update enable status, use updateUser() with userId instead

        // updatedAt will be handled automatically by entity @PreUpdate

        User updatedUser = userRepository.save(existingUser);
        System.out.println("User updated successfully");
        System.out.println("Updated image: " + (updatedUser.getImage() != null ? updatedUser.getImage().substring(0, Math.min(50, updatedUser.getImage().length())) + "..." : "null"));

        UserDto result = modelMapper.map(updatedUser, UserDto.class);

        // Don't return password
        result.setPassword(null);

        return result;
    }

    // ================= GET USER BY ID =================
    @Override
    public UserDto getUserById(String userId) {
        User user = userRepository.findById(UserHelper.parseUUID(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return modelMapper.map(user, UserDto.class);
    }

    // ================= GET ALL USERS =================
    @Override
    public Iterable<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> modelMapper.map(user, UserDto.class))
                .collect(Collectors.toList());
    }
}