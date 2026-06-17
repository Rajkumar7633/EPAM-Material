# Register a CANDIDATE user via API gateway. Run from repo root; requires stack (run-services.ps1) and MongoDB.
param(
  [string] $Email = "candidate.demo@epam.com",
  [string] $Password = "CandidatePass1!",
  [string] $Gateway = "http://localhost:8080"
)
$ErrorActionPreference = "Stop"
$body = @{ email = $Email; password = $Password; role = "CANDIDATE" } | ConvertTo-Json
try {
  $r = Invoke-RestMethod -Uri "$Gateway/api/auth/users" -Method Post -ContentType "application/json; charset=utf-8" -Body $body
  Write-Host "OK: $($r | ConvertTo-Json -Compress)"
} catch {
  $resp = $_.ErrorDetails.Message
  if ($resp) { Write-Host "API response: $resp" }
  throw
}
