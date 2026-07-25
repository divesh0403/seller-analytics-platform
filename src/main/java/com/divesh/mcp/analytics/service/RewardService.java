package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.entity.SellerReward;
import com.divesh.mcp.analytics.repository.SellerRewardRepository;
import com.divesh.mcp.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RewardService {

    private static final Logger log = LoggerFactory.getLogger(RewardService.class);

    private final SellerRewardRepository sellerRewardRepository;

    public RewardService(SellerRewardRepository sellerRewardRepository) {
        this.sellerRewardRepository = sellerRewardRepository;
    }

    public SellerReward getById(UUID id) {
        return sellerRewardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SellerReward", id));
    }

    public Page<SellerReward> findAll(Pageable pageable) {
        return sellerRewardRepository.findAll(pageable);
    }

    public Page<SellerReward> search(Specification<SellerReward> spec, Pageable pageable) {
        return sellerRewardRepository.findAll(spec, pageable);
    }

    public List<SellerReward> findBySeller(UUID sellerId) {
        return sellerRewardRepository.findBySellerId(sellerId);
    }

    public List<SellerReward> findByCampaign(String campaign) {
        return sellerRewardRepository.findByCampaign(campaign);
    }

    @Transactional
    public SellerReward save(SellerReward reward) {
        log.debug("Saving reward {}", reward.getId());
        return sellerRewardRepository.save(reward);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!sellerRewardRepository.existsById(id)) {
            throw new ResourceNotFoundException("SellerReward", id);
        }
        log.info("Deleting reward {}", id);
        sellerRewardRepository.deleteById(id);
    }
}
