param(
    [string]$Version = "1.0.0"
)

$ErrorActionPreference = "Stop"

$root = Resolve-Path "$PSScriptRoot\.."
$releaseRoot = Join-Path $root "release"
$inputDir = Join-Path $releaseRoot "jpackage-input"
$exeRoot = Join-Path $releaseRoot "exe"
$appName = "HospitalRegistrationSystem"

Write-Output "Building release jar first..."
powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root "scripts\package-release.ps1") -Version "exe-build"

if (Test-Path -LiteralPath $inputDir) {
    Remove-Item -LiteralPath $inputDir -Recurse -Force
}
if (Test-Path -LiteralPath $exeRoot) {
    Remove-Item -LiteralPath $exeRoot -Recurse -Force
}

New-Item -ItemType Directory -Path $inputDir -Force | Out-Null
New-Item -ItemType Directory -Path $exeRoot -Force | Out-Null

$releaseDir = Join-Path $releaseRoot "hospital-registration-system-exe-build"
Copy-Item -LiteralPath (Join-Path $releaseDir "hospital-registration-system.jar") -Destination (Join-Path $inputDir "hospital-registration-system.jar")
Copy-Item -LiteralPath (Join-Path $releaseDir "database") -Destination (Join-Path $inputDir "database") -Recurse
Copy-Item -LiteralPath (Join-Path $releaseDir "docs") -Destination (Join-Path $inputDir "docs") -Recurse
Copy-Item -LiteralPath (Join-Path $releaseDir "init-db.ps1") -Destination (Join-Path $inputDir "init-db.ps1")

@'
# Hospital Registration System

1. Install and start MySQL 8.
2. Initialize database:

   powershell -ExecutionPolicy Bypass -File .\app\init-db.ps1

3. Double-click HospitalRegistrationSystem.exe.
4. The browser will open http://localhost:8080 automatically.

If MySQL password is not 123456, set MYSQL_USERNAME and MYSQL_PASSWORD environment variables before starting the exe.
'@ | Set-Content -LiteralPath (Join-Path $inputDir "README.txt") -Encoding UTF8

Write-Output "Creating executable app image..."
jpackage `
    --type app-image `
    --name $appName `
    --input $inputDir `
    --main-jar "hospital-registration-system.jar" `
    --dest $exeRoot `
    --app-version $Version `
    --java-options "-Dfile.encoding=UTF-8" `
    --java-options "-Dapp.open-browser=true" `
    --win-console

$appDir = Join-Path $exeRoot $appName
$zipPath = Join-Path $releaseRoot "$appName-$Version.zip"
if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}
Compress-Archive -LiteralPath $appDir -DestinationPath $zipPath -Force

Write-Output "Executable package created:"
Write-Output $zipPath
