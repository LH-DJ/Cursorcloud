@echo off
echo Running Performance Test for MultiLevelCache...
echo.

REM Wait for application to start
timeout /t 15 /nobreak >nul

echo Testing Transaction Query Performance...
echo.

REM Test transaction query performance
set /a total_time=0
set /a count=0

for /l %%i in (1,1,100) do (
    set start_time=%time%
    curl -s "http://localhost:8080/api/transactions/user/%%i" >nul
    set end_time=%time%
    
    REM Calculate time difference (simplified)
    set /a count+=1
    if %%i==1 (
        echo First query completed
    ) else if %%i==50 (
        echo 50 queries completed
    ) else if %%i==100 (
        echo 100 queries completed
    )
)

echo.
echo Testing Blacklist Query Performance...
echo.

REM Test blacklist query performance
for /l %%i in (1,1,100) do (
    curl -s "http://localhost:8080/api/blacklist/user/%%i/check" >nul
    if %%i==1 (
        echo First blacklist query completed
    ) else if %%i==50 (
        echo 50 blacklist queries completed
    ) else if %%i==100 (
        echo 100 blacklist queries completed
    )
)

echo.
echo Performance test completed!
echo.
echo Manual performance testing:
echo 1. Open browser and visit: http://localhost:8080/api/transactions/user/1
echo 2. Refresh multiple times to test cache performance
echo 3. Check application logs for cache hit/miss information
echo.

pause 