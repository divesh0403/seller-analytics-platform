package com.divesh.mcp.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates a 15-character Indian GSTIN. Null is considered valid so it can be
 * combined with {@code @NotBlank} for presence checks.
 */
@Documented
@Constraint(validatedBy = GstinValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD,
        ElementType.RECORD_COMPONENT, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Gstin {
    String message() default "must be a valid 15-character GSTIN";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
