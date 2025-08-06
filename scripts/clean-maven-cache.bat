@echo off
echo Cleaning Maven cache...

REM 清理本地Maven仓库中的缓存
if exist "%USERPROFILE%\.m2\repository" (
    echo Removing Maven repository cache...
    rmdir /s /q "%USERPROFILE%\.m2\repository"
    echo Maven repository cache cleaned.
) else (
    echo Maven repository not found.
)

REM 清理项目target目录
echo Cleaning project target directories...
for /d %%i in (cursor-cloud-*\target) do (
    if exist "%%i" (
        echo Removing %%i
        rmdir /s /q "%%i"
    )
)

if exist "target" (
    echo Removing root target directory...
    rmdir /s /q "target"
)

echo Maven cache cleanup completed.
echo Please run 'mvnw.cmd clean install' to rebuild the project.
pause 