package com.multilevelcache.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 多級緩存服務類
 * 實現Caffeine + Redis的兩級緩存策略
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Service
@Slf4j
public class MultiLevelCacheService {

    @Autowired
    private CacheManager caffeineCacheManager;

    @Autowired
    private CacheManager redisCacheManager;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 從多級緩存中獲取數據
     * 策略：L1(Caffeine) -> L2(Redis) -> DB
     * 
     * @param cacheName 緩存名稱
     * @param key 緩存鍵
     * @param dataLoader 數據加載器（當緩存未命中時調用）
     * @param <T> 數據類型
     * @return 緩存數據
     */
    public <T> T get(String cacheName, String key, DataLoader<T> dataLoader) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 第一級緩存：Caffeine本地緩存
            Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
            if (caffeineCache != null) {
                Cache.ValueWrapper caffeineValue = caffeineCache.get(key);
                if (caffeineValue != null) {
                    log.debug("L1 Cache Hit - Cache: {}, Key: {}, Time: {}ms", 
                            cacheName, key, System.currentTimeMillis() - startTime);
                    return (T) caffeineValue.get();
                }
            }

            // 第二級緩存：Redis分布式緩存
            Cache redisCache = redisCacheManager.getCache(cacheName);
            if (redisCache != null) {
                Cache.ValueWrapper redisValue = redisCache.get(key);
                if (redisValue != null) {
                    // 回填到L1緩存
                    if (caffeineCache != null) {
                        caffeineCache.put(key, redisValue.get());
                    }
                    log.debug("L2 Cache Hit - Cache: {}, Key: {}, Time: {}ms", 
                            cacheName, key, System.currentTimeMillis() - startTime);
                    return (T) redisValue.get();
                }
            }

            // 緩存未命中，從數據源加載
            T data = dataLoader.load();
            if (data != null) {
                // 同時寫入L1和L2緩存
                if (caffeineCache != null) {
                    caffeineCache.put(key, data);
                }
                if (redisCache != null) {
                    redisCache.put(key, data);
                }
                log.debug("Cache Miss - Cache: {}, Key: {}, Time: {}ms", 
                        cacheName, key, System.currentTimeMillis() - startTime);
            }
            
            return data;
            
        } catch (Exception e) {
            log.error("Cache operation failed - Cache: {}, Key: {}", cacheName, key, e);
            // 緩存異常時，直接從數據源加載
            return dataLoader.load();
        }
    }

    /**
     * 將數據寫入多級緩存
     * 
     * @param cacheName 緩存名稱
     * @param key 緩存鍵
     * @param value 緩存值
     */
    public void put(String cacheName, String key, Object value) {
        try {
            // 寫入L1緩存
            Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
            if (caffeineCache != null) {
                caffeineCache.put(key, value);
            }

            // 寫入L2緩存
            Cache redisCache = redisCacheManager.getCache(cacheName);
            if (redisCache != null) {
                redisCache.put(key, value);
            }
            
            log.debug("Cache Put - Cache: {}, Key: {}", cacheName, key);
            
        } catch (Exception e) {
            log.error("Cache put operation failed - Cache: {}, Key: {}", cacheName, key, e);
        }
    }

    /**
     * 從多級緩存中刪除數據
     * 
     * @param cacheName 緩存名稱
     * @param key 緩存鍵
     */
    public void evict(String cacheName, String key) {
        try {
            // 刪除L1緩存
            Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
            if (caffeineCache != null) {
                caffeineCache.evict(key);
            }

            // 刪除L2緩存
            Cache redisCache = redisCacheManager.getCache(cacheName);
            if (redisCache != null) {
                redisCache.evict(key);
            }
            
            log.debug("Cache Evict - Cache: {}, Key: {}", cacheName, key);
            
        } catch (Exception e) {
            log.error("Cache evict operation failed - Cache: {}, Key: {}", cacheName, key, e);
        }
    }

    /**
     * 清空指定緩存
     * 
     * @param cacheName 緩存名稱
     */
    public void clear(String cacheName) {
        try {
            // 清空L1緩存
            Cache caffeineCache = caffeineCacheManager.getCache(cacheName);
            if (caffeineCache != null) {
                caffeineCache.clear();
            }

            // 清空L2緩存
            Cache redisCache = redisCacheManager.getCache(cacheName);
            if (redisCache != null) {
                redisCache.clear();
            }
            
            log.debug("Cache Clear - Cache: {}", cacheName);
            
        } catch (Exception e) {
            log.error("Cache clear operation failed - Cache: {}", cacheName, e);
        }
    }

    /**
     * 設置Redis緩存過期時間
     * 
     * @param key 緩存鍵
     * @param timeout 過期時間
     * @param unit 時間單位
     */
    public void expire(String key, long timeout, TimeUnit unit) {
        try {
            redisTemplate.expire(key, timeout, unit);
            log.debug("Set Redis expire - Key: {}, Timeout: {} {}", key, timeout, unit);
        } catch (Exception e) {
            log.error("Set Redis expire failed - Key: {}", key, e);
        }
    }

    /**
     * 數據加載器接口
     * 
     * @param <T> 數據類型
     */
    @FunctionalInterface
    public interface DataLoader<T> {
        T load();
    }
} 