package com.auth.jwt.service;

import com.auth.jwt.dto.UserResponse;
import com.auth.jwt.entity.User;
import com.auth.jwt.exception.ResourceNotFoundException;
import com.auth.jwt.exception.UnauthorizedAccessException;
import com.auth.jwt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for user management operations
 * Handles user profile retrieval and admin operations
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get current authenticated user's profile
     * 
     * @return user response DTO
     */
    public UserResponse getCurrentUserProfile() {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return mapToUserResponse(user);
    }

    /**
     * Get all users (admin only)
     * 
     * @return list of user response DTOs
     */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID (admin only)
     * 
     * @param id user ID
     * @return user response DTO
     */
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return mapToUserResponse(user);
    }

    /**
     * Delete user by ID (admin only)
     * 
     * @param id user ID
     */
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Prevent deleting yourself
        String currentUserEmail = getCurrentUserEmail();
        if (user.getEmail().equals(currentUserEmail)) {
            throw new UnauthorizedAccessException("Cannot delete your own account");
        }

        userRepository.delete(user);
    }

    /**
     * Get current authenticated user's email
     */
    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    /**
     * Map User entity to UserResponse DTO
     */
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
