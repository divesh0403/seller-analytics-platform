package com.divesh.mcp.exception;

/**
 * Base type for all domain/business errors. Framework-agnostic on purpose: it
 * carries a stable, machine-readable {@code code} that API clients can branch
 * on, while the HTTP status is decided once, centrally, in
 * {@link GlobalExceptionHandler}.
 *
 * <p>Abstract by design — never thrown directly; callers throw a specific
 * subtype such as {@link CommissionRuleNotFoundException} or
 * {@link InvalidCommissionInputException}.
 */
public abstract class BusinessException extends RuntimeException {

    private final String code;

    protected BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    protected BusinessException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
