# Start CodEval services (same as run-services.sh). Run from repo root — do not run from agent-service.
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# Next.js dev servers often survive after closing the terminal — free UI ports before starting.
function Stop-ListenersOnPorts {
    param([int[]]$Ports)
    foreach ($port in $Ports) {
        Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue |
            Select-Object -ExpandProperty OwningProcess -Unique |
            Where-Object { $_ -gt 0 } |
            ForEach-Object {
                Write-Host "[ports] Stopping process $_ (was using port $port)"
                Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue
            }
    }
}
Write-Host '[ports] Freeing UI (3000/3001), gateway/backends (8080-8085), and agent (8090)...'
Stop-ListenersOnPorts @(3000, 3001, 8080, 8081, 8082, 8083, 8084, 8085, 8090)
Start-Sleep -Seconds 1

if (-not (Get-Command bash -ErrorAction SilentlyContinue)) {
    Write-Error 'Git Bash not found. Install Git for Windows, or open Git Bash and run: bash run-services.sh'
}
& bash ./run-services.sh
