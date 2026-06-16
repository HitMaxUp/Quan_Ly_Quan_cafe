@echo off
setlocal

cd /d "%~dp0..\.."

docker compose down
if errorlevel 1 (
    echo Loi khi dung backend.
    pause
    exit /b 1
)

echo Da dung PostgreSQL va BrewMaster Server.
pause
