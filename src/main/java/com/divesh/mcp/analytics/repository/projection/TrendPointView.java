package com.divesh.mcp.analytics.repository.projection;

import java.math.BigDecimal;

/** Generic time-series (period, amount, count) native-query projection. */
public interface TrendPointView {
    String getPeriod();
    BigDecimal getAmount();
    Long getMetricCount();
}
