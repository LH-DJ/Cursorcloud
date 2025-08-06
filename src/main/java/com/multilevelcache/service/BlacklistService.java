package com.multilevelcache.service;

import com.multilevelcache.cache.MultiLevelCacheService;
import com.multilevelcache.entity.BlacklistRecord;
import com.multilevelcache.repository.BlacklistRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 黑名單服務類
 * 使用多級緩存優化查詢性能
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Service
@Slf4j
public class BlacklistService {

    @Autowired
    private BlacklistRecordRepository blacklistRepository;

    @Autowired
    private MultiLevelCacheService cacheService;

    /**
     * 檢查用戶是否在黑名單中
     * 
     * @param userId 用戶ID
     * @return 是否在黑名單中
     */
    public boolean isUserBlacklisted(Long userId) {
        String cacheKey = "user_blacklist:" + userId;
        
        return cacheService.get("user_blacklist", cacheKey, () -> {
            log.info("Checking blacklist from database for user: {}", userId);
            List<BlacklistRecord> blacklistRecords = blacklistRepository.findActiveByUserId(userId, LocalDateTime.now());
            return !blacklistRecords.isEmpty();
        });
    }

    /**
     * 檢查IP地址是否在黑名單中
     * 
     * @param ipAddress IP地址
     * @return 是否在黑名單中
     */
    public boolean isIpBlacklisted(String ipAddress) {
        String cacheKey = "ip_blacklist:" + ipAddress;
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Checking blacklist from database for IP: {}", ipAddress);
            List<BlacklistRecord> blacklistRecords = blacklistRepository.findActiveByIpAddress(ipAddress, LocalDateTime.now());
            return !blacklistRecords.isEmpty();
        });
    }

    /**
     * 檢查設備ID是否在黑名單中
     * 
     * @param deviceId 設備ID
     * @return 是否在黑名單中
     */
    public boolean isDeviceBlacklisted(String deviceId) {
        String cacheKey = "device_blacklist:" + deviceId;
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Checking blacklist from database for device: {}", deviceId);
            List<BlacklistRecord> blacklistRecords = blacklistRepository.findActiveByDeviceId(deviceId, LocalDateTime.now());
            return !blacklistRecords.isEmpty();
        });
    }

    /**
     * 檢查手機號是否在黑名單中
     * 
     * @param phone 手機號
     * @return 是否在黑名單中
     */
    public boolean isPhoneBlacklisted(String phone) {
        String cacheKey = "phone_blacklist:" + phone;
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Checking blacklist from database for phone: {}", phone);
            List<BlacklistRecord> blacklistRecords = blacklistRepository.findActiveByPhone(phone, LocalDateTime.now());
            return !blacklistRecords.isEmpty();
        });
    }

    /**
     * 根據黑名單類型和值檢查是否在黑名單中
     * 
     * @param blacklistType 黑名單類型
     * @param blacklistValue 黑名單值
     * @return 是否在黑名單中
     */
    public boolean isBlacklisted(String blacklistType, String blacklistValue) {
        String cacheKey = String.format("blacklist_check:%s:%s", blacklistType, blacklistValue);
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Checking blacklist from database for type: {} value: {}", blacklistType, blacklistValue);
            return blacklistRepository.existsActiveByTypeAndValue(blacklistType, blacklistValue, LocalDateTime.now());
        });
    }

    /**
     * 獲取用戶的黑名單記錄
     * 
     * @param userId 用戶ID
     * @return 黑名單記錄列表
     */
    public List<BlacklistRecord> getUserBlacklistRecords(Long userId) {
        String cacheKey = "user_blacklist_records:" + userId;
        
        return cacheService.get("user_blacklist", cacheKey, () -> {
            log.info("Loading blacklist records from database for user: {}", userId);
            return blacklistRepository.findActiveByUserId(userId, LocalDateTime.now());
        });
    }

    /**
     * 根據風險等級獲取黑名單記錄
     * 
     * @param riskLevel 風險等級
     * @return 黑名單記錄列表
     */
    public List<BlacklistRecord> getBlacklistRecordsByRiskLevel(String riskLevel) {
        String cacheKey = "blacklist_risk_level:" + riskLevel;
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Loading blacklist records from database for risk level: {}", riskLevel);
            return blacklistRepository.findByRiskLevelAndStatusOrderByCreatedTimeDesc(riskLevel, "ACTIVE");
        });
    }

    /**
     * 統計生效的黑名單記錄數量
     * 
     * @return 黑名單記錄數量
     */
    public long countActiveBlacklistRecords() {
        String cacheKey = "blacklist_count";
        
        return cacheService.get("blacklist_records", cacheKey, () -> {
            log.info("Counting active blacklist records from database");
            return blacklistRepository.countActiveRecords(LocalDateTime.now());
        });
    }

    /**
     * 添加黑名單記錄
     * 
     * @param blacklistRecord 黑名單記錄
     * @return 保存後的黑名單記錄
     */
    @CacheEvict(value = {"blacklist_records", "user_blacklist"}, allEntries = true)
    public BlacklistRecord addBlacklistRecord(BlacklistRecord blacklistRecord) {
        log.info("Adding blacklist record for type: {} value: {}", 
                blacklistRecord.getBlacklistType(), blacklistRecord.getBlacklistValue());
        
        blacklistRecord.setCreatedTime(LocalDateTime.now());
        blacklistRecord.setUpdatedTime(LocalDateTime.now());
        
        BlacklistRecord savedRecord = blacklistRepository.save(blacklistRecord);
        
        // 手動更新相關緩存
        String cacheKey = String.format("blacklist_check:%s:%s", 
                blacklistRecord.getBlacklistType(), blacklistRecord.getBlacklistValue());
        cacheService.evict("blacklist_records", cacheKey);
        
        if ("USER_ID".equals(blacklistRecord.getBlacklistType())) {
            String userCacheKey = "user_blacklist:" + blacklistRecord.getUserId();
            cacheService.evict("user_blacklist", userCacheKey);
        }
        
        return savedRecord;
    }

    /**
     * 移除黑名單記錄
     * 
     * @param blacklistId 黑名單記錄ID
     */
    @CacheEvict(value = {"blacklist_records", "user_blacklist"}, allEntries = true)
    public void removeBlacklistRecord(Long blacklistId) {
        log.info("Removing blacklist record: {}", blacklistId);
        
        Optional<BlacklistRecord> record = blacklistRepository.findById(blacklistId);
        if (record.isPresent()) {
            BlacklistRecord blacklistRecord = record.get();
            blacklistRecord.setStatus("INACTIVE");
            blacklistRecord.setUpdatedTime(LocalDateTime.now());
            blacklistRepository.save(blacklistRecord);
            
            // 清空相關緩存
            cacheService.clear("blacklist_records");
            cacheService.clear("user_blacklist");
        }
    }

    /**
     * 批量檢查多個用戶是否在黑名單中
     * 
     * @param userIds 用戶ID列表
     * @return 黑名單檢查結果
     */
    public java.util.Map<Long, Boolean> batchCheckUserBlacklist(List<Long> userIds) {
        java.util.Map<Long, Boolean> results = new java.util.HashMap<>();
        
        for (Long userId : userIds) {
            results.put(userId, isUserBlacklisted(userId));
        }
        
        return results;
    }

    /**
     * 批量檢查多個IP地址是否在黑名單中
     * 
     * @param ipAddresses IP地址列表
     * @return 黑名單檢查結果
     */
    public java.util.Map<String, Boolean> batchCheckIpBlacklist(List<String> ipAddresses) {
        java.util.Map<String, Boolean> results = new java.util.HashMap<>();
        
        for (String ipAddress : ipAddresses) {
            results.put(ipAddress, isIpBlacklisted(ipAddress));
        }
        
        return results;
    }
} 