package com.divesh.mcp.config;

import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.model.CommissionRule;
import com.divesh.mcp.repository.CommissionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final CommissionRepository commissionRepository;

    public DatabaseSeeder(CommissionRepository commissionRepository) {
        this.commissionRepository = commissionRepository;
    }

    @Override
    public void run(String... args) {

        if (commissionRepository.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        List<CommissionRule> rules = List.of(

                new CommissionRule(Category.ELECTRONICS, SellerTier.BEGINNER, 8.0, today, null),
                new CommissionRule(Category.ELECTRONICS, SellerTier.PREMIUM, 6.0, today, null),
                new CommissionRule(Category.ELECTRONICS, SellerTier.ELITE, 5.0, today, null),

                new CommissionRule(Category.FASHION, SellerTier.BEGINNER, 12.0, today, null),
                new CommissionRule(Category.FASHION, SellerTier.PREMIUM, 10.0, today, null),
                new CommissionRule(Category.FASHION, SellerTier.ELITE, 8.0, today, null),

                new CommissionRule(Category.GROCERY, SellerTier.BEGINNER, 3.0, today, null),
                new CommissionRule(Category.GROCERY, SellerTier.PREMIUM, 2.0, today, null),
                new CommissionRule(Category.GROCERY, SellerTier.ELITE, 1.5, today, null)
        );

        commissionRepository.saveAll(rules);

        System.out.println("======================================");
        System.out.println("Commission rules seeded successfully.");
        System.out.println("Total Rules : " + commissionRepository.count());
        System.out.println("======================================");
    }
}