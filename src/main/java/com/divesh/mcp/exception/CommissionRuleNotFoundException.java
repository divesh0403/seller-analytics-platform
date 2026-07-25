package com.divesh.mcp.exception;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;

/**
 * Raised when no commission rule is active for a given category/tier on the
 * requested date. Maps to HTTP 404 via {@link GlobalExceptionHandler}.
 */
public class CommissionRuleNotFoundException extends RuntimeException {

    public CommissionRuleNotFoundException(Category category, SellerTier sellerTier) {
        super("No active commission rule for category=%s, sellerTier=%s"
                .formatted(category, sellerTier));
    }
}
