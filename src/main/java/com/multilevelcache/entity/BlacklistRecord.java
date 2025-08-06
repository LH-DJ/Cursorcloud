package com.multilevelcache.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 黑名單記錄實體類
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Entity
@Table(name = "blacklist_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlacklistRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用戶ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 黑名單類型 (USER_ID: 用戶ID, IP_ADDRESS: IP地址, DEVICE_ID: 設備ID, PHONE: 手機號)
     */
    @Column(name = "blacklist_type", nullable = false, length = 20)
    private String blacklistType;
    
    /**
     * 黑名單值
     */
    @Column(name = "blacklist_value", nullable = false, length = 100)
    private String blacklistValue;
    
    /**
     * 黑名單原因
     */
    @Column(name = "reason", length = 500)
    private String reason;
    
    /**
     * 黑名單狀態 (ACTIVE: 生效, INACTIVE: 失效)
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;
    
    /**
     * 生效時間
     */
    @Column(name = "effective_time", nullable = false)
    private LocalDateTime effectiveTime;
    
    /**
     * 失效時間
     */
    @Column(name = "expire_time")
    private LocalDateTime expireTime;
    
    /**
     * 創建時間
     */
    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;
    
    /**
     * 更新時間
     */
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
    
    /**
     * 創建人
     */
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    /**
     * 風險等級 (HIGH: 高, MEDIUM: 中, LOW: 低)
     */
    @Column(name = "risk_level", length = 10)
    private String riskLevel;
    
    /**
     * 備註
     */
    @Column(name = "remarks", length = 1000)
    private String remarks;
} 