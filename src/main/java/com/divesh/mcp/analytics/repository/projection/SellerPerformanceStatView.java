package com.divesh.mcp.analytics.repository.projection;

import java.math.BigDecimal;

public interface SellerPerformanceStatView {
    String getSellerName();
    BigDecimal getTotalSales();
    Integer getTotalOrders();
    BigDecimal getAverageRating();
    BigDecimal getReturnRate();
}
