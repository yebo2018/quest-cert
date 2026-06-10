@echo off
chcp 65001 >/dev/null
echo.
echo 正在停止 Quest-Cert 服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    taskkill /PID %%a /F >/dev/null 2>&1
    echo 已停止进程 PID: %%a
)
echo 服务已停止
timeout /t 3
