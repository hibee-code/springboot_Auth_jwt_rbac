package com.auth.jwt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload returned after successful token refresh.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Token refresh response payload")
public class TokenRefreshResponse {

    @Schema(description = "New access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "New refresh token", example = "d46d5f1c-...")
    private String refreshToken;

    @Schema(description = "Access token expiration time in milliseconds", example = "3600000")
    private Long expiresIn;

    @Schema(description = "Token type", example = "Bearer")
    private String tokenType;
}
