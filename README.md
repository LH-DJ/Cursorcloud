# CursorCloud 微服務項目

## 項目概述

CursorCloud 是一個基於 Spring Cloud Alibaba 的企業級微服務架構項目，整合了完整的微服務生態系統，包括服務註冊發現、配置管理、網關、負載均衡、分佈式事務、熔斷限流、對象存儲等核心功能。

## 技術棧

- **Spring Boot**: 3.2.0
- **Spring Cloud**: 2023.0.0
- **Spring Cloud Alibaba**: 2022.0.0.0
- **Nacos**: 2.3.0 (服務註冊與配置中心)
- **MySQL**: 8.0.33 (主從複製)
- **ShardingSphere**: 5.3.2 (分庫分表)
- **Gateway**: 4.1.0 (API網關)
- **OpenFeign**: 4.1.0 (服務調用)
- **Seata**: 1.7.0 (分佈式事務)
- **Sentinel**: 1.8.6 (熔斷限流)
- **MinIO**: 8.5.2 (對象存儲)
- **Redis**: 7.0.12 (緩存)

## 項目架構

```
CursorCloud/
├── cursor-cloud-gateway/          # API網關服務
├── cursor-cloud-auth/             # 認證授權服務
├── cursor-cloud-user/             # 用戶管理服務
├── cursor-cloud-order/            # 訂單管理服務
├── cursor-cloud-product/          # 商品管理服務
├── cursor-cloud-payment/          # 支付服務
├── cursor-cloud-storage/          # 文件存儲服務
├── cursor-cloud-monitor/          # 監控服務
├── cursor-cloud-common/           # 公共模組
├── cursor-cloud-dependencies/     # 依賴管理
├── docker-compose/               # Docker編排文件
├── docs/                         # 文檔目錄
└── scripts/                      # 部署腳本
```

## 核心功能

### 1. 服務註冊與發現 (Nacos)
- 服務註冊與發現
- 配置中心
- 負載均衡
- 服務健康檢查

### 2. 分庫分表 (ShardingSphere)
- 水平分庫分表
- 讀寫分離
- 分佈式主鍵生成
- SQL路由

### 3. API網關 (Gateway)
- 路由轉發
- 認證授權
- 限流熔斷
- 請求日誌
- 跨域處理

### 4. 服務調用 (OpenFeign)
- 服務間調用
- 負載均衡
- 熔斷降級
- 請求重試

### 5. 分佈式事務 (Seata)
- AT模式事務
- TCC模式事務
- SAGA模式事務
- 事務協調

### 6. 熔斷限流 (Sentinel)
- 流量控制
- 熔斷降級
- 系統保護
- 實時監控

### 7. 對象存儲 (MinIO)
- 文件上傳下載
- 圖片處理
- 文件管理
- 訪問控制

## 業務流程

### 電商訂單流程
1. 用戶登錄 → 認證服務
2. 瀏覽商品 → 商品服務
3. 下單購買 → 訂單服務
4. 庫存檢查 → 商品服務
5. 支付處理 → 支付服務
6. 訂單確認 → 訂單服務
7. 庫存扣減 → 商品服務

### 文件上傳流程
1. 用戶上傳文件 → 網關
2. 文件驗證 → 存儲服務
3. 文件存儲 → MinIO
4. 元數據保存 → 數據庫
5. 返回文件URL

## 部署架構

### 集群配置
- **Nacos集群**: 3節點
- **MySQL集群**: 主從複製
- **Redis集群**: 哨兵模式
- **MinIO集群**: 分佈式存儲
- **Seata集群**: 3節點
- **Sentinel集群**: 控制台

### 高可用設計
- 服務多實例部署
- 數據庫主從切換
- 緩存集群備份
- 負載均衡
- 熔斷降級

## 快速開始

### 環境要求
- JDK 17+
- Maven 3.8+
- Docker & Docker Compose
- MySQL 8.0+
- Redis 7.0+

### 啟動步驟
1. 克隆項目
2. 配置數據庫
3. 啟動基礎服務
4. 啟動微服務
5. 訪問監控面板

詳細部署說明請參考 `docs/deployment.md`

## API文檔

- Swagger UI: http://localhost:8080/swagger-ui.html
- Nacos控制台: http://localhost:8848/nacos
- Sentinel控制台: http://localhost:8080/sentinel
- Seata控制台: http://localhost:8091

## 監控與日誌

- 應用監控: Spring Boot Admin
- 鏈路追蹤: Sleuth + Zipkin
- 日誌收集: ELK Stack
- 指標監控: Prometheus + Grafana

## 開發規範

- 代碼規範: Alibaba Java Coding Guidelines
- API設計: RESTful API
- 數據庫設計: 分庫分表策略
- 安全規範: OAuth2 + JWT
- 測試規範: 單元測試 + 集成測試

## 版本歷史

- v1.0.0: 基礎架構搭建
- v1.1.0: 業務功能完善
- v1.2.0: 性能優化
- v1.3.0: 安全加固

## 貢獻指南

請參考 `CONTRIBUTING.md` 了解如何參與項目開發。

## 許可證

MIT License 