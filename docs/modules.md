# CursorCloud 模組說明

## 存儲服務 (cursor-cloud-storage)

### 功能概述
存儲服務提供文件上傳、下載、管理等功能，基於 MinIO 對象存儲實現。

### 核心功能
- **文件上傳**: 支持多種文件格式上傳，自動生成唯一文件名
- **文件下載**: 提供文件下載和預簽名URL訪問
- **文件管理**: 文件信息查詢、刪除、批量操作
- **文件統計**: 按用戶統計文件數量、大小、類型分布
- **重複檢測**: 基於MD5檢測重複文件，節省存儲空間

### 技術特點
- 使用 MinIO 作為對象存儲後端
- 支持文件去重和預簽名URL
- 完整的文件元數據管理
- 按用戶隔離的文件存儲

### API 接口
```
POST /storage/upload          # 文件上傳
GET  /storage/download/{id}   # 文件下載
GET  /storage/{id}           # 獲取文件信息
DELETE /storage/{id}         # 刪除文件
GET  /storage/user/{userId}  # 獲取用戶文件列表
GET  /storage/statistics/{userId} # 獲取文件統計
```

## 監控服務 (cursor-cloud-monitor)

### 功能概述
監控服務提供系統指標收集、告警規則管理、告警處理等功能。

### 核心功能
- **指標收集**: 收集JVM、系統、應用層指標
- **告警規則**: 支持多種指標的告警規則配置
- **告警處理**: 告警記錄管理和處理流程
- **系統概覽**: 提供系統整體運行狀態概覽
- **歷史數據**: 支持指標歷史數據查詢

### 監控指標
- **JVM指標**: 堆內存、非堆內存、線程數
- **系統指標**: CPU使用率、內存使用率、磁盤使用率
- **網絡指標**: 接收/發送字節數
- **應用指標**: 請求數、錯誤數、響應時間

### 告警功能
- **多級告警**: 支持低、中、高、緊急四個級別
- **靈活規則**: 支持多種比較運算符和閾值設置
- **通知渠道**: 支持郵件、短信、Webhook等通知方式
- **告警處理**: 完整的告警處理流程和記錄

### API 接口
```
POST /monitor/metrics/collect     # 收集指標
GET  /monitor/metrics/current     # 獲取實時指標
GET  /monitor/metrics/history     # 獲取歷史指標
GET  /monitor/metrics/all         # 獲取所有服務指標

POST /monitor/alert/rules         # 創建告警規則
GET  /monitor/alert/rules         # 獲取告警規則
PUT  /monitor/alert/rules/{id}    # 更新告警規則
DELETE /monitor/alert/rules/{id}  # 刪除告警規則

GET  /monitor/alert/unhandled     # 獲取未處理告警
POST /monitor/alert/{id}/handle   # 處理告警
GET  /monitor/alert/statistics    # 獲取告警統計
GET  /monitor/overview            # 獲取系統概覽
```

## 數據庫設計

### 存儲服務數據庫 (cursor_cloud_storage)
```sql
-- 文件信息表
CREATE TABLE file_info (
    id BIGINT PRIMARY KEY,
    file_name VARCHAR(200),
    original_file_name VARCHAR(200),
    file_path VARCHAR(500),
    file_url VARCHAR(500),
    file_size BIGINT,
    file_type VARCHAR(100),
    file_md5 VARCHAR(32),
    bucket_name VARCHAR(100),
    object_name VARCHAR(500),
    upload_user_id BIGINT,
    status TINYINT,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT
);
```

### 監控服務數據庫 (cursor_cloud_monitor)
```sql
-- 系統指標表
CREATE TABLE system_metrics (
    id BIGINT PRIMARY KEY,
    service_name VARCHAR(100),
    instance_id VARCHAR(100),
    cpu_usage DECIMAL(5,2),
    memory_usage DECIMAL(5,2),
    disk_usage DECIMAL(5,2),
    network_rx_bytes BIGINT,
    network_tx_bytes BIGINT,
    thread_count INT,
    active_thread_count INT,
    heap_memory_usage BIGINT,
    non_heap_memory_usage BIGINT,
    request_count BIGINT,
    error_count BIGINT,
    avg_response_time DECIMAL(10,2),
    max_response_time DECIMAL(10,2),
    min_response_time DECIMAL(10,2),
    collect_time DATETIME,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT
);

-- 告警規則表
CREATE TABLE alert_rule (
    id BIGINT PRIMARY KEY,
    rule_name VARCHAR(100),
    description VARCHAR(500),
    service_name VARCHAR(100),
    metric_name VARCHAR(100),
    operator VARCHAR(10),
    threshold DECIMAL(10,2),
    duration INT,
    severity TINYINT,
    message_template VARCHAR(500),
    notify_channels VARCHAR(200),
    notify_receivers VARCHAR(500),
    status TINYINT,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT
);

-- 告警記錄表
CREATE TABLE alert_record (
    id BIGINT PRIMARY KEY,
    rule_id BIGINT,
    service_name VARCHAR(100),
    instance_id VARCHAR(100),
    metric_name VARCHAR(100),
    metric_value DECIMAL(10,2),
    threshold DECIMAL(10,2),
    severity TINYINT,
    message VARCHAR(500),
    status TINYINT,
    handler VARCHAR(100),
    handle_time DATETIME,
    handle_note VARCHAR(500),
    alert_time DATETIME,
    recovery_time DATETIME,
    create_time DATETIME,
    update_time DATETIME,
    deleted TINYINT
);
```

## 部署配置

### 存儲服務配置
```yaml
server:
  port: 8085

minio:
  endpoint: http://localhost:9000
  accessKey: minioadmin
  secretKey: minioadmin
  bucket: cursor-cloud

spring:
  redis:
    database: 5
```

### 監控服務配置
```yaml
server:
  port: 8087

spring:
  redis:
    database: 6

management:
  metrics:
    export:
      prometheus:
        enabled: true
```

## 使用示例

### 文件上傳
```bash
curl -X POST "http://localhost:8080/storage/upload" \
  -F "file=@test.jpg" \
  -F "userId=1"
```

### 收集系統指標
```bash
curl -X POST "http://localhost:8080/monitor/metrics/collect" \
  -d "serviceName=cursor-cloud-user&instanceId=instance-1"
```

### 創建告警規則
```bash
curl -X POST "http://localhost:8080/monitor/alert/rules" \
  -H "Content-Type: application/json" \
  -d '{
    "ruleName": "CPU告警",
    "description": "CPU使用率超過80%告警",
    "serviceName": "cursor-cloud-user",
    "metricName": "cpuUsage",
    "operator": ">",
    "threshold": 80.0,
    "severity": 3,
    "messageTemplate": "服務{serviceName}的{metricName}指標值{metricValue}超過閾值{threshold}"
  }'
```

## 注意事項

1. **存儲服務**:
   - 需要先啟動 MinIO 服務
   - 確保存儲桶已創建
   - 文件大小限制需要根據實際需求配置

2. **監控服務**:
   - 指標收集頻率建議設置為1-5分鐘
   - 歷史數據保留時間根據存儲容量調整
   - 告警規則需要根據實際業務需求配置

3. **性能優化**:
   - 存儲服務可以配置CDN加速
   - 監控服務可以配置數據壓縮和清理策略
   - 建議使用Redis緩存熱點數據 