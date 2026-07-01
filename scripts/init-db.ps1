# 初始化数据库脚本：连接本机或环境变量指定的 MySQL，并按顺序执行建表和种子数据 SQL。
if (-not $env:MYSQL_USERNAME) { $env:MYSQL_USERNAME = "root" }
if (-not $env:MYSQL_PASSWORD) { $env:MYSQL_PASSWORD = "123456" }

# 兼容源码目录和发布包目录两种位置，自动定位项目根目录。
$scriptDir = Resolve-Path $PSScriptRoot
if (Test-Path -LiteralPath (Join-Path $scriptDir "database")) {
    $root = $scriptDir
} else {
    $root = Resolve-Path "$PSScriptRoot\.."
}
$defaultMysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
$mysqlCommand = Get-Command mysql -ErrorAction SilentlyContinue

# 优先使用 PATH 中的 mysql.exe，找不到时尝试 MySQL 默认安装目录。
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

# 通过标准输入把多个 SQL 文件连续写入 mysql 进程，避免命令行编码问题。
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
    # 使用字节流写入，尽量保留 SQL 文件原始 UTF-8 内容。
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
