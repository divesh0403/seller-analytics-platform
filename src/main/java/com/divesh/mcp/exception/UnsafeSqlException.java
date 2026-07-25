package com.divesh.mcp.exception;

/**
 * Raised when a dynamically supplied SQL string fails the read-only safety
 * checks. Maps to HTTP 400 via {@link GlobalExceptionHandler}.
 */
public class UnsafeSqlException extends BusinessException {

    private static final String CODE = "UNSAFE_SQL";

    public UnsafeSqlException(String message) {
        super(CODE, message);
    }
}
