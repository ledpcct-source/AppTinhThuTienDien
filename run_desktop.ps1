# Run Desktop Compose Preview
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
Write-Host "=================================================================" -ForegroundColor Cyan
Write-Host "  KHỞI CHẠY GIAO DIỆN DESKTOP (COMPOSE MULTIPLATFORM)           " -ForegroundColor Green
Write-Host "  Dự án: AppTinhThuTienDien (EVN 5 Bậc Mới - QĐ 2892)           " -ForegroundColor Green
Write-Host "=================================================================" -ForegroundColor Cyan
Write-Host ""

Set-Location $PSScriptRoot

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Write-Host "[LỖI] Không tìm thấy Java trong PATH!" -ForegroundColor Red
    Write-Host "Vui lòng cài đặt JDK 17 hoặc JDK 21."
    Read-Host "Nhấn Enter để thoát..."
    exit 1
}

Write-Host "[*] Đang build và chạy giao diện Desktop Compose (:composeApp:run)..." -ForegroundColor Yellow
.\gradlew.bat :composeApp:run
