@echo off
chcp 65001 >/dev/null
title Quest-Cert 认证考试系统
color 0A
echo.
echo  ╔═══════════════════════════════════════════╗
echo  ║                                           ║
echo  ║     Quest-Cert 认证考试系统 v0.1.0        ║
echo  ║                                           ║
echo  ╚═══════════════════════════════════════════╝
echo.

:: 检查 Java
java -version >/dev/null 2>&1
if %errorlevel% neq 0 (
    color 0C
    echo  [错误] 未检测到 Java 环境
    echo  请安装 JDK 17: https://adoptium.net/
    echo.
    pause
    exit /b 1
)

:: 检查文件
if not exist "quest-cert.jar" (
    color 0C
    echo  [错误] 未找到 quest-cert.jar
    echo  请确保此脚本和 jar 文件在同一目录
    echo.
    pause
    exit /b 1
)

if not exist "application.yml" (
    color 0C
    echo  [错误] 未找到 application.yml 配置文件
    echo.
    pause
    exit /b 1
)

echo  [1/2] 正在启动服务...
echo.
echo  启动后访问:
echo    普通登录:   http://localhost:8080
echo    管理员登录: http://localhost:8080/admin-login
echo    API文档:    http://localhost:8080/api/swagger-ui.html
echo.
echo  默认管理员: admin / admin123456
echo  管理员密钥: QC-ADMIN-2026-SECRET
echo.
echo  ================================================
echo  请勿关闭此窗口！关闭 = 停止服务
echo  按 Ctrl+C 可停止服务
echo  ====================================
echo.

java -jar quest-cert.jar --spring.config.location=./application.yml

echo.
echo  服务已停止
pause
