@echo off
echo ========================================
echo CursorCloud 微服務啟動腳本
echo ========================================

echo.
echo 1. 啟動基礎服務...
echo.

echo 啟動 Nacos 集群...
cd /d G:\2025Project\ProjectCode\CursorCloud\docker-compose
docker-compose -f docker-compose-nacos.yml up -d

echo 啟動 MySQL 集群...
docker-compose -f docker-compose-mysql.yml up -d

echo 啟動 Redis 集群...
docker-compose -f docker-compose-redis.yml up -d

echo 啟動 MinIO 集群...
docker-compose -f docker-compose-minio.yml up -d

echo 啟動 Seata 集群...
docker-compose -f docker-compose-seata.yml up -d

echo.
echo 等待基礎服務啟動完成...
timeout /t 30 /nobreak > nul

echo.
echo 2. 編譯項目...
echo.

cd /d G:\2025Project\ProjectCode\CursorCloud
call mvn clean package -DskipTests

echo.
echo 3. 啟動微服務...
echo.

echo 啟動網關服務...
start "Gateway Service" cmd /k "java -jar cursor-cloud-gateway\target\cursor-cloud-gateway-1.0.0.jar"

echo 等待網關服務啟動...
timeout /t 10 /nobreak > nul

echo 啟動認證服務...
start "Auth Service" cmd /k "java -jar cursor-cloud-auth\target\cursor-cloud-auth-1.0.0.jar"

echo 啟動用戶服務...
start "User Service" cmd /k "java -jar cursor-cloud-user\target\cursor-cloud-user-1.0.0.jar"

echo 啟動商品服務...
start "Product Service" cmd /k "java -jar cursor-cloud-product\target\cursor-cloud-product-1.0.0.jar"

echo 啟動訂單服務...
start "Order Service" cmd /k "java -jar cursor-cloud-order\target\cursor-cloud-order-1.0.0.jar"

echo 啟動支付服務...
start "Payment Service" cmd /k "java -jar cursor-cloud-payment\target\cursor-cloud-payment-1.0.0.jar"

echo 啟動存儲服務...
start "Storage Service" cmd /k "java -jar cursor-cloud-storage\target\cursor-cloud-storage-1.0.0.jar"

echo 啟動監控服務...
start "Monitor Service" cmd /k "java -jar cursor-cloud-monitor\target\cursor-cloud-monitor-1.0.0.jar"

echo.
echo ========================================
echo 所有服務啟動完成！
echo ========================================
echo.
echo 服務訪問地址：
echo - 網關服務: http://localhost:8080
echo - 認證服務: http://localhost:8081
echo - 用戶服務: http://localhost:8082
echo - 商品服務: http://localhost:8083
echo - 訂單服務: http://localhost:8084
echo - 支付服務: http://localhost:8085
echo - 存儲服務: http://localhost:8086
echo - 監控服務: http://localhost:8087
echo.
echo 管理控制台：
echo - Nacos控制台: http://localhost:8848/nacos (用戶名/密碼: nacos/nacos)
echo - Sentinel控制台: http://localhost:8080/sentinel
echo - Seata控制台: http://localhost:8091
echo - MinIO控制台: http://localhost:9001 (用戶名/密碼: minioadmin/minioadmin123)
echo.
echo API文檔：
echo - Swagger UI: http://localhost:8080/swagger-ui.html
echo - Knife4j: http://localhost:8080/doc.html
echo.
pause 