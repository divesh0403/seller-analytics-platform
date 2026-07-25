package com.divesh.mcp.analytics.entity;

import com.divesh.mcp.analytics.enums.RewardType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "seller_rewards", indexes = {
        @Index(name = "ix_seller_rewards_seller", columnList = "seller_id"),
        @Index(name = "ix_seller_rewards_type", columnList = "type")
})
@Getter
@Setter
@NoArgsConstructor
public class SellerReward extends VersionedEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private RewardType type;

    @Column(name = "amount", precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "description", length = 300)
    private String description;

    @Column(name = "awarded_at")
    private Instant awardedAt;
}
