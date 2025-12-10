[CmdletBinding()]
param ()

$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$root = Resolve-Path (Join-Path $scriptDir '..')
Set-Location $root

$gradleCmd = if (Test-Path "$root\gradlew.bat") {
    "$root\gradlew.bat"
} elseif (Test-Path "$root\gradlew") {
    "$root\gradlew"
} else {
    throw "Gradle wrapper not found in $root"
}

Write-Host "Running: $gradleCmd assembleDebug" -ForegroundColor Cyan

& "$gradleCmd" assembleDebug
$exitCode = $LASTEXITCODE

if ($exitCode -eq 0) {
    Write-Host "assembleDebug succeeded." -ForegroundColor Green
} else {
    Write-Host "assembleDebug failed (exit code $exitCode)." -ForegroundColor Red
    exit $exitCode
}
