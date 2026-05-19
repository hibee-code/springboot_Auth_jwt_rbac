package com.auth.jwt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration request
 * Supports both USER and ADMIN registration via single endpoint.
 * If adminCode is provided and valid, user is registered as ADMIN; otherwise USER.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User registration request payload. Provide adminCode to register as ADMIN.")
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "User's email address", example = "user@example.com", required = true)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Schema(description = "User's password (minimum 8 characters)", example = "password123", required = true)
    private String password;

    @NotBlank(message = "Full name is required")
    @Schema(description = "User's full name", example = "John Doe", required = true)
    private String fullName;

    @Schema(description = "Admin registration code (optional). Leave empty to register as USER.", example = "admin-secret-code")
    private String adminCode;
}
