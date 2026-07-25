package com.divesh.mcp.config;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.time.Duration;

/**
 * Enables caching and sets per-cache TTLs on the Boot-autoconfigured
 * {@code RedisCacheManager}. Values use the default JDK serializer, so cached
 * DTOs implement {@link java.io.Serializable}.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String TOP_SELLERS = "topSellers";
    public static final String ANALYTICS_RESULTS = "analyticsResults";
    public static final String COMMISSION_RULES = "commissionRules";
    public static final String SELLER_PROFILE = "sellerProfile";
    public static final String PRODUCT_DETAILS = "productDetails";

    @Bean
    public RedisCacheManagerBuilderCustomizer cacheTtlCustomizer() {
        return builder -> builder
                .withCacheConfiguration(TOP_SELLERS, cacheConfig(Duration.ofMinutes(5)))
                .withCacheConfiguration(ANALYTICS_RESULTS, cacheConfig(Duration.ofMinutes(2)))
                .withCacheConfiguration(COMMISSION_RULES, cacheConfig(Duration.ofHours(1)))
                .withCacheConfiguration(SELLER_PROFILE, cacheConfig(Duration.ofMinutes(10)))
                .withCacheConfiguration(PRODUCT_DETAILS, cacheConfig(Duration.ofMinutes(10)));
    }

    private RedisCacheConfiguration cacheConfig(Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .disableCachingNullValues();
    }
}
