package com.auth.jwt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for user profile response (sanitized, no password)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User profile information")
public class UserResponse {

    @Schema(description = "User's unique identifier", example = "1")
    private Long id;

    @Schema(description = "User's email address", example = "user@example.com")
    private String email;

    @Schema(description = "User's full name", example = "John Doe")
    private String fullName;

    @Schema(description = "User roles assigned to the account", example = "[ROLE_USER]")
    private Set<String> roles;

    @Schema(description = "Account creation timestamp", example = "2024-01-06T13:21:49")
    private LocalDateTime createdAt;

    @Schema(description = "Last successful login timestamp", example = "2024-01-08T11:20:30")
    private LocalDateTime lastLoginAt;
}
