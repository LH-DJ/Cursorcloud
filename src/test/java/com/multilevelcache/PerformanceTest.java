package com.multilevelcache;

import com.multilevelcache.service.BlacklistService;
import com.multilevelcache.service.TransactionService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 性能測試類
 * 測試多級緩存的性能表現
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@SpringBootTest
@Slf4j
public class PerformanceTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private BlacklistService blacklistService;

    /**
     * 測試交易記錄查詢性能
     */
    @Test
    public void testTransactionQueryPerformance() {
        log.info("開始測試交易記錄查詢性能...");
        
        int testCount = 1000;
        List<Long> responseTimes = new ArrayList<>();
        
        // 測試查詢用戶交易記錄
        for (int i = 0; i < testCount; i++) {
            long userId = (i % 100) + 1; // 用戶ID範圍1-100
            
            long startTime = System.currentTimeMillis();
            transactionService.getTransactionsByUserId(userId);
            long endTime = System.currentTimeMillis();
            
            responseTimes.add(endTime - startTime);
            
            if ((i + 1) % 100 == 0) {
                log.info("已完成 {}/{} 次測試", i + 1, testCount);
            }
        }
        
        // 計算統計數據
        double avgResponseTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long maxResponseTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long minResponseTime = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);
        
        // 統計200ms以下的響應時間
        long under200ms = responseTimes.stream().filter(time -> time <= 200).count();
        double under200msPercentage = (double) under200ms / testCount * 100;
        
        log.info("交易記錄查詢性能測試結果:");
        log.info("總測試次數: {}", testCount);
        log.info("平均響應時間: {:.2f}ms", avgResponseTime);
        log.info("最大響應時間: {}ms", maxResponseTime);
        log.info("最小響應時間: {}ms", minResponseTime);
        log.info("200ms以下響應次數: {} ({}%)", under200ms, under200msPercentage);
        
        // 驗證性能目標
        assert avgResponseTime <= 200 : "平均響應時間超過200ms: " + avgResponseTime;
        assert under200msPercentage >= 95 : "200ms以下響應比例低於95%: " + under200msPercentage;
    }

    /**
     * 測試黑名單查詢性能
     */
    @Test
    public void testBlacklistQueryPerformance() {
        log.info("開始測試黑名單查詢性能...");
        
        int testCount = 1000;
        List<Long> responseTimes = new ArrayList<>();
        
        // 測試查詢用戶黑名單
        for (int i = 0; i < testCount; i++) {
            long userId = (i % 100) + 1; // 用戶ID範圍1-100
            
            long startTime = System.currentTimeMillis();
            blacklistService.isUserBlacklisted(userId);
            long endTime = System.currentTimeMillis();
            
            responseTimes.add(endTime - startTime);
            
            if ((i + 1) % 100 == 0) {
                log.info("已完成 {}/{} 次測試", i + 1, testCount);
            }
        }
        
        // 計算統計數據
        double avgResponseTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long maxResponseTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long minResponseTime = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);
        
        // 統計200ms以下的響應時間
        long under200ms = responseTimes.stream().filter(time -> time <= 200).count();
        double under200msPercentage = (double) under200ms / testCount * 100;
        
        log.info("黑名單查詢性能測試結果:");
        log.info("總測試次數: {}", testCount);
        log.info("平均響應時間: {:.2f}ms", avgResponseTime);
        log.info("最大響應時間: {}ms", maxResponseTime);
        log.info("最小響應時間: {}ms", minResponseTime);
        log.info("200ms以下響應次數: {} ({}%)", under200ms, under200msPercentage);
        
        // 驗證性能目標
        assert avgResponseTime <= 200 : "平均響應時間超過200ms: " + avgResponseTime;
        assert under200msPercentage >= 95 : "200ms以下響應比例低於95%: " + under200msPercentage;
    }

    /**
     * 測試並發性能
     */
    @Test
    public void testConcurrentPerformance() throws InterruptedException {
        log.info("開始測試並發性能...");
        
        int threadCount = 50;
        int requestsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        // 並發測試交易記錄查詢
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < requestsPerThread; j++) {
                    long userId = (threadId * requestsPerThread + j) % 100 + 1;
                    transactionService.getTransactionsByUserId(userId);
                }
            }, executor);
            futures.add(future);
        }
        
        // 並發測試黑名單查詢
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < requestsPerThread; j++) {
                    long userId = (threadId * requestsPerThread + j) % 100 + 1;
                    blacklistService.isUserBlacklisted(userId);
                }
            }, executor);
            futures.add(future);
        }
        
        // 等待所有任務完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        int totalRequests = threadCount * requestsPerThread * 2; // 交易記錄 + 黑名單
        double requestsPerSecond = (double) totalRequests / totalTime * 1000;
        
        log.info("並發性能測試結果:");
        log.info("線程數: {}", threadCount);
        log.info("每線程請求數: {}", requestsPerThread);
        log.info("總請求數: {}", totalRequests);
        log.info("總耗時: {}ms", totalTime);
        log.info("每秒請求數: {:.2f}", requestsPerSecond);
        
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        // 驗證並發性能
        assert requestsPerSecond >= 1000 : "每秒請求數低於1000: " + requestsPerSecond;
    }

    /**
     * 測試緩存命中率
     */
    @Test
    public void testCacheHitRate() {
        log.info("開始測試緩存命中率...");
        
        // 第一次查詢（緩存未命中）
        long startTime1 = System.currentTimeMillis();
        transactionService.getTransactionsByUserId(1L);
        long time1 = System.currentTimeMillis() - startTime1;
        
        // 第二次查詢（緩存命中）
        long startTime2 = System.currentTimeMillis();
        transactionService.getTransactionsByUserId(1L);
        long time2 = System.currentTimeMillis() - startTime2;
        
        log.info("緩存命中率測試結果:");
        log.info("第一次查詢（緩存未命中）: {}ms", time1);
        log.info("第二次查詢（緩存命中）: {}ms", time2);
        log.info("性能提升: {:.2f}倍", (double) time1 / time2);
        
        // 驗證緩存效果
        assert time2 < time1 : "緩存未生效，第二次查詢時間: " + time2 + "ms";
        assert time2 <= 50 : "緩存命中後響應時間超過50ms: " + time2 + "ms";
    }
} 