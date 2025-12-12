[CmdletBinding()]
param ()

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
$variant = "FastRelease"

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

$adbDevices = & adb devices

# --- STEP 2: DEVICE CHECK AND INSTALL ---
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
            # Fallback: try package name in the manifest
            $manifest = Join-Path $root "app\src\main\AndroidManifest.xml"
            if (Test-Path $manifest) {
                $m2 = Select-String -Path $manifest -Pattern 'package\s*=\s*"(?<id>[^"]+)"' -SimpleMatch
                if ($m2) {
                    $packageName = ($m2.Matches[0].Groups['id'].Value)
                }
            }
        }

        if ($packageName) {
            Write-Host "App package:" $packageName -ForegroundColor Cyan
            Write-Host "Launching..." -ForegroundColor Cyan
            # Use monkey to send launcher intent which works even if launcher activity name is unknown
            & adb shell monkey -p $packageName -c android.intent.category.LAUNCHER 1 | Out-Null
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
