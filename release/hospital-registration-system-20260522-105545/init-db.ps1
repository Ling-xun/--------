if (-not $env:MYSQL_USERNAME) { $env:MYSQL_USERNAME = "root" }
if (-not $env:MYSQL_PASSWORD) { $env:MYSQL_PASSWORD = "123456" }

$scriptDir = Resolve-Path $PSScriptRoot
if (Test-Path -LiteralPath (Join-Path $scriptDir "database")) {
    $root = $scriptDir
} else {
    $root = Resolve-Path "$PSScriptRoot\.."
}
$defaultMysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$mysqlCommand = Get-Command mysql -ErrorAction SilentlyContinue

if ($mysqlCommand) {
    $mysql = $mysqlCommand.Source
} elseif (Test-Path -LiteralPath $defaultMysql) {
    $mysql = $defaultMysql
} else {
    throw "mysql.exe was not found. Add MySQL Server bin directory to PATH first."
}

$files = @(
    (Join-Path $root "database\migrations\001_init.sql"),
    (Join-Path $root "database\seed\001_seed.sql")
)

$processInfo = New-Object System.Diagnostics.ProcessStartInfo
$processInfo.FileName = $mysql
$processInfo.Arguments = "-u$env:MYSQL_USERNAME --default-character-set=utf8mb4"
$processInfo.RedirectStandardInput = $true
$processInfo.RedirectStandardOutput = $true
$processInfo.RedirectStandardError = $true
$processInfo.UseShellExecute = $false
$processInfo.EnvironmentVariables["MYSQL_PWD"] = $env:MYSQL_PASSWORD

$process = New-Object System.Diagnostics.Process
$process.StartInfo = $processInfo
[void]$process.Start()

foreach ($file in $files) {
    $bytes = [System.IO.File]::ReadAllBytes($file)
    $process.StandardInput.BaseStream.Write($bytes, 0, $bytes.Length)
    $newline = [System.Text.Encoding]::UTF8.GetBytes("`n")
    $process.StandardInput.BaseStream.Write($newline, 0, $newline.Length)
}

$process.StandardInput.Close()
$stdout = $process.StandardOutput.ReadToEnd()
$stderr = $process.StandardError.ReadToEnd()
$process.WaitForExit()

if ($stdout) { Write-Output $stdout }
if ($stderr) { Write-Error $stderr }
if ($process.ExitCode -ne 0) { exit $process.ExitCode }

Write-Output "Database initialized successfully."
