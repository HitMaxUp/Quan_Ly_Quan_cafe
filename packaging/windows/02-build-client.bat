@echo off
setlocal

cd /d "%~dp0..\.."

echo Dang build JavaFX client va copy runtime dependencies...
call mvn -q -pl client-app -am clean install -DskipTests
if errorlevel 1 (
    echo.
    echo Loi: Maven build that bai.
    pause
    exit /b 1
)

call mvn -q -f client-app\pom.xml dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target\dependency
if errorlevel 1 (
    echo.
    echo Loi: Khong copy duoc dependency cua client.
    pause
    exit /b 1
)

echo.
echo Build client thanh cong.
echo Lan sau co the chay packaging\windows\03-run-client.bat
pause
