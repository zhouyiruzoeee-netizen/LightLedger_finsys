@echo off
REM 财务管理系统后端启动脚本（Windows）

echo ==========================================
echo 财务管理系统后端启动脚本
echo ==========================================

REM 检查Java环境
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo 错误: 未找到Java，请先安装JDK 17+
    pause
    exit /b 1
)

REM 检查Maven环境
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo 错误: 未找到Maven，请先安装Maven 3.6+
    pause
    exit /b 1
)

REM 进入后端目录
cd /d "%~dp0\.."

echo 开始启动后端服务...
echo.

REM 启动Spring Boot应用
mvn spring-boot:run

pause





