@echo off
echo ========================================
echo CursorCloud 微服務停止腳本
echo ========================================

echo.
echo 1. 停止微服務...
echo.

echo 停止監控服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Monitor Service*" 2>nul

echo 停止存儲服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Storage Service*" 2>nul

echo 停止支付服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Payment Service*" 2>nul

echo 停止訂單服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Order Service*" 2>nul

echo 停止商品服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Product Service*" 2>nul

echo 停止用戶服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq User Service*" 2>nul

echo 停止認證服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Auth Service*" 2>nul

echo 停止網關服務...
taskkill /f /im java.exe /fi "WINDOWTITLE eq Gateway Service*" 2>nul

echo.
echo 2. 停止基礎服務...
echo.

cd /d G:\2025Project\ProjectCode\CursorCloud\docker-compose

echo 停止 Seata 集群...
docker-compose -f docker-compose-seata.yml down

echo 停止 MinIO 集群...
docker-compose -f docker-compose-minio.yml down

echo 停止 Redis 集群...
docker-compose -f docker-compose-redis.yml down

echo 停止 MySQL 集群...
docker-compose -f docker-compose-mysql.yml down

echo 停止 Nacos 集群...
docker-compose -f docker-compose-nacos.yml down

echo.
echo ========================================
echo 所有服務已停止！
echo ========================================
echo.
pause 