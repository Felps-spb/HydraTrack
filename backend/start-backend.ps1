# Inicia o backend do HydraTrack (Docker na WSL)
# Uso: .\start-backend.ps1

Write-Host "Mantendo WSL ativa..."
Start-Process -WindowStyle Hidden wsl -ArgumentList "-e", "sleep", "infinity"
Start-Sleep -Seconds 2

Write-Host "Subindo containers..."
wsl bash -c "cd /mnt/c/Users/felip/AndroidStudioProjects/HydraTrack/backend && docker compose up -d"

Start-Sleep -Seconds 3
try {
    $health = (Invoke-WebRequest -Uri "http://localhost:8000/health" -UseBasicParsing -TimeoutSec 10).Content
    Write-Host "Backend rodando: $health"
    Write-Host "API docs: http://localhost:8000/docs"
} catch {
    Write-Host "Backend ainda iniciando. Verifique com: wsl docker ps"
}
