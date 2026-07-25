package com.divesh.mcp.tools;

import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.model.Seller;
import com.divesh.mcp.service.CommissionService;
import com.divesh.mcp.service.SellerService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class SellerTools {

    private final SellerService sellerService;
    private final CommissionService commissionService;

    public SellerTools(SellerService sellerService,
                       CommissionService commissionService) {
        this.sellerService = sellerService;
        this.commissionService = commissionService;
    }

    @McpTool(
            name = "calculateCommission",
            description = "Calculates seller commission based on order value, category and seller tier"
    )
    public CommissionResponse calculateCommission(

            @McpToolParam(description = "Order Value")
            double orderValue,

            @McpToolParam(description = "Product Category")
            Category category,

            @McpToolParam(description = "Seller Tier")
            SellerTier sellerTier) {

        return commissionService.calculateCommission(
                orderValue,
                category,
                sellerTier
        );
    }
    @McpTool(
            name = "getSellerDetails",
            description = "Returns seller information for the given seller ID"
    )
    public Seller getSellerDetails(
            @McpToolParam(description = "Seller ID")
            String sellerId) {

        return sellerService.getSellerDetails(sellerId);
    }
}