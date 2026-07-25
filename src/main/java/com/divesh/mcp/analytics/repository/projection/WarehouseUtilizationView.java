package com.divesh.mcp.analytics.repository.projection;

import java.math.BigDecimal;

public interface WarehouseUtilizationView {
    String getWarehouseCode();
    String getWarehouseName();
    Integer getCapacity();
    BigDecimal getUsedStock();
    BigDecimal getUtilizationPct();
}
