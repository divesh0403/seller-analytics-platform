package com.divesh.mcp.analytics.repository.projection;

import java.math.BigDecimal;

/** Generic (label, amount, count) native-query projection. */
public interface LabelValueView {
    String getLabel();
    BigDecimal getAmount();
    Long getMetricCount();
}
