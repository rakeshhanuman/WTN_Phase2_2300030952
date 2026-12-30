# Starts all EventPulse Spring Boot microservices against local MySQL 8.0
param(
    [string]$DbPassword = $(if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "Jrakesh@123" }),
    [switch]$EnableKafka
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$env:DB_PASSWORD = $DbPassword
$env:KAFKA_ENABLED = if ($EnableKafka) { "true" } else { "false" }

$mysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if (Test-Path $mysqlExe) {
    Write-Host "Ensuring EventPulse MySQL databases exist..." -ForegroundColor Cyan
    Get-Content "$root\infrastructure\mysql\init.sql" -Raw | & $mysqlExe -u root "-p$DbPassword"
}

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

Write-Host "Packaging backend modules..." -ForegroundColor Cyan
Push-Location "$root\backend"
mvn -o -DskipTests package
Pop-Location

foreach ($svc in $services) {
    $jar = Get-ChildItem "$root\backend\$svc\target\*.jar" | Where-Object { $_.Name -notlike "*original*" } | Select-Object -First 1
    if ($jar) {
        Write-Host "Starting $svc (MySQL mode) ..." -ForegroundColor Green
        Start-Process -FilePath "java" -ArgumentList "-jar", "`"$($jar.FullName)`"" -WindowStyle Minimized
    }
}

Write-Host "Starting React frontend dev server on http://localhost:5173 ..." -ForegroundColor Cyan
Push-Location "$root\frontend"
Start-Process -FilePath "npm.cmd" -ArgumentList "run", "dev" -WindowStyle Normal
Pop-Location

Write-Host "EventPulse running with MySQL! Gateway: http://localhost:8080 | Frontend: http://localhost:5173" -ForegroundColor Yellow
