@echo off
setlocal

cd /d "%~dp0..\.."

echo CANH BAO: Lenh nay se xoa database volume va tao lai data seed ban dau.
choice /C YN /M "Ban co chac muon reset database khong"
if errorlevel 2 (
    echo Da huy reset database.
    pause
    exit /b 0
)

docker compose down -v
if errorlevel 1 (
    echo Loi khi dung Docker Compose.
    pause
    exit /b 1
)

docker compose up -d --build
if errorlevel 1 (
    echo Loi khi khoi dong lai Docker Compose.
    pause
    exit /b 1
)

docker compose ps
echo.
echo Da reset database va khoi dong lai backend.
pause
