[CmdletBinding()]
param(
    [string]$ModrinthSlug = 'velorise-teyvat-bosses',
    [string]$DescriptionPath = '',
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $PSScriptRoot
if (-not $DescriptionPath) {
    $DescriptionPath = Join-Path $Root 'mats\modrinth_discriptions.md'
}

if (-not (Test-Path $DescriptionPath)) {
    throw "Description file not found: $DescriptionPath"
}

$Body = (Get-Content -Path $DescriptionPath -Raw -Encoding UTF8).Trim()
if (-not $Body) {
    throw "Description file is empty: $DescriptionPath"
}

Write-Host "=== Modrinth Description Updater ===" -ForegroundColor Cyan
Write-Host "Project slug : $ModrinthSlug" -ForegroundColor Cyan
Write-Host "Source file  : $DescriptionPath" -ForegroundColor Cyan
Write-Host "Body length  : $($Body.Length) chars" -ForegroundColor Cyan
Write-Host "DryRun       : $DryRun" -ForegroundColor Cyan

if ($DryRun) {
    Write-Host "[DRY RUN] Ready to PATCH https://api.modrinth.com/v2/project/$ModrinthSlug" -ForegroundColor Yellow
    exit 0
}

$mrToken = $env:MODRINTH_TOKEN
if (-not $mrToken) { $mrToken = [Environment]::GetEnvironmentVariable('MODRINTH_TOKEN', 'User') }
if (-not $mrToken) { throw 'Missing MODRINTH_TOKEN environment variable.' }

$payloadFile = [System.IO.Path]::GetTempFileName()
try {
    $json = (@{ body = $Body } | ConvertTo-Json -Compress)
    [System.IO.File]::WriteAllText($payloadFile, $json, [System.Text.UTF8Encoding]::new($false))

    Write-Host "[MR] Updating description for '$ModrinthSlug'..." -NoNewline
    $resp = & curl.exe -sSL -w "`n%{http_code}" `
        -X PATCH `
        -H "Authorization: $mrToken" `
        -H "Content-Type: application/json" `
        -H "User-Agent: velorise-teyvat-bosses-updater/1.0" `
        --data-binary "@$payloadFile" `
        "https://api.modrinth.com/v2/project/$ModrinthSlug"

    $lines = $resp -split "`r?`n"
    $httpCode = $lines[-1]
    $respBody = if ($lines.Count -gt 1) { ($lines[0..($lines.Count - 2)] -join "`n").Trim() } else { '' }

    if ($httpCode -eq '204' -or $httpCode -eq '200') {
        Write-Host " OK (HTTP $httpCode)" -ForegroundColor Green
    } else {
        Write-Host " FAILED (HTTP $httpCode): $respBody" -ForegroundColor Red
        throw "Modrinth description update failed (HTTP $httpCode)."
    }
} finally {
    Remove-Item $payloadFile -Force -ErrorAction SilentlyContinue
}
