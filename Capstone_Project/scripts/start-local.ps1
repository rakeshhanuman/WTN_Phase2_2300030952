# Starts all EventPulse Spring Boot microservices locally using H2 (no Docker/Kafka needed)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$services = @(
    "auth-service",
    "event-service",
    "organizer-service",
    "ticket-service",
    "payment-service",
    "checkin-service",
    "notification-service",
    "api-gateway"
)

Write-Host "Building all EventPulse backend modules..." -ForegroundColor Cyan
Push-Location "$root\backend"
mvn -DskipTests package
Pop-Location

foreach ($svc in $services) {
    $jar = Get-ChildItem "$root\backend\$svc\target\*.jar" | Where-Object { $_.Name -notlike "*original*" } | Select-Object -First 1
    if ($jar) {
        Write-Host "Starting $svc ..." -ForegroundColor Green
        Start-Process -FilePath "java" -ArgumentList "-jar", "`"$($jar.FullName)`"", "--spring.profiles.active=local" -WindowStyle Minimized
    }
}

Write-Host "Starting React frontend dev server on http://localhost:5173 ..." -ForegroundColor Cyan
Push-Location "$root\frontend"
Start-Process -FilePath "npm.cmd" -ArgumentList "run", "dev" -WindowStyle Normal
Pop-Location

Write-Host "All services launched! API Gateway: http://localhost:8080 | Frontend: http://localhost:5173" -ForegroundColor Yellow
