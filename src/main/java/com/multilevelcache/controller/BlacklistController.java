package com.multilevelcache.controller;

import com.multilevelcache.entity.BlacklistRecord;
import com.multilevelcache.service.BlacklistService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 黑名單控制器
 * 提供黑名單相關的REST API接口
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/blacklist")
@Slf4j
public class BlacklistController {

    @Autowired
    private BlacklistService blacklistService;

    /**
     * 檢查用戶是否在黑名單中
     * 
     * @param userId 用戶ID
     * @return 是否在黑名單中
     */
    @GetMapping("/user/{userId}/check")
    public ResponseEntity<Boolean> checkUserBlacklist(@PathVariable Long userId) {
        log.info("Checking blacklist for user: {}", userId);
        long startTime = System.currentTimeMillis();
        
        boolean isBlacklisted = blacklistService.isUserBlacklisted(userId);
        
        long endTime = System.currentTimeMillis();
        log.info("Blacklist check completed for user: {}, result: {}, time: {}ms", 
                userId, isBlacklisted, endTime - startTime);
        
        return ResponseEntity.ok(isBlacklisted);
    }

    /**
     * 檢查IP地址是否在黑名單中
     * 
     * @param ipAddress IP地址
     * @return 是否在黑名單中
     */
    @GetMapping("/ip/{ipAddress}/check")
    public ResponseEntity<Boolean> checkIpBlacklist(@PathVariable String ipAddress) {
        log.info("Checking blacklist for IP: {}", ipAddress);
        long startTime = System.currentTimeMillis();
        
        boolean isBlacklisted = blacklistService.isIpBlacklisted(ipAddress);
        
        long endTime = System.currentTimeMillis();
        log.info("Blacklist check completed for IP: {}, result: {}, time: {}ms", 
                ipAddress, isBlacklisted, endTime - startTime);
        
        return ResponseEntity.ok(isBlacklisted);
    }

    /**
     * 檢查設備ID是否在黑名單中
     * 
     * @param deviceId 設備ID
     * @return 是否在黑名單中
     */
    @GetMapping("/device/{deviceId}/check")
    public ResponseEntity<Boolean> checkDeviceBlacklist(@PathVariable String deviceId) {
        log.info("Checking blacklist for device: {}", deviceId);
        long startTime = System.currentTimeMillis();
        
        boolean isBlacklisted = blacklistService.isDeviceBlacklisted(deviceId);
        
        long endTime = System.currentTimeMillis();
        log.info("Blacklist check completed for device: {}, result: {}, time: {}ms", 
                deviceId, isBlacklisted, endTime - startTime);
        
        return ResponseEntity.ok(isBlacklisted);
    }

    /**
     * 檢查手機號是否在黑名單中
     * 
     * @param phone 手機號
     * @return 是否在黑名單中
     */
    @GetMapping("/phone/{phone}/check")
    public ResponseEntity<Boolean> checkPhoneBlacklist(@PathVariable String phone) {
        log.info("Checking blacklist for phone: {}", phone);
        long startTime = System.currentTimeMillis();
        
        boolean isBlacklisted = blacklistService.isPhoneBlacklisted(phone);
        
        long endTime = System.currentTimeMillis();
        log.info("Blacklist check completed for phone: {}, result: {}, time: {}ms", 
                phone, isBlacklisted, endTime - startTime);
        
        return ResponseEntity.ok(isBlacklisted);
    }

    /**
     * 根據黑名單類型和值檢查是否在黑名單中
     * 
     * @param blacklistType 黑名單類型
     * @param blacklistValue 黑名單值
     * @return 是否在黑名單中
     */
    @GetMapping("/check")
    public ResponseEntity<Boolean> checkBlacklist(
            @RequestParam String blacklistType,
            @RequestParam String blacklistValue) {
        
        log.info("Checking blacklist for type: {} value: {}", blacklistType, blacklistValue);
        long startTime = System.currentTimeMillis();
        
        boolean isBlacklisted = blacklistService.isBlacklisted(blacklistType, blacklistValue);
        
        long endTime = System.currentTimeMillis();
        log.info("Blacklist check completed for type: {} value: {}, result: {}, time: {}ms", 
                blacklistType, blacklistValue, isBlacklisted, endTime - startTime);
        
        return ResponseEntity.ok(isBlacklisted);
    }

    /**
     * 獲取用戶的黑名單記錄
     * 
     * @param userId 用戶ID
     * @return 黑名單記錄列表
     */
    @GetMapping("/user/{userId}/records")
    public ResponseEntity<List<BlacklistRecord>> getUserBlacklistRecords(@PathVariable Long userId) {
        log.info("Getting blacklist records for user: {}", userId);
        long startTime = System.currentTimeMillis();
        
        List<BlacklistRecord> records = blacklistService.getUserBlacklistRecords(userId);
        
        long endTime = System.currentTimeMillis();
        log.info("Get blacklist records completed for user: {}, found {} records, time: {}ms", 
                userId, records.size(), endTime - startTime);
        
        return ResponseEntity.ok(records);
    }

    /**
     * 根據風險等級獲取黑名單記錄
     * 
     * @param riskLevel 風險等級
     * @return 黑名單記錄列表
     */
    @GetMapping("/risk-level/{riskLevel}")
    public ResponseEntity<List<BlacklistRecord>> getBlacklistRecordsByRiskLevel(@PathVariable String riskLevel) {
        log.info("Getting blacklist records for risk level: {}", riskLevel);
        long startTime = System.currentTimeMillis();
        
        List<BlacklistRecord> records = blacklistService.getBlacklistRecordsByRiskLevel(riskLevel);
        
        long endTime = System.currentTimeMillis();
        log.info("Get blacklist records completed for risk level: {}, found {} records, time: {}ms", 
                riskLevel, records.size(), endTime - startTime);
        
        return ResponseEntity.ok(records);
    }

    /**
     * 統計生效的黑名單記錄數量
     * 
     * @return 黑名單記錄數量
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countActiveBlacklistRecords() {
        log.info("Counting active blacklist records");
        long startTime = System.currentTimeMillis();
        
        long count = blacklistService.countActiveBlacklistRecords();
        
        long endTime = System.currentTimeMillis();
        log.info("Count completed, total: {}, time: {}ms", count, endTime - startTime);
        
        return ResponseEntity.ok(count);
    }

    /**
     * 添加黑名單記錄
     * 
     * @param blacklistRecord 黑名單記錄
     * @return 保存後的黑名單記錄
     */
    @PostMapping
    public ResponseEntity<BlacklistRecord> addBlacklistRecord(@RequestBody BlacklistRecord blacklistRecord) {
        log.info("Adding blacklist record for type: {} value: {}", 
                blacklistRecord.getBlacklistType(), blacklistRecord.getBlacklistValue());
        long startTime = System.currentTimeMillis();
        
        BlacklistRecord savedRecord = blacklistService.addBlacklistRecord(blacklistRecord);
        
        long endTime = System.currentTimeMillis();
        log.info("Add blacklist record completed, id: {}, time: {}ms", 
                savedRecord.getId(), endTime - startTime);
        
        return ResponseEntity.ok(savedRecord);
    }

    /**
     * 移除黑名單記錄
     * 
     * @param blacklistId 黑名單記錄ID
     * @return 移除結果
     */
    @DeleteMapping("/{blacklistId}")
    public ResponseEntity<Void> removeBlacklistRecord(@PathVariable Long blacklistId) {
        log.info("Removing blacklist record: {}", blacklistId);
        long startTime = System.currentTimeMillis();
        
        blacklistService.removeBlacklistRecord(blacklistId);
        
        long endTime = System.currentTimeMillis();
        log.info("Remove blacklist record completed for id: {}, time: {}ms", blacklistId, endTime - startTime);
        
        return ResponseEntity.ok().build();
    }

    /**
     * 批量檢查多個用戶是否在黑名單中
     * 
     * @param userIds 用戶ID列表
     * @return 黑名單檢查結果
     */
    @PostMapping("/batch-check/users")
    public ResponseEntity<Map<Long, Boolean>> batchCheckUserBlacklist(@RequestBody List<Long> userIds) {
        log.info("Batch checking blacklist for {} users", userIds.size());
        long startTime = System.currentTimeMillis();
        
        Map<Long, Boolean> results = blacklistService.batchCheckUserBlacklist(userIds);
        
        long endTime = System.currentTimeMillis();
        log.info("Batch check completed for {} users, time: {}ms", userIds.size(), endTime - startTime);
        
        return ResponseEntity.ok(results);
    }

    /**
     * 批量檢查多個IP地址是否在黑名單中
     * 
     * @param ipAddresses IP地址列表
     * @return 黑名單檢查結果
     */
    @PostMapping("/batch-check/ips")
    public ResponseEntity<Map<String, Boolean>> batchCheckIpBlacklist(@RequestBody List<String> ipAddresses) {
        log.info("Batch checking blacklist for {} IPs", ipAddresses.size());
        long startTime = System.currentTimeMillis();
        
        Map<String, Boolean> results = blacklistService.batchCheckIpBlacklist(ipAddresses);
        
        long endTime = System.currentTimeMillis();
        log.info("Batch check completed for {} IPs, time: {}ms", ipAddresses.size(), endTime - startTime);
        
        return ResponseEntity.ok(results);
    }
} 