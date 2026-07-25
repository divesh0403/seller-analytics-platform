package com.divesh.mcp.common.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomValidatorsTest {

    private final GstinValidator gstinValidator = new GstinValidator();
    private final PanValidator panValidator = new PanValidator();

    @Test
    void gstinAcceptsValidAndNull() {
        assertTrue(gstinValidator.isValid("27ABCDE1234Z1Z5", null));
        assertTrue(gstinValidator.isValid(null, null));
    }

    @Test
    void gstinRejectsInvalid() {
        assertFalse(gstinValidator.isValid("ABC", null));
        assertFalse(gstinValidator.isValid("27abcde1234z1z5", null));
    }

    @Test
    void panAcceptsValidAndNull() {
        assertTrue(panValidator.isValid("ABCDE1234Z", null));
        assertTrue(panValidator.isValid(null, null));
    }

    @Test
    void panRejectsInvalid() {
        assertFalse(panValidator.isValid("ABCDE1234", null));
        assertFalse(panValidator.isValid("12345ABCDZ", null));
    }
}
