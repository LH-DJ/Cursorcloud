# CursorCloud 微服務項目啟動指南

## 目錄
- [項目概述](#項目概述)
- [啟動流程](#啟動流程)
- [服務說明](#服務說明)
- [環境要求](#環境要求)
- [詳細步驟](#詳細步驟)
- [故障排除](#故障排除)

## 項目概述

CursorCloud 是一個基於 Spring Cloud Alibaba 的企業級微服務架構項目，包含以下核心組件：

### 基礎設施服務（必須啟動）
- **Nacos**: 服務註冊與配置中心
- **MySQL**: 主數據庫
- **Redis**: 緩存服務
- **MinIO**: 對象存儲服務
- **Seata**: 分佈式事務管理
- **Sentinel**: 熔斷限流控制台

### 微服務應用（可選啟動）
- **cursor-cloud-gateway**: API網關服務
- **cursor-cloud-auth**: 認證授權服務
- **cursor-cloud-user**: 用戶管理服務
- **cursor-cloud-product**: 商品管理服務
- **cursor-cloud-order**: 訂單管理服務
- **cursor-cloud-payment**: 支付服務
- **cursor-cloud-storage**: 文件存儲服務
- **cursor-cloud-monitor**: 監控服務

## 啟動流程

### 1. 基礎設施服務啟動順序
```
1. MySQL (數據庫)
2. Redis (緩存)
3. Nacos (服務註冊與配置中心)
4. MinIO (對象存儲)
5. Seata (分佈式事務)
6. Sentinel (熔斷限流)
```

### 2. 微服務應用啟動順序
```
1. cursor-cloud-gateway (API網關)
2. cursor-cloud-auth (認證服務)
3. cursor-cloud-user (用戶服務)
4. cursor-cloud-product (商品服務)
5. cursor-cloud-order (訂單服務)
6. cursor-cloud-payment (支付服務)
7. cursor-cloud-storage (存儲服務)
8. cursor-cloud-monitor (監控服務)
```

## 服務說明

### 必須啟動的服務

#### 1. 基礎設施服務
| 服務名稱 | 端口 | 說明 | 啟動方式 |
|---------|------|------|----------|
| MySQL | 3306 | 主數據庫 | Docker Compose |
| Redis | 6379 | 緩存服務 | Docker Compose |
| Nacos | 8848 | 服務註冊與配置中心 | Docker Compose |
| MinIO | 9000/9001 | 對象存儲服務 | Docker Compose |
| Seata | 8091 | 分佈式事務管理 | Docker Compose |
| Sentinel | 8080 | 熔斷限流控制台 | Docker Compose |

#### 2. 核心微服務
| 服務名稱 | 端口 | 說明 | 啟動方式 |
|---------|------|------|----------|
| cursor-cloud-gateway | 8080 | API網關服務 | Java 應用 |
| cursor-cloud-auth | 8081 | 認證授權服務 | Java 應用 |

### 可選啟動的服務

#### 業務微服務
| 服務名稱 | 端口 | 說明 | 啟動方式 |
|---------|------|------|----------|
| cursor-cloud-user | 8082 | 用戶管理服務 | Java 應用 |
| cursor-cloud-product | 8083 | 商品管理服務 | Java 應用 |
| cursor-cloud-order | 8084 | 訂單管理服務 | Java 應用 |
| cursor-cloud-payment | 8085 | 支付服務 | Java 應用 |
| cursor-cloud-storage | 8086 | 文件存儲服務 | Java 應用 |
| cursor-cloud-monitor | 8087 | 監控服務 | Java 應用 |

## 環境要求

### 系統要求
- **操作系統**: Windows 10/11, Linux, macOS
- **Java**: JDK 17+
- **Maven**: 3.8+
- **Docker**: 20.10+
- **Docker Compose**: 2.0+

### 硬件要求
- **CPU**: 4核心以上
- **內存**: 8GB以上
- **硬盤**: 20GB可用空間

### 網絡要求
- 端口 3306, 6379, 8848, 9000, 9001, 8091, 8080-8087 可用

## 詳細步驟

### 步驟 1: 環境準備

1. **安裝 Docker 和 Docker Compose**
   ```bash
   # 檢查 Docker 版本
   docker --version
   docker-compose --version
   ```

2. **安裝 Java 17**
   ```bash
   # 檢查 Java 版本
   java -version
   ```

3. **安裝 Maven**
   ```bash
   # 檢查 Maven 版本
   mvn --version
   ```

### 步驟 2: 啟動基礎設施服務

1. **進入 docker-compose 目錄**
   ```bash
   cd docker-compose
   ```

2. **啟動所有基礎服務**
   ```bash
   # 使用完整配置啟動
   docker-compose up -d
   
   # 或者分步啟動
   docker-compose -f docker-compose-mysql.yml up -d
   docker-compose -f docker-compose-redis.yml up -d
   docker-compose -f docker-compose-nacos.yml up -d
   docker-compose -f docker-compose-minio.yml up -d
   docker-compose -f docker-compose-seata.yml up -d
   ```

3. **檢查服務狀態**
   ```bash
   docker-compose ps
   ```

### 步驟 3: 編譯項目

1. **進入項目根目錄**
   ```bash
   cd ..
   ```

2. **編譯項目**
   ```bash
   # 清理並編譯
   mvn clean compile
   
   # 打包（跳過測試）
   mvn clean package -DskipTests
   ```

### 步驟 4: 啟動微服務

#### 方式一：使用啟動腳本（推薦）

1. **Windows 用戶**
   ```bash
   # 運行啟動腳本
   scripts\start-all.bat
   ```

2. **Linux/macOS 用戶**
   ```bash
   # 運行啟動腳本
   ./scripts/start.sh
   ```

#### 方式二：手動啟動

1. **啟動網關服務**
   ```bash
   java -jar cursor-cloud-gateway/target/cursor-cloud-gateway-1.0.0.jar
   ```

2. **啟動認證服務**
   ```bash
   java -jar cursor-cloud-auth/target/cursor-cloud-auth-1.0.0.jar
   ```

3. **啟動其他服務**
   ```bash
   # 用戶服務
   java -jar cursor-cloud-user/target/cursor-cloud-user-1.0.0.jar
   
   # 商品服務
   java -jar cursor-cloud-product/target/cursor-cloud-product-1.0.0.jar
   
   # 訂單服務
   java -jar cursor-cloud-order/target/cursor-cloud-order-1.0.0.jar
   
   # 支付服務
   java -jar cursor-cloud-payment/target/cursor-cloud-payment-1.0.0.jar
   
   # 存儲服務
   java -jar cursor-cloud-storage/target/cursor-cloud-storage-1.0.0.jar
   
   # 監控服務
   java -jar cursor-cloud-monitor/target/cursor-cloud-monitor-1.0.0.jar
   ```

### 步驟 5: 驗證服務

1. **檢查服務註冊**
   - 訪問 Nacos 控制台: http://localhost:8848/nacos
   - 用戶名/密碼: nacos/nacos

2. **檢查 API 文檔**
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Knife4j: http://localhost:8080/doc.html

3. **檢查監控面板**
   - Sentinel 控制台: http://localhost:8080/sentinel
   - Seata 控制台: http://localhost:8091
   - MinIO 控制台: http://localhost:9001 (minioadmin/minioadmin)

## 服務訪問地址

### 微服務 API
| 服務 | 地址 | 說明 |
|------|------|------|
| 網關服務 | http://localhost:8080 | API 統一入口 |
| 認證服務 | http://localhost:8081 | 認證授權 |
| 用戶服務 | http://localhost:8082 | 用戶管理 |
| 商品服務 | http://localhost:8083 | 商品管理 |
| 訂單服務 | http://localhost:8084 | 訂單管理 |
| 支付服務 | http://localhost:8085 | 支付處理 |
| 存儲服務 | http://localhost:8086 | 文件存儲 |
| 監控服務 | http://localhost:8087 | 系統監控 |

### 管理控制台
| 服務 | 地址 | 用戶名/密碼 |
|------|------|-------------|
| Nacos 控制台 | http://localhost:8848/nacos | nacos/nacos |
| Sentinel 控制台 | http://localhost:8080/sentinel | - |
| Seata 控制台 | http://localhost:8091 | - |
| MinIO 控制台 | http://localhost:9001 | minioadmin/minioadmin |

## 故障排除

### 常見問題

#### 1. 端口衝突
**問題**: 服務啟動失敗，提示端口被佔用
**解決方案**:
```bash
# 查看端口佔用
netstat -ano | findstr :8080

# 殺死進程
taskkill /PID <進程ID> /F
```

#### 2. 數據庫連接失敗
**問題**: 微服務無法連接 MySQL
**解決方案**:
```bash
# 檢查 MySQL 容器狀態
docker ps | grep mysql

# 重啟 MySQL 容器
docker-compose restart mysql
```

#### 3. Nacos 服務註冊失敗
**問題**: 微服務無法註冊到 Nacos
**解決方案**:
```bash
# 檢查 Nacos 容器狀態
docker ps | grep nacos

# 查看 Nacos 日誌
docker logs cursor-cloud-nacos
```

#### 4. 內存不足
**問題**: Java 應用啟動失敗
**解決方案**:
```bash
# 調整 JVM 內存參數
java -Xms512m -Xmx1024m -jar cursor-cloud-gateway/target/cursor-cloud-gateway-1.0.0.jar
```

### 日誌查看

#### Docker 容器日誌
```bash
# 查看 Nacos 日誌
docker logs cursor-cloud-nacos

# 查看 MySQL 日誌
docker logs cursor-cloud-mysql

# 查看 Redis 日誌
docker logs cursor-cloud-redis
```

#### 應用日誌
```bash
# 查看應用日誌（默認在控制台輸出）
# 或者查看 target/logs 目錄
```

### 停止服務

#### 停止微服務
```bash
# Windows
taskkill /F /IM java.exe

# Linux/macOS
pkill -f java
```

#### 停止基礎服務
```bash
cd docker-compose
docker-compose down
```

## 開發模式啟動

### 單個服務開發
```bash
# 只啟動必要的基礎服務
docker-compose -f docker-compose-mysql.yml up -d
docker-compose -f docker-compose-redis.yml up -d
docker-compose -f docker-compose-nacos.yml up -d

# 在 IDE 中啟動單個微服務進行開發
```

### 熱重載開發
```bash
# 使用 Maven 的 spring-boot:run 插件
mvn spring-boot:run -pl cursor-cloud-gateway
```

## 生產環境部署

### 環境變量配置
```bash
# 設置生產環境變量
export SPRING_PROFILES_ACTIVE=prod
export NACOS_SERVER_ADDR=prod-nacos:8848
export MYSQL_HOST=prod-mysql
export REDIS_HOST=prod-redis
```

### 集群部署
```bash
# 使用 Docker Swarm 或 Kubernetes 進行集群部署
# 詳細說明請參考 docs/deployment.md
```

## 總結

CursorCloud 微服務項目的啟動流程分為兩個階段：

1. **基礎設施服務啟動**：必須先啟動 MySQL、Redis、Nacos 等基礎服務
2. **微服務應用啟動**：可以根據需要選擇性啟動業務服務

**最小啟動配置**：
- 基礎服務：MySQL + Redis + Nacos
- 微服務：Gateway + Auth

**完整啟動配置**：
- 所有基礎服務
- 所有微服務

建議使用提供的啟動腳本進行一鍵啟動，可以大大簡化啟動流程。 