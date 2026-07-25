package com.divesh.mcp.security.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Credentials submitted to {@code POST /auth/login}.
 */
public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
