package com.multilevelcache.controller;

import com.multilevelcache.entity.TransactionRecord;
import com.multilevelcache.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易記錄控制器
 * 提供交易記錄相關的REST API接口
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/transactions")
@Slf4j
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * 根據用戶ID查詢交易記錄
     * 
     * @param userId 用戶ID
     * @return 交易記錄列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionRecord>> getTransactionsByUserId(@PathVariable Long userId) {
        log.info("Querying transactions for user: {}", userId);
        long startTime = System.currentTimeMillis();
        
        List<TransactionRecord> transactions = transactionService.getTransactionsByUserId(userId);
        
        long endTime = System.currentTimeMillis();
        log.info("Query completed for user: {}, found {} records, time: {}ms", 
                userId, transactions.size(), endTime - startTime);
        
        return ResponseEntity.ok(transactions);
    }

    /**
     * 根據用戶ID和時間範圍查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param startTime 開始時間
     * @param endTime 結束時間
     * @return 交易記錄列表
     */
    @GetMapping("/user/{userId}/time-range")
    public ResponseEntity<List<TransactionRecord>> getTransactionsByTimeRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        log.info("Querying transactions for user: {} between {} and {}", userId, startTime, endTime);
        long startQueryTime = System.currentTimeMillis();
        
        List<TransactionRecord> transactions = transactionService.getTransactionsByUserIdAndTimeRange(userId, startTime, endTime);
        
        long endQueryTime = System.currentTimeMillis();
        log.info("Query completed for user: {}, found {} records, time: {}ms", 
                userId, transactions.size(), endQueryTime - startQueryTime);
        
        return ResponseEntity.ok(transactions);
    }

    /**
     * 根據交易流水號查詢交易記錄
     * 
     * @param transactionNo 交易流水號
     * @return 交易記錄
     */
    @GetMapping("/transaction/{transactionNo}")
    public ResponseEntity<TransactionRecord> getTransactionByNo(@PathVariable String transactionNo) {
        log.info("Querying transaction by no: {}", transactionNo);
        long startTime = System.currentTimeMillis();
        
        return transactionService.getTransactionByNo(transactionNo)
                .map(transaction -> {
                    long endTime = System.currentTimeMillis();
                    log.info("Query completed for transaction: {}, time: {}ms", transactionNo, endTime - startTime);
                    return ResponseEntity.ok(transaction);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根據用戶ID和交易類型查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param transactionType 交易類型
     * @return 交易記錄列表
     */
    @GetMapping("/user/{userId}/type/{transactionType}")
    public ResponseEntity<List<TransactionRecord>> getTransactionsByType(
            @PathVariable Long userId,
            @PathVariable String transactionType) {
        
        log.info("Querying transactions for user: {} type: {}", userId, transactionType);
        long startTime = System.currentTimeMillis();
        
        List<TransactionRecord> transactions = transactionService.getTransactionsByUserIdAndType(userId, transactionType);
        
        long endTime = System.currentTimeMillis();
        log.info("Query completed for user: {} type: {}, found {} records, time: {}ms", 
                userId, transactionType, transactions.size(), endTime - startTime);
        
        return ResponseEntity.ok(transactions);
    }

    /**
     * 根據用戶ID和狀態查詢交易記錄
     * 
     * @param userId 用戶ID
     * @param status 交易狀態
     * @return 交易記錄列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<TransactionRecord>> getTransactionsByStatus(
            @PathVariable Long userId,
            @PathVariable String status) {
        
        log.info("Querying transactions for user: {} status: {}", userId, status);
        long startTime = System.currentTimeMillis();
        
        List<TransactionRecord> transactions = transactionService.getTransactionsByUserIdAndStatus(userId, status);
        
        long endTime = System.currentTimeMillis();
        log.info("Query completed for user: {} status: {}, found {} records, time: {}ms", 
                userId, status, transactions.size(), endTime - startTime);
        
        return ResponseEntity.ok(transactions);
    }

    /**
     * 統計用戶交易記錄數量
     * 
     * @param userId 用戶ID
     * @return 交易記錄數量
     */
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> countTransactionsByUserId(@PathVariable Long userId) {
        log.info("Counting transactions for user: {}", userId);
        long startTime = System.currentTimeMillis();
        
        long count = transactionService.countTransactionsByUserId(userId);
        
        long endTime = System.currentTimeMillis();
        log.info("Count completed for user: {}, count: {}, time: {}ms", userId, count, endTime - startTime);
        
        return ResponseEntity.ok(count);
    }

    /**
     * 保存交易記錄
     * 
     * @param transaction 交易記錄
     * @return 保存後的交易記錄
     */
    @PostMapping
    public ResponseEntity<TransactionRecord> saveTransaction(@RequestBody TransactionRecord transaction) {
        log.info("Saving transaction: {}", transaction.getTransactionNo());
        long startTime = System.currentTimeMillis();
        
        TransactionRecord savedTransaction = transactionService.saveTransaction(transaction);
        
        long endTime = System.currentTimeMillis();
        log.info("Save completed for transaction: {}, time: {}ms", transaction.getTransactionNo(), endTime - startTime);
        
        return ResponseEntity.ok(savedTransaction);
    }

    /**
     * 批量保存交易記錄
     * 
     * @param transactions 交易記錄列表
     * @return 保存後的交易記錄列表
     */
    @PostMapping("/batch")
    public ResponseEntity<List<TransactionRecord>> saveTransactions(@RequestBody List<TransactionRecord> transactions) {
        log.info("Saving {} transactions", transactions.size());
        long startTime = System.currentTimeMillis();
        
        List<TransactionRecord> savedTransactions = transactionService.saveTransactions(transactions);
        
        long endTime = System.currentTimeMillis();
        log.info("Batch save completed, saved {} transactions, time: {}ms", 
                savedTransactions.size(), endTime - startTime);
        
        return ResponseEntity.ok(savedTransactions);
    }

    /**
     * 刪除交易記錄
     * 
     * @param transactionId 交易記錄ID
     * @return 刪除結果
     */
    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long transactionId) {
        log.info("Deleting transaction: {}", transactionId);
        long startTime = System.currentTimeMillis();
        
        transactionService.deleteTransaction(transactionId);
        
        long endTime = System.currentTimeMillis();
        log.info("Delete completed for transaction: {}, time: {}ms", transactionId, endTime - startTime);
        
        return ResponseEntity.ok().build();
    }
} 