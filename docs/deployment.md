# CursorCloud 部署文檔

## 1. 環境準備

### 1.1 基礎環境要求

- **JDK**: 17+
- **Maven**: 3.8+
- **Docker**: 20.10+
- **Docker Compose**: 2.0+
- **Git**: 2.30+

### 1.2 系統要求

- **CPU**: 4核心以上
- **內存**: 8GB以上
- **磁盤**: 50GB以上可用空間
- **網絡**: 穩定的網絡連接

## 2. 基礎服務部署

### 2.1 Nacos集群部署

#### 2.1.1 創建Nacos配置文件

```yaml
# docker-compose-nacos.yml
version: '3.8'
services:
  nacos-1:
    image: nacos/nacos-server:v2.3.0
    container_name: nacos-1
    environment:
      - MODE=cluster
      - PREFER_HOST_MODE=hostname
      - SPRING_DATASOURCE_PLATFORM=mysql
      - MYSQL_SERVICE_HOST=mysql-master
      - MYSQL_SERVICE_DB_NAME=nacos_config
      - MYSQL_SERVICE_PORT=3306
      - MYSQL_SERVICE_USER=nacos
      - MYSQL_SERVICE_PASSWORD=nacos123
      - NACOS_AUTH_ENABLE=true
      - NACOS_AUTH_TOKEN=SecretKey012345678901234567890123456789012345678901234567890123456789
      - NACOS_AUTH_IDENTITY_KEY=serverIdentity
      - NACOS_AUTH_IDENTITY_VALUE=security
    ports:
      - "8848:8848"
      - "9848:9848"
    volumes:
      - ./nacos/logs:/home/nacos/logs
      - ./nacos/conf:/home/nacos/conf
    networks:
      - cursor-cloud-network

  nacos-2:
    image: nacos/nacos-server:v2.3.0
    container_name: nacos-2
    environment:
      - MODE=cluster
      - PREFER_HOST_MODE=hostname
      - SPRING_DATASOURCE_PLATFORM=mysql
      - MYSQL_SERVICE_HOST=mysql-master
      - MYSQL_SERVICE_DB_NAME=nacos_config
      - MYSQL_SERVICE_PORT=3306
      - MYSQL_SERVICE_USER=nacos
      - MYSQL_SERVICE_PASSWORD=nacos123
      - NACOS_AUTH_ENABLE=true
      - NACOS_AUTH_TOKEN=SecretKey012345678901234567890123456789012345678901234567890123456789
      - NACOS_AUTH_IDENTITY_KEY=serverIdentity
      - NACOS_AUTH_IDENTITY_VALUE=security
    ports:
      - "8849:8848"
      - "9849:9848"
    volumes:
      - ./nacos/logs:/home/nacos/logs
      - ./nacos/conf:/home/nacos/conf
    networks:
      - cursor-cloud-network

  nacos-3:
    image: nacos/nacos-server:v2.3.0
    container_name: nacos-3
    environment:
      - MODE=cluster
      - PREFER_HOST_MODE=hostname
      - SPRING_DATASOURCE_PLATFORM=mysql
      - MYSQL_SERVICE_HOST=mysql-master
      - MYSQL_SERVICE_DB_NAME=nacos_config
      - MYSQL_SERVICE_PORT=3306
      - MYSQL_SERVICE_USER=nacos
      - MYSQL_SERVICE_PASSWORD=nacos123
      - NACOS_AUTH_ENABLE=true
      - NACOS_AUTH_TOKEN=SecretKey012345678901234567890123456789012345678901234567890123456789
      - NACOS_AUTH_IDENTITY_KEY=serverIdentity
      - NACOS_AUTH_IDENTITY_VALUE=security
    ports:
      - "8850:8848"
      - "9850:9848"
    volumes:
      - ./nacos/logs:/home/nacos/logs
      - ./nacos/conf:/home/nacos/conf
    networks:
      - cursor-cloud-network

networks:
  cursor-cloud-network:
    driver: bridge
```

#### 2.1.2 啟動Nacos集群

```bash
docker-compose -f docker-compose-nacos.yml up -d
```

### 2.2 MySQL集群部署

#### 2.2.1 創建MySQL配置文件

```yaml
# docker-compose-mysql.yml
version: '3.8'
services:
  mysql-master:
    image: mysql:8.0.33
    container_name: mysql-master
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: cursor_cloud
      MYSQL_USER: cursor
      MYSQL_PASSWORD: cursor123
    ports:
      - "3306:3306"
    volumes:
      - ./mysql/master/data:/var/lib/mysql
      - ./mysql/master/conf:/etc/mysql/conf.d
      - ./mysql/master/logs:/var/log/mysql
    command: --default-authentication-plugin=mysql_native_password
    networks:
      - cursor-cloud-network

  mysql-slave-1:
    image: mysql:8.0.33
    container_name: mysql-slave-1
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: cursor_cloud
      MYSQL_USER: cursor
      MYSQL_PASSWORD: cursor123
    ports:
      - "3307:3306"
    volumes:
      - ./mysql/slave1/data:/var/lib/mysql
      - ./mysql/slave1/conf:/etc/mysql/conf.d
      - ./mysql/slave1/logs:/var/log/mysql
    command: --default-authentication-plugin=mysql_native_password
    networks:
      - cursor-cloud-network

  mysql-slave-2:
    image: mysql:8.0.33
    container_name: mysql-slave-2
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: cursor_cloud
      MYSQL_USER: cursor
      MYSQL_PASSWORD: cursor123
    ports:
      - "3308:3306"
    volumes:
      - ./mysql/slave2/data:/var/lib/mysql
      - ./mysql/slave2/conf:/etc/mysql/conf.d
      - ./mysql/slave2/logs:/var/log/mysql
    command: --default-authentication-plugin=mysql_native_password
    networks:
      - cursor-cloud-network

networks:
  cursor-cloud-network:
    driver: bridge
```

#### 2.2.2 啟動MySQL集群

```bash
docker-compose -f docker-compose-mysql.yml up -d
```

### 2.3 Redis集群部署

#### 2.3.1 創建Redis配置文件

```yaml
# docker-compose-redis.yml
version: '3.8'
services:
  redis-master:
    image: redis:7.0.12
    container_name: redis-master
    ports:
      - "6379:6379"
    volumes:
      - ./redis/master/data:/data
      - ./redis/master/conf/redis.conf:/usr/local/etc/redis/redis.conf
    command: redis-server /usr/local/etc/redis/redis.conf
    networks:
      - cursor-cloud-network

  redis-slave-1:
    image: redis:7.0.12
    container_name: redis-slave-1
    ports:
      - "6380:6379"
    volumes:
      - ./redis/slave1/data:/data
      - ./redis/slave1/conf/redis.conf:/usr/local/etc/redis/redis.conf
    command: redis-server /usr/local/etc/redis/redis.conf
    networks:
      - cursor-cloud-network

  redis-slave-2:
    image: redis:7.0.12
    container_name: redis-slave-2
    ports:
      - "6381:6379"
    volumes:
      - ./redis/slave2/data:/data
      - ./redis/slave2/conf/redis.conf:/usr/local/etc/redis/redis.conf
    command: redis-server /usr/local/etc/redis/redis.conf
    networks:
      - cursor-cloud-network

  redis-sentinel-1:
    image: redis:7.0.12
    container_name: redis-sentinel-1
    ports:
      - "26379:26379"
    volumes:
      - ./redis/sentinel1/conf/sentinel.conf:/usr/local/etc/redis/sentinel.conf
    command: redis-sentinel /usr/local/etc/redis/sentinel.conf
    networks:
      - cursor-cloud-network

  redis-sentinel-2:
    image: redis:7.0.12
    container_name: redis-sentinel-2
    ports:
      - "26380:26379"
    volumes:
      - ./redis/sentinel2/conf/sentinel.conf:/usr/local/etc/redis/sentinel.conf
    command: redis-sentinel /usr/local/etc/redis/sentinel.conf
    networks:
      - cursor-cloud-network

  redis-sentinel-3:
    image: redis:7.0.12
    container_name: redis-sentinel-3
    ports:
      - "26381:26379"
    volumes:
      - ./redis/sentinel3/conf/sentinel.conf:/usr/local/etc/redis/sentinel.conf
    command: redis-sentinel /usr/local/etc/redis/sentinel.conf
    networks:
      - cursor-cloud-network

networks:
  cursor-cloud-network:
    driver: bridge
```

#### 2.3.2 啟動Redis集群

```bash
docker-compose -f docker-compose-redis.yml up -d
```

### 2.4 MinIO集群部署

#### 2.4.1 創建MinIO配置文件

```yaml
# docker-compose-minio.yml
version: '3.8'
services:
  minio-1:
    image: minio/minio:8.5.2
    container_name: minio-1
    ports:
      - "9001:9000"
      - "9002:9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin123
    volumes:
      - ./minio/data1:/data
    command: server /data --console-address ":9001"
    networks:
      - cursor-cloud-network

  minio-2:
    image: minio/minio:8.5.2
    container_name: minio-2
    ports:
      - "9003:9000"
      - "9004:9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin123
    volumes:
      - ./minio/data2:/data
    command: server /data --console-address ":9001"
    networks:
      - cursor-cloud-network

  minio-3:
    image: minio/minio:8.5.2
    container_name: minio-3
    ports:
      - "9005:9000"
      - "9006:9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin123
    volumes:
      - ./minio/data3:/data
    command: server /data --console-address ":9001"
    networks:
      - cursor-cloud-network

  minio-4:
    image: minio/minio:8.5.2
    container_name: minio-4
    ports:
      - "9007:9000"
      - "9008:9001"
    environment:
      MINIO_ROOT_USER: minioadmin
      MINIO_ROOT_PASSWORD: minioadmin123
    volumes:
      - ./minio/data4:/data
    command: server /data --console-address ":9001"
    networks:
      - cursor-cloud-network

networks:
  cursor-cloud-network:
    driver: bridge
```

#### 2.4.2 啟動MinIO集群

```bash
docker-compose -f docker-compose-minio.yml up -d
```

### 2.5 Seata集群部署

#### 2.5.1 創建Seata配置文件

```yaml
# docker-compose-seata.yml
version: '3.8'
services:
  seata-server-1:
    image: seataio/seata-server:1.7.0
    container_name: seata-server-1
    ports:
      - "8091:8091"
    environment:
      - SEATA_CONFIG_NAME=file:/seata-config/registry
      - SEATA_CONFIG_NACOS_NAMESPACE=cursor-cloud
      - SEATA_CONFIG_NACOS_SERVER_ADDR=nacos-1:8848
      - SEATA_CONFIG_NACOS_GROUP=SEATA_GROUP
      - SEATA_CONFIG_NACOS_USERNAME=nacos
      - SEATA_CONFIG_NACOS_PASSWORD=nacos
    volumes:
      - ./seata/config:/seata-config
    networks:
      - cursor-cloud-network

  seata-server-2:
    image: seataio/seata-server:1.7.0
    container_name: seata-server-2
    ports:
      - "8092:8091"
    environment:
      - SEATA_CONFIG_NAME=file:/seata-config/registry
      - SEATA_CONFIG_NACOS_NAMESPACE=cursor-cloud
      - SEATA_CONFIG_NACOS_SERVER_ADDR=nacos-2:8848
      - SEATA_CONFIG_NACOS_GROUP=SEATA_GROUP
      - SEATA_CONFIG_NACOS_USERNAME=nacos
      - SEATA_CONFIG_NACOS_PASSWORD=nacos
    volumes:
      - ./seata/config:/seata-config
    networks:
      - cursor-cloud-network

  seata-server-3:
    image: seataio/seata-server:1.7.0
    container_name: seata-server-3
    ports:
      - "8093:8091"
    environment:
      - SEATA_CONFIG_NAME=file:/seata-config/registry
      - SEATA_CONFIG_NACOS_NAMESPACE=cursor-cloud
      - SEATA_CONFIG_NACOS_SERVER_ADDR=nacos-3:8848
      - SEATA_CONFIG_NACOS_GROUP=SEATA_GROUP
      - SEATA_CONFIG_NACOS_USERNAME=nacos
      - SEATA_CONFIG_NACOS_PASSWORD=nacos
    volumes:
      - ./seata/config:/seata-config
    networks:
      - cursor-cloud-network

networks:
  cursor-cloud-network:
    driver: bridge
```

#### 2.5.2 啟動Seata集群

```bash
docker-compose -f docker-compose-seata.yml up -d
```

## 3. 數據庫初始化

### 3.1 創建數據庫腳本

```sql
-- 創建數據庫
CREATE DATABASE IF NOT EXISTS cursor_cloud DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 創建用戶表
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `username` varchar(50) NOT NULL COMMENT '用戶名',
  `password` varchar(100) NOT NULL COMMENT '密碼',
  `email` varchar(100) DEFAULT NULL COMMENT '郵箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手機號',
  `status` tinyint DEFAULT '1' COMMENT '狀態：0-禁用，1-啟用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用戶表';

-- 創建商品表
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `name` varchar(100) NOT NULL COMMENT '商品名稱',
  `description` text COMMENT '商品描述',
  `price` decimal(10,2) NOT NULL COMMENT '商品價格',
  `stock` int NOT NULL DEFAULT '0' COMMENT '庫存數量',
  `category_id` bigint DEFAULT NULL COMMENT '分類ID',
  `status` tinyint DEFAULT '1' COMMENT '狀態：0-下架，1-上架',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 創建訂單表
CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `order_no` varchar(50) NOT NULL COMMENT '訂單號',
  `user_id` bigint NOT NULL COMMENT '用戶ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '訂單總金額',
  `status` tinyint DEFAULT '0' COMMENT '訂單狀態：0-待支付，1-已支付，2-已發貨，3-已完成，4-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='訂單表';

-- 創建訂單詳情表
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `order_id` bigint NOT NULL COMMENT '訂單ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) NOT NULL COMMENT '商品名稱',
  `product_price` decimal(10,2) NOT NULL COMMENT '商品單價',
  `quantity` int NOT NULL COMMENT '購買數量',
  `total_amount` decimal(10,2) NOT NULL COMMENT '小計金額',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='訂單詳情表';

-- 創建支付記錄表
CREATE TABLE `payment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `payment_no` varchar(50) NOT NULL COMMENT '支付單號',
  `order_id` bigint NOT NULL COMMENT '訂單ID',
  `user_id` bigint NOT NULL COMMENT '用戶ID',
  `amount` decimal(10,2) NOT NULL COMMENT '支付金額',
  `payment_method` varchar(20) NOT NULL COMMENT '支付方式',
  `status` tinyint DEFAULT '0' COMMENT '支付狀態：0-待支付，1-支付成功，2-支付失敗',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付記錄表';

-- 創建文件記錄表
CREATE TABLE `file_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主鍵ID',
  `file_name` varchar(200) NOT NULL COMMENT '文件名',
  `file_path` varchar(500) NOT NULL COMMENT '文件路徑',
  `file_size` bigint NOT NULL COMMENT '文件大小',
  `file_type` varchar(50) NOT NULL COMMENT '文件類型',
  `bucket_name` varchar(100) NOT NULL COMMENT '存儲桶名稱',
  `object_name` varchar(500) NOT NULL COMMENT '對象名稱',
  `user_id` bigint DEFAULT NULL COMMENT '上傳用戶ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_file_type` (`file_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件信息表';
```

### 3.2 執行數據庫腳本

```bash
# 連接到MySQL主庫
mysql -h localhost -P 3306 -u root -p cursor_cloud < init.sql
```

## 4. 微服務部署

### 4.1 編譯項目

```bash
# 進入項目目錄
cd G:\2025Project\ProjectCode\CursorCloud

# 編譯整個項目
mvn clean package -DskipTests
```

### 4.2 啟動順序

1. **基礎服務**
   - Nacos集群
   - MySQL集群
   - Redis集群
   - MinIO集群
   - Seata集群

2. **微服務**
   - 網關服務 (cursor-cloud-gateway)
   - 認證服務 (cursor-cloud-auth)
   - 用戶服務 (cursor-cloud-user)
   - 商品服務 (cursor-cloud-product)
   - 訂單服務 (cursor-cloud-order)
   - 支付服務 (cursor-cloud-payment)
   - 存儲服務 (cursor-cloud-storage)
   - 監控服務 (cursor-cloud-monitor)

### 4.3 啟動腳本

```bash
# 啟動網關服務
java -jar cursor-cloud-gateway/target/cursor-cloud-gateway-1.0.0.jar

# 啟動認證服務
java -jar cursor-cloud-auth/target/cursor-cloud-auth-1.0.0.jar

# 啟動用戶服務
java -jar cursor-cloud-user/target/cursor-cloud-user-1.0.0.jar

# 啟動商品服務
java -jar cursor-cloud-product/target/cursor-cloud-product-1.0.0.jar

# 啟動訂單服務
java -jar cursor-cloud-order/target/cursor-cloud-order-1.0.0.jar

# 啟動支付服務
java -jar cursor-cloud-payment/target/cursor-cloud-payment-1.0.0.jar

# 啟動存儲服務
java -jar cursor-cloud-storage/target/cursor-cloud-storage-1.0.0.jar

# 啟動監控服務
java -jar cursor-cloud-monitor/target/cursor-cloud-monitor-1.0.0.jar
```

## 5. 驗證部署

### 5.1 服務健康檢查

```bash
# 檢查Nacos服務
curl http://localhost:8848/nacos/v1/ns/operator/metrics

# 檢查MySQL服務
mysql -h localhost -P 3306 -u root -p -e "SELECT 1"

# 檢查Redis服務
redis-cli -h localhost -p 6379 ping

# 檢查MinIO服務
curl http://localhost:9001/minio/health/live
```

### 5.2 微服務健康檢查

```bash
# 檢查網關服務
curl http://localhost:8080/actuator/health

# 檢查認證服務
curl http://localhost:8081/actuator/health

# 檢查用戶服務
curl http://localhost:8082/actuator/health

# 檢查商品服務
curl http://localhost:8083/actuator/health

# 檢查訂單服務
curl http://localhost:8084/actuator/health

# 檢查支付服務
curl http://localhost:8085/actuator/health

# 檢查存儲服務
curl http://localhost:8086/actuator/health

# 檢查監控服務
curl http://localhost:8087/actuator/health
```

## 6. 監控和日誌

### 6.1 監控面板

- **Nacos控制台**: http://localhost:8848/nacos (用戶名/密碼: nacos/nacos)
- **Sentinel控制台**: http://localhost:8080/sentinel
- **Seata控制台**: http://localhost:8091
- **MinIO控制台**: http://localhost:9001 (用戶名/密碼: minioadmin/minioadmin123)

### 6.2 日誌收集

```bash
# 查看網關日誌
tail -f logs/cursor-cloud-gateway.log

# 查看認證服務日誌
tail -f logs/cursor-cloud-auth.log

# 查看用戶服務日誌
tail -f logs/cursor-cloud-user.log

# 查看商品服務日誌
tail -f logs/cursor-cloud-product.log

# 查看訂單服務日誌
tail -f logs/cursor-cloud-order.log

# 查看支付服務日誌
tail -f logs/cursor-cloud-payment.log

# 查看存儲服務日誌
tail -f logs/cursor-cloud-storage.log

# 查看監控服務日誌
tail -f logs/cursor-cloud-monitor.log
```

## 7. 故障排查

### 7.1 常見問題

1. **服務註冊失敗**
   - 檢查Nacos服務是否正常運行
   - 檢查網絡連接
   - 檢查配置文件中的Nacos地址

2. **數據庫連接失敗**
   - 檢查MySQL服務是否正常運行
   - 檢查數據庫連接配置
   - 檢查數據庫用戶權限

3. **Redis連接失敗**
   - 檢查Redis服務是否正常運行
   - 檢查Redis連接配置
   - 檢查Redis密碼配置

4. **文件上傳失敗**
   - 檢查MinIO服務是否正常運行
   - 檢查MinIO連接配置
   - 檢查存儲桶權限

### 7.2 性能調優

1. **JVM調優**
   ```bash
   # 設置JVM參數
   -Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200
   ```

2. **數據庫調優**
   ```sql
   -- 設置連接池參數
   SET GLOBAL max_connections = 1000;
   SET GLOBAL innodb_buffer_pool_size = 1073741824;
   ```

3. **Redis調優**
   ```bash
   # 設置Redis內存
   maxmemory 2gb
   maxmemory-policy allkeys-lru
   ```

## 8. 備份和恢復

### 8.1 數據備份

```bash
# 備份MySQL數據
mysqldump -h localhost -P 3306 -u root -p cursor_cloud > backup.sql

# 備份Redis數據
redis-cli -h localhost -p 6379 BGSAVE

# 備份MinIO數據
mc mirror minio/cursor-cloud backup/
```

### 8.2 數據恢復

```bash
# 恢復MySQL數據
mysql -h localhost -P 3306 -u root -p cursor_cloud < backup.sql

# 恢復MinIO數據
mc mirror backup/ minio/cursor-cloud
```

## 9. 安全配置

### 9.1 防火牆配置

```bash
# 開放必要端口
firewall-cmd --permanent --add-port=8080/tcp
firewall-cmd --permanent --add-port=8848/tcp
firewall-cmd --permanent --add-port=3306/tcp
firewall-cmd --permanent --add-port=6379/tcp
firewall-cmd --reload
```

### 9.2 SSL證書配置

```yaml
# 配置SSL證書
server:
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: password
    key-store-type: PKCS12
    key-alias: tomcat
  port: 8443
```

## 10. 擴展部署

### 10.1 水平擴展

```bash
# 啟動多個服務實例
java -jar cursor-cloud-user-1.0.0.jar --server.port=8082
java -jar cursor-cloud-user-1.0.0.jar --server.port=8083
java -jar cursor-cloud-user-1.0.0.jar --server.port=8084
```

### 10.2 負載均衡

```yaml
# 配置Nginx負載均衡
upstream cursor_cloud {
    server localhost:8080 weight=1;
    server localhost:8081 weight=1;
    server localhost:8082 weight=1;
}

server {
    listen 80;
    server_name localhost;
    
    location / {
        proxy_pass http://cursor_cloud;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 11. 總結

本部署文檔詳細說明了CursorCloud微服務項目的完整部署流程，包括：

1. **環境準備**: 確保所有必要的軟件和硬件環境
2. **基礎服務部署**: Nacos、MySQL、Redis、MinIO、Seata等集群部署
3. **數據庫初始化**: 創建必要的數據庫和表結構
4. **微服務部署**: 按順序啟動各個微服務
5. **驗證部署**: 檢查所有服務的健康狀態
6. **監控和日誌**: 配置監控面板和日誌收集
7. **故障排查**: 解決常見的部署問題
8. **性能調優**: 優化系統性能
9. **備份恢復**: 數據備份和恢復策略
10. **安全配置**: 安全相關的配置
11. **擴展部署**: 水平擴展和負載均衡

按照本文檔的步驟，可以成功部署一個完整的微服務架構系統。 