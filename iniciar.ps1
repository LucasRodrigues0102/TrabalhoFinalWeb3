# Script de inicialização — Etapa 4 (Windows/PowerShell)
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "Iniciando os servicos do projeto..." -ForegroundColor Cyan

# User Service
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$root\user'; mvn spring-boot:run" -WindowStyle Normal

Start-Sleep -Seconds 2

# Email Service
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$root\email'; mvn spring-boot:run" -WindowStyle Normal

Start-Sleep -Seconds 2

# Frontend
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Set-Location '$root\frontend'; npm install; node server.js" -WindowStyle Normal

Write-Host ""
Write-Host "Servicos iniciados em janelas separadas!" -ForegroundColor Green
Write-Host "  User Service  -> http://localhost:8081" -ForegroundColor Yellow
Write-Host "  Email Service -> http://localhost:8082" -ForegroundColor Yellow
Write-Host "  Frontend      -> http://localhost:3000" -ForegroundColor Yellow
