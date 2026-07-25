package com.divesh.mcp.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central exception handling for the REST API. Produces RFC 7807
 * {@link ProblemDetail} responses so every error shares a consistent contract
 * instead of leaking framework defaults or stack traces.
 *
 * <p>Extends {@link ResponseEntityExceptionHandler} so the ~15 standard Spring
 * MVC exceptions (malformed body, unsupported method, unmatched route, ...) are
 * already rendered as {@code ProblemDetail}; the methods below add the
 * project's domain mappings and enrich validation failures.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CommissionRuleNotFoundException.class)
    public ProblemDetail handleCommissionRuleNotFound(CommissionRuleNotFoundException ex) {
        log.warn("Commission rule not found [{}]: {}", ex.getCode(), ex.getMessage());
        return problemFor(HttpStatus.NOT_FOUND, "Commission rule not found", ex);
    }

    @ExceptionHandler(InvalidCommissionInputException.class)
    public ProblemDetail handleInvalidCommissionInput(InvalidCommissionInputException ex) {
        log.warn("Invalid commission input [{}]: {}", ex.getCode(), ex.getMessage());
        return problemFor(HttpStatus.UNPROCESSABLE_ENTITY, "Invalid commission input", ex);
    }

    /**
     * Safety net for any future {@link BusinessException} subtype that lacks a
     * dedicated handler: it still gets a coded 422 rather than a bare 500.
     */
    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        log.warn("Business rule violation [{}]: {}", ex.getCode(), ex.getMessage());
        return problemFor(HttpStatus.UNPROCESSABLE_ENTITY, "Business rule violation", ex);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "One or more fields are invalid");
        problem.setTitle("Validation failed");
        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        problem.setProperty("errors", fieldErrors);

        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setTitle("Internal server error");
        problem.setProperty("code", "INTERNAL_ERROR");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private ProblemDetail problemFor(HttpStatus status, String title, BusinessException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setTitle(title);
        problem.setProperty("code", ex.getCode());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
