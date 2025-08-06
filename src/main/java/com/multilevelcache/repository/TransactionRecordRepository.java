package com.multilevelcache.repository;

import com.multilevelcache.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易記錄Repository接口
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Repository
public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    
    /**
     * 根據用戶ID查詢交易記錄
     * 
     * @param userId 用戶ID
     * @return 交易記錄列表
     */
    List<TransactionRecord> findByUserIdOrderByTransactionTimeDesc(Long userId);
    
    /**
     * 根據用戶ID和時間範圍查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param startTime 開始時間
     * @param endTime 結束時間
     * @return 交易記錄列表
     */
    @Query("SELECT t FROM TransactionRecord t WHERE t.userId = :userId " +
           "AND t.transactionTime BETWEEN :startTime AND :endTime " +
           "ORDER BY t.transactionTime DESC")
    List<TransactionRecord> findByUserIdAndTimeRange(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根據用戶ID和交易類型查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param transactionType 交易類型
     * @return 交易記錄列表
     */
    List<TransactionRecord> findByUserIdAndTransactionTypeOrderByTransactionTimeDesc(
            Long userId, String transactionType);
    
    /**
     * 根據用戶ID和狀態查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param status 交易狀態
     * @return 交易記錄列表
     */
    List<TransactionRecord> findByUserIdAndStatusOrderByTransactionTimeDesc(
            Long userId, String status);
    
    /**
     * 根據交易流水號查詢交易記錄
     * 
     * @param transactionNo 交易流水號
     * @return 交易記錄
     */
    TransactionRecord findByTransactionNo(String transactionNo);
    
    /**
     * 統計用戶交易記錄數量
     * 
     * @param userId 用戶ID
     * @return 交易記錄數量
     */
    long countByUserId(Long userId);
    
    /**
     * 根據用戶ID查詢最近的交易記錄
     * 
     * @param userId 用戶ID
     * @param limit 限制數量
     * @return 交易記錄列表
     */
    @Query("SELECT t FROM TransactionRecord t WHERE t.userId = :userId " +
           "ORDER BY t.transactionTime DESC")
    List<TransactionRecord> findRecentTransactionsByUserId(
            @Param("userId") Long userId);
} 