package com.divesh.mcp.dto;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Reproduces P0 bug #1: the CommissionResponse constructor accepts
 * {@code category} and {@code sellerTier} but never assigns them, so every
 * response silently loses those two fields.
 *
 * Uses reflection on the private fields so the test compiles against the
 * current (getter-less) class and fails at runtime, precisely demonstrating
 * the "silently dropped" behaviour.
 */
class CommissionResponseTest {

    @Test
    void constructorShouldRetainCategoryAndSellerTier() throws Exception {
        CommissionResponse response = new CommissionResponse(
                1000.0,
                Category.ELECTRONICS,
                SellerTier.PREMIUM,
                6.0,
                60.0,
                10.8,
                70.8
        );

        assertEquals(Category.ELECTRONICS, readField(response, "category"),
                "category must be retained by the constructor");
        assertEquals(SellerTier.PREMIUM, readField(response, "sellerTier"),
                "sellerTier must be retained by the constructor");
    }

    private static Object readField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
