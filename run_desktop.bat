@echo off
title App Tinh Thu Tien Dien - Compose Desktop Preview

echo =================================================================
echo   DANG KHOI CHAY GIAO DIEN DESKTOP (COMPOSE MULTIPLATFORM)
echo   Du an: AppTinhThuTienDien (EVN 5 Bac Moi - QD 2892)
echo =================================================================
echo.

cd /d "%~dp0"

echo [*] Kiem tra Java...
java -version > nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo [LOI] Khong tim thay Java trong PATH!
    pause
    exit /b 1
)

echo [*] Dang build va khoi chay Desktop (:composeApp:run)...
echo (Vui long doi trong giay lat...)
echo.

call gradlew.bat :composeApp:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [LOI] Khoi chay ung dung Desktop that bai! Ma loi: %ERRORLEVEL%
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo [*] Ung dung Desktop da dong.
pause