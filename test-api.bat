@echo off
echo Testing MultiLevelCache API...
echo.

REM Wait for application to start
timeout /t 10 /nobreak >nul

echo Testing Transaction API...
echo.

REM Test transaction queries
echo 1. Testing transaction query by user ID...
curl -s "http://localhost:8080/api/transactions/user/1" | findstr "userId"
if errorlevel 1 echo Failed to get transactions for user 1

echo.
echo 2. Testing transaction count...
curl -s "http://localhost:8080/api/transactions/user/1/count"
echo.

echo.
echo Testing Blacklist API...
echo.

REM Test blacklist queries
echo 3. Testing blacklist check for user...
curl -s "http://localhost:8080/api/blacklist/user/1/check"
echo.

echo 4. Testing blacklist count...
curl -s "http://localhost:8080/api/blacklist/count"
echo.

echo.
echo API Test completed!
echo.
echo You can also test manually:
echo - Transaction API: http://localhost:8080/api/transactions/user/1
echo - Blacklist API: http://localhost:8080/api/blacklist/user/1/check
echo - H2 Console: http://localhost:8080/h2-console
echo.

pause 