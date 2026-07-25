package com.divesh.mcp.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Physical product dimensions in centimetres, embedded into {@code products}.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Dimensions {

    @Column(name = "length_cm", precision = 8, scale = 2)
    private BigDecimal length;

    @Column(name = "width_cm", precision = 8, scale = 2)
    private BigDecimal width;

    @Column(name = "height_cm", precision = 8, scale = 2)
    private BigDecimal height;
}
