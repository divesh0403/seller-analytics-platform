package com.divesh.mcp.request;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CommissionRequest {

    @NotNull(message = "Order value is required")
    @Positive(message = "Order value must be greater than zero")
    private Double orderValue;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Seller tier is required")
    private SellerTier sellerTier;

    public CommissionRequest() {
    }

    public Double getOrderValue() {
        return orderValue;
    }

    public void setOrderValue(Double orderValue) {
        this.orderValue = orderValue;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public SellerTier getSellerTier() {
        return sellerTier;
    }

    public void setSellerTier(SellerTier sellerTier) {
        this.sellerTier = sellerTier;
    }
}