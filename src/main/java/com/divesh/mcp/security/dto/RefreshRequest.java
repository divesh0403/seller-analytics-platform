package com.divesh.mcp.security.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Body of {@code POST /auth/refresh} — exchanges a refresh token for a new
 * access token.
 */
public record RefreshRequest(
        @NotBlank String refreshToken
) {
}
