package com.divesh.mcp.exception;

/**
 * Raised when a well-formed request is rejected by a commission business rule
 * (e.g. a non-positive order value arriving via the MCP tool surface, which
 * bypasses Bean Validation). Maps to HTTP 422 via {@link GlobalExceptionHandler}.
 */
public class InvalidCommissionInputException extends BusinessException {

    private static final String CODE = "INVALID_COMMISSION_INPUT";

    public InvalidCommissionInputException(String message) {
        super(CODE, message);
    }
}
