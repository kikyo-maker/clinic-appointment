@echo off
chcp 65001 >nul
cd /d %~dp0

if not exist backend\src\main\resources\static\index.html (
    echo [1/2] Building frontend...
    cd frontend
    call npm install
    call npm run build
    cd ..
)

echo [2/2] Starting backend...
cd backend
call mvn spring-boot:run
