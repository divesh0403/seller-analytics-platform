package com.divesh.mcp.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class GstinValidator implements ConstraintValidator<Gstin, String> {

    private static final Pattern GSTIN =
            Pattern.compile("[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || GSTIN.matcher(value).matches();
    }
}
