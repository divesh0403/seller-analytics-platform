package com.divesh.mcp.analytics.repository.projection;

public interface LowInventoryView {
    String getSku();
    String getProductName();
    String getWarehouseCode();
    Integer getAvailableStock();
}
