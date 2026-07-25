package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.SellerReward;
import com.divesh.mcp.analytics.enums.RewardType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SellerRewardRepository extends JpaRepository<SellerReward, UUID> {

    List<SellerReward> findBySellerId(UUID sellerId);

    List<SellerReward> findByType(RewardType type);

    List<SellerReward> findByCampaign(String campaign);
}
