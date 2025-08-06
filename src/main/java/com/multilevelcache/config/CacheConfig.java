package com.multilevelcache.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 多級緩存配置類
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Caffeine本地緩存管理器
     * 第一級緩存：本地內存緩存，響應時間最快
     */
    @Bean
    @Primary
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        
        // 配置Caffeine緩存
        cacheManager.setCaffeine(Caffeine.newBuilder()
                // 最大容量
                .maximumSize(10_000)
                // 寫入後過期時間
                .expireAfterWrite(5, TimeUnit.MINUTES)
                // 訪問後過期時間
                .expireAfterAccess(10, TimeUnit.MINUTES)
                // 統計信息
                .recordStats());
        
        // 設置緩存名稱
        cacheManager.setCacheNames(java.util.Arrays.asList(
                "transaction_records",
                "blacklist_records",
                "user_transactions",
                "user_blacklist"
        ));
        
        return cacheManager;
    }

    /**
     * Redis緩存管理器
     * 第二級緩存：分布式緩存，支持集群
     */
    @Bean("redisCacheManager")
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        // 配置Redis序列化
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30)) // 過期時間30分鐘
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues(); // 不緩存null值

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .withCacheConfiguration("transaction_records", 
                        config.entryTtl(Duration.ofMinutes(15)))
                .withCacheConfiguration("blacklist_records", 
                        config.entryTtl(Duration.ofHours(1)))
                .withCacheConfiguration("user_transactions", 
                        config.entryTtl(Duration.ofMinutes(10)))
                .withCacheConfiguration("user_blacklist", 
                        config.entryTtl(Duration.ofMinutes(30)))
                .build();
    }

    /**
     * Redis模板配置
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // 設置key序列化器
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // 設置value序列化器
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }
} 