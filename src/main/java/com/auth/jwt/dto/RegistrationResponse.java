package com.auth.jwt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO returned after successful user registration.
 * Registration does not issue tokens; only login returns access and refresh tokens.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Registration response containing created user details")
public class RegistrationResponse {

    @Schema(description = "User's email address", example = "user@example.com")
    private String email;

    @Schema(description = "User's full name", example = "John Doe")
    private String fullName;

    @Schema(description = "Roles assigned to the new user", example = "[ROLE_USER]")
    private Set<String> roles;

    @Schema(description = "Confirmation message for registration", example = "Registration successful")
    private String message;
}
