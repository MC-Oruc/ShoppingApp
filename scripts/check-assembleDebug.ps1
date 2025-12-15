[CmdletBinding()]
param (
    # Build variant suffix used by Gradle tasks, e.g. Release / FastRelease.
    [string]$Variant = "FastRelease",

    # Skip device install/launch (useful for CI).
    [switch]$SkipInstall
)

$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$root = Resolve-Path (Join-Path $scriptDir '..')
Set-Location $root

$gradleCmd = $null
if (Test-Path "$root\gradlew.bat") {
    $gradleCmd = "$root\gradlew.bat"
} elseif (Test-Path "$root\gradlew") {
    $gradleCmd = "$root\gradlew"
} else {
    throw "Gradle wrapper not found in $root"
}

# Set the build variant to assemble/install. Example: FastRelease (custom buildType defined in module)
$variant = $Variant

$packageName = $null

function Resolve-LauncherComponent {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PackageName
    )

    # Best-effort: ask Package Manager to resolve the LAUNCHER activity.
    # Works on most modern Android versions. Output formats vary, so keep parsing flexible.
    try {
        $out = & adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER $PackageName 2>$null
        if (-not $out) { return $null }

        $lines = @()
        if ($out -is [array]) { $lines = $out } else { $lines = ($out -split "`r?`n") }

        foreach ($line in $lines) {
            $t = ($line | Out-String).Trim()
            if (-not $t) { continue }

            # Typical: com.example/.MainActivity  OR  com.example/com.example.MainActivity
            $m = [regex]::Match($t, '^(?<cmp>[A-Za-z0-9_\.]+\/[A-Za-z0-9_\.$\/]+)$')
            if ($m.Success) { return $m.Groups['cmp'].Value }

            # Sometimes component appears within extra text; pull first token that looks like a component.
            $m2 = [regex]::Match($t, '(?<cmp>[A-Za-z0-9_\.]+\/[A-Za-z0-9_\.$\/]+)')
            if ($m2.Success) { return $m2.Groups['cmp'].Value }
        }
    } catch {
        return $null
    }

    return $null
}

# --- STEP 1: ALWAYS BUILD ---
Write-Host "Starting build (assemble$variant)..." -ForegroundColor Cyan

# Download dependencies if changed and build
$gradleTask = "assemble$variant"
& $gradleCmd $gradleTask
$buildExitCode = $LASTEXITCODE

if ($buildExitCode -ne 0) {
    Write-Host "Build failed! Exit code: $buildExitCode" -ForegroundColor Red
    exit $buildExitCode
}

Write-Host "Build successful!" -ForegroundColor Green

# --- STEP 2: DEVICE CHECK AND INSTALL ---
if ($SkipInstall) {
    Write-Host "Install/launch skipped (-SkipInstall)." -ForegroundColor Gray
    exit 0
}

if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    Write-Host "Warning: adb not found; skipping install/launch." -ForegroundColor Yellow
    exit 0
}

Write-Host "Checking for connected devices..." -ForegroundColor Cyan
$adbDevices = & adb devices

if ($adbDevices -match "\tdevice") {
    Write-Host "Device detected. Starting install..." -ForegroundColor Green

    # Since the build is ready, Gradle will not rebuild here; it will only install (UP-TO-DATE)
    $installTask = "install$variant"
    & $gradleCmd $installTask

    if ($LASTEXITCODE -eq 0) {
        Write-Host "App installed on device successfully." -ForegroundColor Green

        # Try to determine applicationId from app build file and launch the app
        $buildFile = Join-Path $root "app\build.gradle.kts"
        if (Test-Path $buildFile) {
            $content = Get-Content $buildFile -Raw
            $m = [regex]::Match($content, 'applicationId\s*=\s*"(?<id>[^"]+)"')
            if ($m.Success) {
                $packageName = $m.Groups['id'].Value
            }
        }

        if (-not $packageName) {
            # Fallback: try package name in the manifest (note: many modern projects omit this attribute)
            $manifest = Join-Path $root "app\src\main\AndroidManifest.xml"
            if (Test-Path $manifest) {
                $manifestContent = Get-Content $manifest -Raw
                $m2 = [regex]::Match($manifestContent, 'package\s*=\s*"(?<id>[^"]+)"')
                if ($m2.Success) {
                    $packageName = $m2.Groups['id'].Value
                }
            }
        }

        if ($packageName) {
            Write-Host "App package:" $packageName -ForegroundColor Cyan
            Write-Host "Launching..." -ForegroundColor Cyan

            # Prefer am start (no Monkey side effects like toggling rotation lock).
            $component = Resolve-LauncherComponent -PackageName $packageName
            if ($component) {
                Write-Host "Resolved launcher:" $component -ForegroundColor DarkCyan
                & adb shell am start -n $component | Out-Null
            } else {
                # Fallback: implicit launch intent; ActivityManager resolves the LAUNCHER activity.
                & adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p $packageName | Out-Null
            }

            if ($LASTEXITCODE -eq 0) {
                Write-Host "App launched." -ForegroundColor Green
            } else {
                Write-Host "Failed to launch app." -ForegroundColor Yellow
            }
        } else {
            Write-Host "Package name not detected; app was not launched automatically." -ForegroundColor Yellow
        }
    } else {
        Write-Host "Build completed but installation failed." -ForegroundColor Yellow
    }
} else {
    # --- OPTIONAL SECTION ---
    Write-Host "Warning: No connected or authorized device found." -ForegroundColor Yellow
    Write-Host "APK created but installation was skipped." -ForegroundColor Gray
}
