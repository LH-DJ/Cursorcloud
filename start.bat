@echo off
echo Starting MultiLevelCache Application...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 8 or later
    pause
    exit /b 1
)

REM Check if Redis is running (optional)
echo Checking Redis connection...
powershell -Command "try { $null = [System.Net.Sockets.TcpClient]::new('localhost', 6379); Write-Host 'Redis is running' } catch { Write-Host 'Warning: Redis is not running. Application will use database only.' }"

echo.
echo Starting application...
echo Application will be available at: http://localhost:8080
echo H2 Database Console: http://localhost:8080/h2-console
echo.

REM Start the application
java -jar target\MultiLevelCache-1.0.0.jar

pause 