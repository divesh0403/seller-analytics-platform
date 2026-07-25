package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.SellerReward;
import com.divesh.mcp.analytics.enums.RewardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface SellerRewardRepository extends JpaRepository<SellerReward, UUID>, JpaSpecificationExecutor<SellerReward> {

    List<SellerReward> findBySellerId(UUID sellerId);

    List<SellerReward> findByType(RewardType type);

    List<SellerReward> findByCampaign(String campaign);
}
