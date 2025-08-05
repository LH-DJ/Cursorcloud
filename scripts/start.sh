#!/bin/bash

# CursorCloud 微服務啟動腳本
# 作者: cursorcloud
# 版本: 1.0.0

echo "=========================================="
echo "CursorCloud 微服務啟動腳本"
echo "=========================================="

# 檢查 Java 環境
if ! command -v java &> /dev/null; then
    echo "錯誤: 未找到 Java 環境，請先安裝 JDK 17+"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "錯誤: Java 版本過低，需要 JDK 17+，當前版本: $JAVA_VERSION"
    exit 1
fi

echo "Java 版本檢查通過: $(java -version 2>&1 | head -n 1)"

# 檢查 Maven 環境
if ! command -v mvn &> /dev/null; then
    echo "錯誤: 未找到 Maven 環境，請先安裝 Maven 3.8+"
    exit 1
fi

echo "Maven 版本: $(mvn -version | head -n 1)"

# 檢查 Docker 環境
if ! command -v docker &> /dev/null; then
    echo "警告: 未找到 Docker 環境，將跳過容器化部署"
    DOCKER_AVAILABLE=false
else
    echo "Docker 版本: $(docker --version)"
    DOCKER_AVAILABLE=true
fi

# 檢查 Docker Compose 環境
if ! command -v docker-compose &> /dev/null; then
    echo "警告: 未找到 Docker Compose 環境"
    DOCKER_COMPOSE_AVAILABLE=false
else
    echo "Docker Compose 版本: $(docker-compose --version)"
    DOCKER_COMPOSE_AVAILABLE=true
fi

# 啟動基礎服務
echo "=========================================="
echo "啟動基礎服務..."
echo "=========================================="

if [ "$DOCKER_COMPOSE_AVAILABLE" = true ]; then
    echo "使用 Docker Compose 啟動基礎服務..."
    cd docker-compose
    docker-compose up -d
    cd ..
else
    echo "請手動啟動以下基礎服務:"
    echo "1. Nacos (端口: 8848)"
    echo "2. MySQL (端口: 3306)"
    echo "3. Redis (端口: 6379)"
    echo "4. MinIO (端口: 9000)"
fi

# 等待基礎服務啟動
echo "等待基礎服務啟動..."
sleep 30

# 編譯項目
echo "=========================================="
echo "編譯項目..."
echo "=========================================="

mvn clean compile -DskipTests

if [ $? -ne 0 ]; then
    echo "編譯失敗，請檢查錯誤信息"
    exit 1
fi

echo "編譯成功！"

# 啟動微服務
echo "=========================================="
echo "啟動微服務..."
echo "=========================================="

            # 啟動順序：依賴服務 -> 業務服務 -> 網關
            services=(
                "cursor-cloud-dependencies"
                "cursor-cloud-common"
                "cursor-cloud-user"
                "cursor-cloud-auth"
                "cursor-cloud-product"
                "cursor-cloud-order"
                "cursor-cloud-payment"
                "cursor-cloud-storage"
                "cursor-cloud-monitor"
                "cursor-cloud-gateway"
            )

for service in "${services[@]}"; do
    echo "啟動服務: $service"
    cd "$service"
    
    # 檢查是否存在啟動類
    if [ -f "src/main/java/com/cursorcloud/${service#cursor-cloud-}/"*"Application.java" ]; then
        echo "啟動 $service..."
        mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m -Xms256m" &
        sleep 10
    else
        echo "跳過 $service (無啟動類)"
    fi
    
    cd ..
done

echo "=========================================="
echo "所有服務啟動完成！"
echo "=========================================="
            echo "服務訪問地址:"
            echo "- 網關服務: http://localhost:8080"
            echo "- 用戶服務: http://localhost:8081"
            echo "- 認證服務: http://localhost:8082"
            echo "- 商品服務: http://localhost:8083"
            echo "- 訂單服務: http://localhost:8084"
            echo "- 存儲服務: http://localhost:8085"
            echo "- 監控服務: http://localhost:8087"
            echo "- Nacos控制台: http://localhost:8848/nacos"
            echo "- MinIO控制台: http://localhost:9000"
echo "=========================================="

# 等待用戶輸入
echo "按 Ctrl+C 停止所有服務"
wait 