@echo off
chcp 65001 >nul
title Quest-Cert 认证考试系统
color 0A
echo.
echo  ╔═══════════════════════════════════════════╗
echo  ║                                           ║
echo  ║     Quest-Cert 认证考试系统 v0.2.0        ║
echo  ║     (安全加固 + 数据备份 一体化版)         ║
echo  ║                                           ║
echo  ╚═══════════════════════════════════════════╝
echo.

:: 检查 Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    color 0C
    echo  [错误] 未检测到 Java 环境
    echo  请安装 JDK 17: https://adoptium.net/
    echo.
    pause
    exit /b 1
)

:: 检查 mysqldump（备份功能需要）
mysqldump --version >nul 2>&1
if %errorlevel% neq 0 (
    color 0E
    echo  [警告] 未检测到 mysqldump 命令
    echo  数据备份功能将无法自动运行（其它功能不受影响）。
    echo  解决办法：
    echo    1) 将 MySQL 安装目录下的 bin 加入系统 PATH，或
    echo    2) 编辑 application.yml，把 backup.mysqldump-path 改成 mysqldump.exe 的绝对路径
    echo.
    timeout /t 3 >nul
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

:: 创建备份目录
if not exist "data\backup" mkdir data\backup

echo  [1/1] 正在启动服务...
echo.
echo  启动后访问:
echo    普通登录:   http://localhost:8080
echo    管理员登录: http://localhost:8080/admin-login
echo    API文档:    http://localhost:8080/swagger-ui.html
echo.
echo  默认管理员: admin / admin123456
echo  管理员密钥: QC-ADMIN-2026-SECRET
echo.
echo  安全提示：
echo    - 首次登录后请立刻改密码，密钥请到 sys_admin_secret 表更换
echo    - 连续输错密码会触发图形验证码，超限会临时封 IP 30 分钟
echo    - 数据每日凌晨 3 点自动备份到 data\backup（可在管理端手动触发/下载）
echo.
echo  ============================================================
echo  请勿关闭此窗口！关闭 = 停止服务
echo  按 Ctrl+C 可停止服务
echo  ============================================================
echo.

java -jar quest-cert.jar --spring.config.location=./application.yml

echo.
echo  服务已停止
pause
