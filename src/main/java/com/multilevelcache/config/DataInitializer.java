package com.multilevelcache.config;

import com.multilevelcache.entity.BlacklistRecord;
import com.multilevelcache.entity.TransactionRecord;
import com.multilevelcache.repository.BlacklistRecordRepository;
import com.multilevelcache.repository.TransactionRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * 數據初始化類
 * 用於生成測試數據
 * 
 * @author MultiLevelCache Team
 * @version 1.0.0
 */
@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private TransactionRecordRepository transactionRepository;

    @Autowired
    private BlacklistRecordRepository blacklistRepository;

    private final Random random = new Random();

    @Override
    public void run(String... args) throws Exception {
        log.info("開始初始化測試數據...");
        
        // 初始化交易記錄數據
        initTransactionData();
        
        // 初始化黑名單數據
        initBlacklistData();
        
        log.info("測試數據初始化完成！");
    }

    /**
     * 初始化交易記錄數據
     */
    private void initTransactionData() {
        log.info("初始化交易記錄數據...");
        
        List<TransactionRecord> transactions = new ArrayList<>();
        
        // 為每個用戶生成交易記錄
        for (long userId = 1; userId <= 100; userId++) {
            // 每個用戶生成10-50條交易記錄
            int transactionCount = random.nextInt(41) + 10;
            
            for (int i = 0; i < transactionCount; i++) {
                TransactionRecord transaction = generateTransactionRecord(userId);
                transactions.add(transaction);
            }
        }
        
        transactionRepository.saveAll(transactions);
        log.info("成功初始化 {} 條交易記錄", transactions.size());
    }

    /**
     * 生成交易記錄
     */
    private TransactionRecord generateTransactionRecord(Long userId) {
        String[] transactionTypes = {"DEPOSIT", "WITHDRAW", "TRANSFER"};
        String[] statuses = {"SUCCESS", "FAILED", "PENDING"};
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime transactionTime = now.minusDays(random.nextInt(365))
                .minusHours(random.nextInt(24))
                .minusMinutes(random.nextInt(60));
        
        return TransactionRecord.builder()
                .userId(userId)
                .transactionType(transactionTypes[random.nextInt(transactionTypes.length)])
                .amount(new BigDecimal(random.nextInt(10000) + 1))
                .status(statuses[random.nextInt(statuses.length)])
                .counterpartyId(random.nextBoolean() ? random.nextLong(100) + 1 : null)
                .description("測試交易記錄 - " + UUID.randomUUID().toString().substring(0, 8))
                .transactionTime(transactionTime)
                .createdTime(transactionTime)
                .updatedTime(transactionTime)
                .transactionNo("TXN" + System.currentTimeMillis() + random.nextInt(1000))
                .balanceAfter(new BigDecimal(random.nextInt(50000) + 1000))
                .ipAddress("192.168." + random.nextInt(256) + "." + random.nextInt(256))
                .deviceInfo("Device-" + random.nextInt(1000))
                .build();
    }

    /**
     * 初始化黑名單數據
     */
    private void initBlacklistData() {
        log.info("初始化黑名單數據...");
        
        List<BlacklistRecord> blacklistRecords = new ArrayList<>();
        
        // 生成用戶ID黑名單
        for (int i = 0; i < 20; i++) {
            BlacklistRecord record = generateBlacklistRecord("USER_ID", String.valueOf(random.nextLong(100) + 1));
            blacklistRecords.add(record);
        }
        
        // 生成IP地址黑名單
        for (int i = 0; i < 30; i++) {
            String ipAddress = "192.168." + random.nextInt(256) + "." + random.nextInt(256);
            BlacklistRecord record = generateBlacklistRecord("IP_ADDRESS", ipAddress);
            blacklistRecords.add(record);
        }
        
        // 生成設備ID黑名單
        for (int i = 0; i < 25; i++) {
            String deviceId = "DEVICE-" + random.nextInt(1000);
            BlacklistRecord record = generateBlacklistRecord("DEVICE_ID", deviceId);
            blacklistRecords.add(record);
        }
        
        // 生成手機號黑名單
        for (int i = 0; i < 15; i++) {
            String phone = "138" + String.format("%08d", random.nextInt(100000000));
            BlacklistRecord record = generateBlacklistRecord("PHONE", phone);
            blacklistRecords.add(record);
        }
        
        blacklistRepository.saveAll(blacklistRecords);
        log.info("成功初始化 {} 條黑名單記錄", blacklistRecords.size());
    }

    /**
     * 生成黑名單記錄
     */
    private BlacklistRecord generateBlacklistRecord(String blacklistType, String blacklistValue) {
        String[] riskLevels = {"HIGH", "MEDIUM", "LOW"};
        String[] reasons = {
            "可疑交易行為",
            "異常登錄活動",
            "風險操作",
            "違規行為",
            "系統檢測異常"
        };
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime effectiveTime = now.minusDays(random.nextInt(30));
        LocalDateTime expireTime = random.nextBoolean() ? 
                effectiveTime.plusDays(random.nextInt(365) + 30) : null;
        
        return BlacklistRecord.builder()
                .userId(random.nextLong(100) + 1)
                .blacklistType(blacklistType)
                .blacklistValue(blacklistValue)
                .reason(reasons[random.nextInt(reasons.length)])
                .status("ACTIVE")
                .effectiveTime(effectiveTime)
                .expireTime(expireTime)
                .createdTime(effectiveTime)
                .updatedTime(effectiveTime)
                .createdBy("SYSTEM")
                .riskLevel(riskLevels[random.nextInt(riskLevels.length)])
                .remarks("自動生成的測試黑名單記錄")
                .build();
    }
} 