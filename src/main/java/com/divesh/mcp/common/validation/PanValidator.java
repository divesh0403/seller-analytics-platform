package com.divesh.mcp.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PanValidator implements ConstraintValidator<Pan, String> {

    private static final Pattern PAN = Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || PAN.matcher(value).matches();
    }
}
