@echo off
setlocal

cd /d "%~dp0..\.."

if not exist "client-app\target\classes" (
    echo Chua build client. Dang chay build truoc...
    call packaging\windows\02-build-client.bat
)

echo Dang mo BrewMaster JavaFX Client...
java --module-path "client-app\target\dependency" --add-modules javafx.controls,javafx.fxml -cp "client-app\target\classes;shared\target\classes" com.brewmaster.client.BrewMasterClientApp
if errorlevel 1 (
    echo.
    echo Loi: Khong chay duoc JavaFX client.
    echo Kiem tra Java 21 da cai dung chua va da chay 02-build-client.bat chua.
    pause
    exit /b 1
)
