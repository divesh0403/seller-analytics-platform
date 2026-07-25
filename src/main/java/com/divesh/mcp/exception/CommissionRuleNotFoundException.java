package com.divesh.mcp.exception;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;

/**
 * Raised when no commission rule is active for a given category/tier on the
 * requested date. Maps to HTTP 404 via {@link GlobalExceptionHandler}.
 */
public class CommissionRuleNotFoundException extends BusinessException {

    private static final String CODE = "COMMISSION_RULE_NOT_FOUND";

    public CommissionRuleNotFoundException(Category category, SellerTier sellerTier) {
        super(CODE, "No active commission rule for category=%s, sellerTier=%s"
                .formatted(category, sellerTier));
    }
}
