@echo off
echo Fixing ShardingSphere dependency issues...

REM 清理Maven缓存
echo Step 1: Cleaning Maven cache...
call scripts\clean-maven-cache.bat

REM 强制更新依赖
echo Step 2: Force updating dependencies...
call mvnw.cmd dependency:purge-local-repository -DmanualInclude="org.apache.shardingsphere:shardingsphere-jdbc-core-spring-boot-starter"

echo Step 3: Downloading dependencies with force update...
call mvnw.cmd clean install -U -DskipTests

echo ShardingSphere dependency fix completed.
pause 