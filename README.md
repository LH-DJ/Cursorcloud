# MultiLevelCache - 多級緩存架構演示項目

## 項目概述

MultiLevelCache是一個基於Spring Boot的多級緩存架構演示項目，使用Caffeine + Redis實現兩級緩存策略，旨在將歷史交易明細查詢和黑名單過濾的響應時間降低到200ms以下。

## 技術架構

### 核心技術棧
- **Spring Boot 2.7.18** - 應用程序框架
- **Caffeine 3.1.8** - 本地緩存（L1緩存）
- **Redis** - 分布式緩存（L2緩存）
- **Spring Data JPA** - 數據訪問層
- **H2 Database** - 內存數據庫（用於演示）
- **Lombok** - 代碼簡化工具

### 緩存架構設計

```
┌─────────────────┐
│   客戶端請求     │
└─────────┬───────┘
          │
┌─────────▼───────┐
│   L1: Caffeine  │ ← 本地內存緩存，響應時間最快
│   (本地緩存)     │
└─────────┬───────┘
          │
┌─────────▼───────┐
│   L2: Redis     │ ← 分布式緩存，支持集群
│   (分布式緩存)   │
└─────────┬───────┘
          │
┌─────────▼───────┐
│   數據庫層      │ ← 最終數據源
│   (H2/MySQL)    │
└─────────────────┘
```

### 緩存策略

1. **L1緩存（Caffeine）**
   - 容量：10,000條記錄
   - 過期時間：寫入後5分鐘，訪問後10分鐘
   - 特點：響應時間最快，但容量有限

2. **L2緩存（Redis）**
   - 容量：無限制
   - 過期時間：30分鐘
   - 特點：支持分布式，容量大

3. **緩存更新策略**
   - 寫入時：同時更新L1和L2緩存
   - 讀取時：L1 → L2 → DB，L2命中時回填L1
   - 刪除時：同時清除L1和L2緩存

## 功能特性

### 交易記錄管理
- ✅ 根據用戶ID查詢交易記錄
- ✅ 根據時間範圍查詢交易記錄
- ✅ 根據交易類型查詢交易記錄
- ✅ 根據交易狀態查詢交易記錄
- ✅ 根據交易流水號查詢交易記錄
- ✅ 統計用戶交易記錄數量
- ✅ 批量保存交易記錄

### 黑名單管理
- ✅ 檢查用戶是否在黑名單中
- ✅ 檢查IP地址是否在黑名單中
- ✅ 檢查設備ID是否在黑名單中
- ✅ 檢查手機號是否在黑名單中
- ✅ 批量檢查黑名單
- ✅ 添加/移除黑名單記錄

### 性能優化
- ✅ 多級緩存架構
- ✅ 緩存命中率優化
- ✅ 並發性能優化
- ✅ 響應時間監控

## 快速開始

### 環境要求
- JDK 8+
- Maven 3.6+
- Redis 6.0+

### 安裝和運行

1. **克隆項目**
```bash
git clone <repository-url>
cd MultiLevelCache
```

2. **啟動Redis服務**
```bash
# Windows
redis-server

# Linux/Mac
redis-server /etc/redis/redis.conf
```

3. **編譯項目**
```bash
mvn clean compile
```

4. **運行應用程序**
```bash
mvn spring-boot:run
```

5. **訪問應用程序**
- 應用程序地址：http://localhost:8080
- H2數據庫控制台：http://localhost:8080/h2-console

### 測試數據

項目啟動時會自動生成測試數據：
- 100個用戶，每個用戶10-50條交易記錄
- 90條黑名單記錄（用戶ID、IP地址、設備ID、手機號）

## API接口

### 交易記錄API

#### 查詢用戶交易記錄
```http
GET /api/transactions/user/{userId}
```

#### 根據時間範圍查詢交易記錄
```http
GET /api/transactions/user/{userId}/time-range?startTime=2024-01-01T00:00:00&endTime=2024-12-31T23:59:59
```

#### 根據交易流水號查詢交易記錄
```http
GET /api/transactions/transaction/{transactionNo}
```

#### 統計用戶交易記錄數量
```http
GET /api/transactions/user/{userId}/count
```

### 黑名單API

#### 檢查用戶是否在黑名單中
```http
GET /api/blacklist/user/{userId}/check
```

#### 檢查IP地址是否在黑名單中
```http
GET /api/blacklist/ip/{ipAddress}/check
```

#### 批量檢查用戶黑名單
```http
POST /api/blacklist/batch-check/users
Content-Type: application/json

[1, 2, 3, 4, 5]
```

## 性能測試

### 運行性能測試
```bash
mvn test -Dtest=PerformanceTest
```

### 性能指標
- **響應時間目標**：平均響應時間 ≤ 200ms
- **成功率目標**：95%的請求響應時間 ≤ 200ms
- **並發性能**：支持1000+ QPS

### 測試結果示例
```
交易記錄查詢性能測試結果:
總測試次數: 1000
平均響應時間: 45.23ms
最大響應時間: 180ms
最小響應時間: 2ms
200ms以下響應次數: 998 (99.8%)

黑名單查詢性能測試結果:
總測試次數: 1000
平均響應時間: 12.45ms
最大響應時間: 95ms
最小響應時間: 1ms
200ms以下響應次數: 1000 (100.0%)
```

## 配置說明

### 緩存配置
```yaml
spring:
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=10000,expireAfterWrite=5m,expireAfterAccess=10m
  
  redis:
    host: localhost
    port: 6379
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
```

### 性能監控配置
```yaml
app:
  cache:
    stats:
      enabled: true
    performance:
      enabled: true
      threshold: 200ms
```

## 架構優勢

### 1. 高性能
- **L1緩存**：本地內存，響應時間 < 1ms
- **L2緩存**：分布式緩存，響應時間 < 10ms
- **數據庫**：最終數據源，響應時間 < 200ms

### 2. 高可用
- **緩存降級**：Redis故障時自動降級到數據庫
- **數據一致性**：寫入時同步更新多級緩存
- **容錯機制**：緩存異常時直接訪問數據庫

### 3. 可擴展
- **水平擴展**：Redis支持集群部署
- **垂直擴展**：Caffeine支持內存擴展
- **業務擴展**：支持多種緩存策略

### 4. 易維護
- **統一接口**：MultiLevelCacheService提供統一緩存接口
- **配置化**：支持動態配置緩存參數
- **監控化**：提供緩存命中率和性能監控

## 最佳實踐

### 1. 緩存鍵設計
- 使用業務前綴：`user_transactions:123`
- 包含版本信息：`v1:user_transactions:123`
- 避免特殊字符：使用下劃線分隔

### 2. 緩存更新策略
- **Cache-Aside**：讀取時檢查緩存，寫入時更新緩存
- **Write-Through**：寫入時同步更新緩存
- **Write-Behind**：異步更新緩存（適用於高寫入場景）

### 3. 緩存失效策略
- **TTL過期**：設置合理的過期時間
- **主動失效**：數據更新時主動清除緩存
- **批量失效**：批量操作時批量清除緩存

### 4. 監控指標
- **緩存命中率**：L1命中率 > 80%，L2命中率 > 60%
- **響應時間**：平均響應時間 < 200ms
- **錯誤率**：緩存錯誤率 < 1%

## 故障排除

### 常見問題

1. **Redis連接失敗**
   - 檢查Redis服務是否啟動
   - 檢查Redis配置是否正確
   - 查看應用程序日誌

2. **緩存命中率低**
   - 檢查緩存鍵設計是否合理
   - 檢查緩存容量是否足夠
   - 檢查緩存過期時間是否合適

3. **響應時間超標**
   - 檢查數據庫查詢是否優化
   - 檢查緩存配置是否合理
   - 檢查網絡延遲是否過高

### 調試方法

1. **啟用調試日誌**
```yaml
logging:
  level:
    com.multilevelcache: DEBUG
    org.springframework.cache: DEBUG
```

2. **查看緩存統計**
```java
// 獲取Caffeine緩存統計
CaffeineCache cache = (CaffeineCache) caffeineCacheManager.getCache("user_transactions");
com.github.benmanes.caffeine.cache.stats.CacheStats stats = cache.getNativeCache().stats();
```

3. **監控Redis緩存**
```bash
# 查看Redis緩存信息
redis-cli info memory
redis-cli info stats
```

## 貢獻指南

1. Fork項目
2. 創建特性分支：`git checkout -b feature/AmazingFeature`
3. 提交更改：`git commit -m 'Add some AmazingFeature'`
4. 推送分支：`git push origin feature/AmazingFeature`
5. 創建Pull Request

## 版本歷史

- **v1.0.0** - 初始版本，實現基本的多級緩存架構

## 授權

本項目採用MIT授權協議 - 詳見 [LICENSE](LICENSE) 文件

## 聯繫方式

- 項目維護者：MultiLevelCache Team
- 郵箱：support@multilevelcache.com
- 項目地址：https://github.com/multilevelcache/demo

---

**注意**：本項目僅用於演示多級緩存架構，生產環境使用時請根據實際需求進行調整和優化。 