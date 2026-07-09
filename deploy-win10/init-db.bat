@echo off
chcp 65001 >nul
echo.
echo  Quest-Cert 数据库初始化
echo  ========================
echo.
echo  此脚本将创建 quest_cert 数据库（若已存在则跳过）。
echo  数据表和默认管理员由 Flyway 在首次启动 quest-cert.jar 时自动创建。
echo.

set /p MYSQL_PASS=请输入你的 MySQL root 密码: 

echo.
echo  正在创建数据库...
mysql -u root -p%MYSQL_PASS% -e "CREATE DATABASE IF NOT EXISTS quest_cert DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;" 2>nul

if %errorlevel% neq 0 (
    echo.
    echo  [错误] 数据库创建失败，请检查:
    echo    1. MySQL 服务是否已启动（services.msc 里找 MySQL80）
    echo    2. 密码是否正确
    echo    3. mysql 命令是否在 PATH 中
    echo.
    echo  手动创建方法:
    echo    打开 MySQL 命令行，执行:
    echo    CREATE DATABASE quest_cert DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
    echo.
) else (
    echo.
    echo  [成功] 数据库 quest_cert 已创建。
    echo  接下来双击 start.bat 启动系统，Flyway 会自动执行 V1 ~ V23 迁移建表。
    echo.
)

pause
