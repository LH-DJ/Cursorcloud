package com.multilevelcache.service;

import com.multilevelcache.cache.MultiLevelCacheService;
import com.multilevelcache.entity.TransactionRecord;
import com.multilevelcache.repository.TransactionRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 交易記錄服務類
 * 使用多級緩存優化查詢性能
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Service
@Slf4j
public class TransactionService {

    @Autowired
    private TransactionRecordRepository transactionRepository;

    @Autowired
    private MultiLevelCacheService cacheService;

    /**
     * 根據用戶ID查詢交易記錄（使用多級緩存）
     * 
     * @param userId 用戶ID
     * @return 交易記錄列表
     */
    public List<TransactionRecord> getTransactionsByUserId(Long userId) {
        String cacheKey = "user_transactions:" + userId;
        
        return cacheService.get("user_transactions", cacheKey, () -> {
            log.info("Loading transactions from database for user: {}", userId);
            return transactionRepository.findByUserIdOrderByTransactionTimeDesc(userId);
        });
    }

    /**
     * 根據用戶ID和時間範圍查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param startTime 開始時間
     * @param endTime 結束時間
     * @return 交易記錄列表
     */
    public List<TransactionRecord> getTransactionsByUserIdAndTimeRange(
            Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        String cacheKey = String.format("user_transactions_time:%d:%s:%s", 
                userId, startTime, endTime);
        
        return cacheService.get("user_transactions", cacheKey, () -> {
            log.info("Loading transactions from database for user: {} between {} and {}", 
                    userId, startTime, endTime);
            return transactionRepository.findByUserIdAndTimeRange(userId, startTime, endTime);
        });
    }

    /**
     * 根據交易流水號查詢交易記錄
     * 
     * @param transactionNo 交易流水號
     * @return 交易記錄
     */
    public Optional<TransactionRecord> getTransactionByNo(String transactionNo) {
        String cacheKey = "transaction_no:" + transactionNo;
        
        return Optional.ofNullable(cacheService.get("transaction_records", cacheKey, () -> {
            log.info("Loading transaction from database for transaction no: {}", transactionNo);
            return transactionRepository.findByTransactionNo(transactionNo);
        }));
    }

    /**
     * 根據用戶ID和交易類型查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param transactionType 交易類型
     * @return 交易記錄列表
     */
    public List<TransactionRecord> getTransactionsByUserIdAndType(Long userId, String transactionType) {
        String cacheKey = String.format("user_transactions_type:%d:%s", userId, transactionType);
        
        return cacheService.get("user_transactions", cacheKey, () -> {
            log.info("Loading transactions from database for user: {} type: {}", userId, transactionType);
            return transactionRepository.findByUserIdAndTransactionTypeOrderByTransactionTimeDesc(userId, transactionType);
        });
    }

    /**
     * 根據用戶ID和狀態查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param status 交易狀態
     * @return 交易記錄列表
     */
    public List<TransactionRecord> getTransactionsByUserIdAndStatus(Long userId, String status) {
        String cacheKey = String.format("user_transactions_status:%d:%s", userId, status);
        
        return cacheService.get("user_transactions", cacheKey, () -> {
            log.info("Loading transactions from database for user: {} status: {}", userId, status);
            return transactionRepository.findByUserIdAndStatusOrderByTransactionTimeDesc(userId, status);
        });
    }

    /**
     * 統計用戶交易記錄數量
     * 
     * @param userId 用戶ID
     * @return 交易記錄數量
     */
    public long countTransactionsByUserId(Long userId) {
        String cacheKey = "user_transactions_count:" + userId;
        
        return cacheService.get("user_transactions", cacheKey, () -> {
            log.info("Counting transactions from database for user: {}", userId);
            return transactionRepository.countByUserId(userId);
        });
    }

    /**
     * 保存交易記錄（同時更新緩存）
     * 
     * @param transaction 交易記錄
     * @return 保存後的交易記錄
     */
    @CacheEvict(value = {"user_transactions", "transaction_records"}, allEntries = true)
    public TransactionRecord saveTransaction(TransactionRecord transaction) {
        log.info("Saving transaction: {}", transaction.getTransactionNo());
        TransactionRecord savedTransaction = transactionRepository.save(transaction);
        
        // 手動更新相關緩存
        String userCacheKey = "user_transactions:" + transaction.getUserId();
        String transactionCacheKey = "transaction_no:" + transaction.getTransactionNo();
        
        cacheService.evict("user_transactions", userCacheKey);
        cacheService.evict("transaction_records", transactionCacheKey);
        
        return savedTransaction;
    }

    /**
     * 批量保存交易記錄
     * 
     * @param transactions 交易記錄列表
     * @return 保存後的交易記錄列表
     */
    @CacheEvict(value = {"user_transactions", "transaction_records"}, allEntries = true)
    public List<TransactionRecord> saveTransactions(List<TransactionRecord> transactions) {
        log.info("Saving {} transactions", transactions.size());
        List<TransactionRecord> savedTransactions = transactionRepository.saveAll(transactions);
        
        // 清空相關緩存
        cacheService.clear("user_transactions");
        cacheService.clear("transaction_records");
        
        return savedTransactions;
    }

    /**
     * 刪除交易記錄
     * 
     * @param transactionId 交易記錄ID
     */
    @CacheEvict(value = {"user_transactions", "transaction_records"}, allEntries = true)
    public void deleteTransaction(Long transactionId) {
        log.info("Deleting transaction: {}", transactionId);
        transactionRepository.deleteById(transactionId);
        
        // 清空相關緩存
        cacheService.clear("user_transactions");
        cacheService.clear("transaction_records");
    }
} 