#!/bin/bash

# CursorCloud 微服務停止腳本
# 作者: cursorcloud
# 版本: 1.0.0

echo "=========================================="
echo "CursorCloud 微服務停止腳本"
echo "=========================================="

# 停止微服務
echo "停止微服務..."

# 查找並停止 Java 進程
PIDS=$(ps aux | grep "cursor-cloud" | grep -v grep | awk '{print $2}')

if [ -n "$PIDS" ]; then
    echo "找到以下微服務進程:"
    ps aux | grep "cursor-cloud" | grep -v grep
    
    echo "正在停止微服務進程..."
    echo $PIDS | xargs kill -15
    
    # 等待進程停止
    sleep 5
    
    # 檢查是否還有進程在運行
    REMAINING_PIDS=$(ps aux | grep "cursor-cloud" | grep -v grep | awk '{print $2}')
    if [ -n "$REMAINING_PIDS" ]; then
        echo "強制停止剩餘進程..."
        echo $REMAINING_PIDS | xargs kill -9
    fi
    
    echo "微服務已停止"
else
    echo "未找到運行中的微服務進程"
fi

# 停止 Docker Compose 服務
if command -v docker-compose &> /dev/null; then
    echo "停止 Docker Compose 服務..."
    cd docker-compose
    docker-compose down
    cd ..
    echo "Docker Compose 服務已停止"
fi

echo "=========================================="
echo "所有服務已停止！"
echo "==========================================" 