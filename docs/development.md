# CursorCloud 開發指南

## 項目概述

CursorCloud 是一個基於 Spring Cloud Alibaba 的企業級微服務架構項目，提供完整的電商業務解決方案。

## 開發環境要求

### 基礎環境
- **JDK**: 17+
- **Maven**: 3.8+
- **IDE**: IntelliJ IDEA 或 Eclipse
- **Git**: 2.30+

### 基礎服務
- **MySQL**: 8.0+
- **Redis**: 7.0+
- **Nacos**: 2.3.0+
- **MinIO**: 8.5.2+

## 項目結構

```
CursorCloud/
├── cursor-cloud-gateway/          # API網關服務 (端口: 8080)
├── cursor-cloud-auth/             # 認證授權服務 (端口: 8082)
├── cursor-cloud-user/             # 用戶管理服務 (端口: 8081)
├── cursor-cloud-order/            # 訂單管理服務 (端口: 8084)
├── cursor-cloud-product/          # 商品管理服務 (端口: 8083)
            ├── cursor-cloud-payment/          # 支付服務 (端口: 8086)
            ├── cursor-cloud-storage/          # 文件存儲服務 (端口: 8085)
            ├── cursor-cloud-monitor/          # 監控服務 (端口: 8087)
            ├── cursor-cloud-common/           # 公共模組
├── cursor-cloud-dependencies/     # 依賴管理
├── docker-compose/               # Docker編排文件
├── docs/                         # 文檔目錄
└── scripts/                      # 部署腳本
```

## 快速開始

### 1. 克隆項目
```bash
git clone https://github.com/cursorcloud/cursor-cloud.git
cd cursor-cloud
```

### 2. 啟動基礎服務
```bash
# 使用 Docker Compose 啟動基礎服務
cd docker-compose
docker-compose up -d
cd ..
```

### 3. 編譯項目
```bash
mvn clean compile -DskipTests
```

### 4. 啟動微服務
```bash
# 使用啟動腳本
chmod +x scripts/start.sh
./scripts/start.sh
```

### 5. 驗證服務
- 網關服務: http://localhost:8080
- Nacos控制台: http://localhost:8848/nacos
- MinIO控制台: http://localhost:9001

## 開發規範

### 代碼規範
- 遵循 Alibaba Java Coding Guidelines
- 使用 Lombok 減少樣板代碼
- 統一使用 UTF-8 編碼

### 命名規範
- 類名: PascalCase (如: UserService)
- 方法名: camelCase (如: getUserById)
- 常量: UPPER_SNAKE_CASE (如: MAX_RETRY_COUNT)
- 包名: 全小寫 (如: com.cursorcloud.user)

### 註釋規範
- 類和方法必須有 JavaDoc 註釋
- 複雜邏輯必須有行內註釋
- 使用中文註釋

### 提交規範
```
feat: 新功能
fix: 修復bug
docs: 文檔更新
style: 代碼格式調整
refactor: 重構
test: 測試相關
chore: 構建過程或輔助工具的變動
```

## API 設計規範

### RESTful API
- GET: 查詢資源
- POST: 創建資源
- PUT: 更新資源
- DELETE: 刪除資源

### 響應格式
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 錯誤處理
```json
{
  "success": false,
  "code": 400,
  "message": "參數錯誤",
  "data": null
}
```

## 數據庫設計

### 命名規範
- 表名: 小寫，下劃線分隔 (如: user_info)
- 字段名: 小寫，下劃線分隔 (如: user_name)
- 主鍵: id
- 外鍵: 表名_id (如: user_id)

### 字段規範
- 必須字段: id, create_time, update_time, deleted
- 時間字段: 統一使用 DATETIME 類型
- 狀態字段: 使用 TINYINT 類型

## 微服務開發

### 服務註冊
```java
@SpringBootApplication
@EnableDiscoveryClient
public class UserApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
```

### 服務調用
```java
@FeignClient(name = "cursor-cloud-user")
public interface UserService {
    @GetMapping("/user/{userId}")
    Map<String, Object> getUserById(@PathVariable Long userId);
}
```

### 配置管理
```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: cursor-cloud
      config:
        server-addr: localhost:8848
        namespace: cursor-cloud
        file-extension: yml
```

## 測試規範

### 單元測試
- 使用 JUnit 5
- 測試覆蓋率 > 80%
- 每個 Service 方法都要有對應的測試

### 集成測試
- 使用 Spring Boot Test
- 測試數據庫操作
- 測試微服務調用

### 測試數據
- 使用測試數據庫
- 測試後清理數據
- 使用 @Transactional 回滾

## 部署規範

### 開發環境
- 使用 Docker Compose
- 本地數據庫
- 熱重載支持

### 測試環境
- 使用 Docker 容器
- 獨立數據庫
- 自動化部署

### 生產環境
- 使用 Kubernetes
- 集群部署
- 監控告警

## 監控告警

### 應用監控
- Spring Boot Admin
- 健康檢查端點
- 性能指標收集

### 日誌管理
- 統一日誌格式
- 日誌級別配置
- 日誌聚合分析

### 鏈路追蹤
- Sleuth + Zipkin
- 請求鏈路追蹤
- 性能分析

## 安全規範

### 認證授權
- JWT Token
- OAuth2 支持
- 角色權限控制

### 數據安全
- 敏感數據加密
- SQL 注入防護
- XSS 攻擊防護

### 接口安全
- 請求限流
- 熔斷降級
- 參數驗證

## 性能優化

### 數據庫優化
- 索引優化
- SQL 優化
- 連接池配置

### 緩存策略
- Redis 緩存
- 本地緩存
- 緩存更新策略

### 服務優化
- 異步處理
- 批量操作
- 資源池化

## 常見問題

### 1. 服務啟動失敗
- 檢查端口是否被佔用
- 檢查數據庫連接
- 檢查 Nacos 服務狀態

### 2. 服務調用失敗
- 檢查服務註冊狀態
- 檢查網絡連接
- 檢查服務配置

### 3. 數據庫連接失敗
- 檢查數據庫服務狀態
- 檢查連接配置
- 檢查防火牆設置

## 聯繫方式

- 項目地址: https://github.com/cursorcloud/cursor-cloud
- 問題反饋: https://github.com/cursorcloud/cursor-cloud/issues
- 文檔地址: https://cursorcloud.github.io/docs 