@echo off
setlocal

cd /d "%~dp0..\.."

if not exist ".env" (
    copy ".env.example" ".env" >nul
    echo Da tao file .env tu .env.example
)

echo Dang build va chay PostgreSQL + BrewMaster Server...
docker compose up -d --build
if errorlevel 1 (
    echo.
    echo Loi: Docker backend khoi dong that bai.
    echo Hay kiem tra Docker Desktop da chay chua.
    pause
    exit /b 1
)

echo.
docker compose ps
echo.
echo Backend da san sang tren localhost:9000 neu brewmaster-server dang Up.
pause
