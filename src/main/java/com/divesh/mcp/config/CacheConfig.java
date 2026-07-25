package com.divesh.mcp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.time.Duration;

/**
 * Enables caching and sets per-cache TTLs on the Boot-autoconfigured
 * {@code RedisCacheManager}. Values use the default JDK serializer, so cached
 * DTOs implement {@link java.io.Serializable}.
 *
 * <p>Implements {@link CachingConfigurer} to install a fail-open
 * {@link CacheErrorHandler}: if Redis is unavailable, cache errors are logged
 * and swallowed so reads fall through to the underlying method (the database)
 * instead of failing the request. A cache outage degrades performance, not
 * availability.
 */
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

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

    /**
     * Fail-open cache error handling. On a get error we swallow (so the cached
     * method executes against the source of truth); on put/evict/clear errors we
     * log and continue. Prevents a Redis outage from turning cached reads into
     * 500s.
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
                log.warn("Cache GET failed (cache={}, key={}); falling through to source: {}",
                        cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
                log.warn("Cache PUT failed (cache={}, key={}); continuing: {}",
                        cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
                log.warn("Cache EVICT failed (cache={}, key={}); continuing: {}",
                        cache.getName(), key, exception.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {
                log.warn("Cache CLEAR failed (cache={}); continuing: {}",
                        cache.getName(), exception.getMessage());
            }
        };
    }
}
