package com.multilevelcache.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易記錄實體類
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Entity
@Table(name = "transaction_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 用戶ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * 交易類型 (DEPOSIT: 存款, WITHDRAW: 取款, TRANSFER: 轉賬)
     */
    @Column(name = "transaction_type", nullable = false, length = 20)
    private String transactionType;
    
    /**
     * 交易金額
     */
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    /**
     * 交易狀態 (SUCCESS: 成功, FAILED: 失敗, PENDING: 處理中)
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;
    
    /**
     * 交易對手方ID
     */
    @Column(name = "counterparty_id")
    private Long counterpartyId;
    
    /**
     * 交易描述
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 交易時間
     */
    @Column(name = "transaction_time", nullable = false)
    private LocalDateTime transactionTime;
    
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
     * 交易流水號
     */
    @Column(name = "transaction_no", nullable = false, unique = true, length = 50)
    private String transactionNo;
    
    /**
     * 賬戶餘額（交易後）
     */
    @Column(name = "balance_after", precision = 15, scale = 2)
    private BigDecimal balanceAfter;
    
    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    /**
     * 設備信息
     */
    @Column(name = "device_info", length = 200)
    private String deviceInfo;
} 