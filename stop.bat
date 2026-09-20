@echo off
chcp 65001 >nul
echo 正在停止 8082 端口上的服务...
setlocal enabledelayedexpansion
set "PIDS="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8082 ^| findstr LISTENING') do (
    set "found="
    for %%p in (!PIDS!) do if "%%p"=="%%a" set "found=1"
    if not defined found set "PIDS=!PIDS! %%a"
)
if "%PIDS%"=="" (
    echo 未发现监听 8082 端口的进程。
    exit /b 0
)
for %%p in (%PIDS%) do (
    echo 正在结束进程 PID %%p ...
    taskkill /F /PID %%p
)
echo 完成。
endlocal
