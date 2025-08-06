package com.multilevelcache.repository;

import com.multilevelcache.entity.BlacklistRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 黑名單記錄Repository接口
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Repository
public interface BlacklistRecordRepository extends JpaRepository<BlacklistRecord, Long> {
    
    /**
     * 根據黑名單類型和值查詢生效的黑名單記錄
     * 
     * @param blacklistType 黑名單類型
     * @param blacklistValue 黑名單值
     * @return 黑名單記錄
     */
    @Query("SELECT b FROM BlacklistRecord b WHERE b.blacklistType = :blacklistType " +
           "AND b.blacklistValue = :blacklistValue AND b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    Optional<BlacklistRecord> findActiveByTypeAndValue(
            @Param("blacklistType") String blacklistType,
            @Param("blacklistValue") String blacklistValue,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根據用戶ID查詢生效的黑名單記錄
     * 
     * @param userId 用戶ID
     * @return 黑名單記錄列表
     */
    @Query("SELECT b FROM BlacklistRecord b WHERE b.userId = :userId " +
           "AND b.status = 'ACTIVE' AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    List<BlacklistRecord> findActiveByUserId(
            @Param("userId") Long userId,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根據IP地址查詢生效的黑名單記錄
     * 
     * @param ipAddress IP地址
     * @return 黑名單記錄列表
     */
    @Query("SELECT b FROM BlacklistRecord b WHERE b.blacklistType = 'IP_ADDRESS' " +
           "AND b.blacklistValue = :ipAddress AND b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    List<BlacklistRecord> findActiveByIpAddress(
            @Param("ipAddress") String ipAddress,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根據設備ID查詢生效的黑名單記錄
     * 
     * @param deviceId 設備ID
     * @return 黑名單記錄列表
     */
    @Query("SELECT b FROM BlacklistRecord b WHERE b.blacklistType = 'DEVICE_ID' " +
           "AND b.blacklistValue = :deviceId AND b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    List<BlacklistRecord> findActiveByDeviceId(
            @Param("deviceId") String deviceId,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根據手機號查詢生效的黑名單記錄
     * 
     * @param phone 手機號
     * @return 黑名單記錄列表
     */
    @Query("SELECT b FROM BlacklistRecord b WHERE b.blacklistType = 'PHONE' " +
           "AND b.blacklistValue = :phone AND b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    List<BlacklistRecord> findActiveByPhone(
            @Param("phone") String phone,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 檢查是否存在生效的黑名單記錄
     * 
     * @param blacklistType 黑名單類型
     * @param blacklistValue 黑名單值
     * @return 是否存在
     */
    @Query("SELECT COUNT(b) > 0 FROM BlacklistRecord b WHERE b.blacklistType = :blacklistType " +
           "AND b.blacklistValue = :blacklistValue AND b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    boolean existsActiveByTypeAndValue(
            @Param("blacklistType") String blacklistType,
            @Param("blacklistValue") String blacklistValue,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根據風險等級查詢黑名單記錄
     * 
     * @param riskLevel 風險等級
     * @return 黑名單記錄列表
     */
    List<BlacklistRecord> findByRiskLevelAndStatusOrderByCreatedTimeDesc(
            String riskLevel, String status);
    
    /**
     * 統計生效的黑名單記錄數量
     * 
     * @return 黑名單記錄數量
     */
    @Query("SELECT COUNT(b) FROM BlacklistRecord b WHERE b.status = 'ACTIVE' " +
           "AND (b.expireTime IS NULL OR b.expireTime > :currentTime)")
    long countActiveRecords(@Param("currentTime") LocalDateTime currentTime);
} 