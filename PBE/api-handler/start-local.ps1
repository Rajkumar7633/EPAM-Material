# start-local.ps1 — Assume Team6 role then start Spring Boot
# Run: powershell -ExecutionPolicy Bypass -File .\start-local.ps1

$ErrorActionPreference = "Continue"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# AI Moderation API key — set your DIAL key here (do not commit)
# $env:AI_MODERATION_API_KEY = "<YOUR_DIAL_KEY>"
if (-not $env:AI_MODERATION_API_KEY) {
    Write-Host "WARNING: AI_MODERATION_API_KEY not set — moderation will auto-approve all reviews" -ForegroundColor Yellow
}

Write-Host "Assuming DeveloperAccessRoleTeam6..." -ForegroundColor Cyan

$assumeOutput = aws sts assume-role --role-arn "arn:aws:iam::864899830479:role/org/DeveloperAccessRoleTeam6" --role-session-name "local-dev" --output json 2>&1
$roleOk = ($LASTEXITCODE -eq 0)

if ($roleOk) {
    $c = ($assumeOutput | ConvertFrom-Json).Credentials
    $env:AWS_ACCESS_KEY_ID     = $c.AccessKeyId
    $env:AWS_SECRET_ACCESS_KEY = $c.SecretAccessKey
    $env:AWS_SESSION_TOKEN     = $c.SessionToken
    $env:AWS_REGION            = "ap-southeast-1"
    $env:S3_BUCKET_NAME        = "run23-team6-files"
    $env:S3_MOCK_ENABLED       = "false"
    Write-Host "Credentials set. Expiry: $($c.Expiration)" -ForegroundColor Green
    Write-Host "S3: run23-team6-files @ ap-southeast-1" -ForegroundColor Green
}

if (-not $roleOk) {
    Write-Host "Role assumption failed — using LOCAL mock (files in $env:TEMP\booking-docs\)" -ForegroundColor Yellow
    $env:AWS_REGION      = "ap-southeast-1"
    $env:S3_BUCKET_NAME  = "run23-team6-files"
    $env:S3_MOCK_ENABLED = "true"
}

Write-Host ""
Write-Host "Starting Spring Boot [profile=local | S3_MOCK=$env:S3_MOCK_ENABLED]" -ForegroundColor Cyan
Set-Location $ScriptDir
mvn spring-boot:run "-Dspring.profiles.active=local" "-Dmaven.test.skip=true"

