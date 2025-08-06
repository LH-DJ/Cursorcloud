@echo off
echo ========================================
echo 修复 ShardingSphere 依赖问题
echo ========================================

echo.
echo 步骤 1: 清理 Maven 缓存...
if exist "%USERPROFILE%\.m2\repository" (
    echo 删除 Maven 本地仓库缓存...
    rmdir /s /q "%USERPROFILE%\.m2\repository"
    echo Maven 缓存已清理
) else (
    echo Maven 仓库不存在，跳过清理
)

echo.
echo 步骤 2: 清理项目编译文件...
for /d %%i in (cursor-cloud-*\target) do (
    if exist "%%i" (
        echo 删除 %%i
        rmdir /s /q "%%i"
    )
)

if exist "target" (
    echo 删除根目录 target
    rmdir /s /q "target"
)

echo.
echo 步骤 3: 强制更新依赖...
echo 正在下载依赖，请稍候...

REM 尝试使用 Maven wrapper
if exist "mvnw.cmd" (
    echo 使用 Maven Wrapper...
    call mvnw.cmd clean install -U -DskipTests
) else (
    echo 使用系统 Maven...
    mvn clean install -U -DskipTests
)

echo.
echo ========================================
echo 修复完成！
echo ========================================
echo.
echo 如果仍有问题，请尝试：
echo 1. 检查网络连接
echo 2. 设置 JAVA_HOME 环境变量
echo 3. 安装 Maven 或使用 Maven Wrapper
echo.
pause 