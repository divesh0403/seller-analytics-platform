package com.divesh.mcp.exception;

/**
 * Raised by services when an entity cannot be found by its identifier.
 * Maps to HTTP 404 via {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends BusinessException {

    private static final String CODE = "RESOURCE_NOT_FOUND";

    public ResourceNotFoundException(String resource, Object id) {
        super(CODE, "%s not found: %s".formatted(resource, id));
    }
}
