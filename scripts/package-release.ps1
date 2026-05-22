param(
    [string]$Version = (Get-Date -Format "yyyyMMdd-HHmmss")
)

$ErrorActionPreference = "Stop"

$root = Resolve-Path "$PSScriptRoot\.."
$frontend = Join-Path $root "frontend"
$backend = Join-Path $root "backend"
$releaseRoot = Join-Path $root "release"
$packageName = "hospital-registration-system-$Version"
$packageDir = Join-Path $releaseRoot $packageName
$zipPath = Join-Path $releaseRoot "$packageName.zip"

New-Item -ItemType Directory -Path $releaseRoot -Force | Out-Null
if (Test-Path -LiteralPath $packageDir) {
    Remove-Item -LiteralPath $packageDir -Recurse -Force
}
if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}

Write-Output "Building frontend..."
Push-Location $frontend
npm install --no-audit --no-fund
npm run build
Pop-Location

Write-Output "Building backend jar..."
Push-Location $backend
mvn package -DskipTests
Pop-Location

New-Item -ItemType Directory -Path $packageDir -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $packageDir "database") -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $packageDir "docs") -Force | Out-Null

$jar = Get-ChildItem -LiteralPath (Join-Path $backend "target") -Filter "*.jar" |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1
if (-not $jar) {
    throw "Backend jar was not generated."
}

Copy-Item -LiteralPath $jar.FullName -Destination (Join-Path $packageDir "hospital-registration-system.jar")
Copy-Item -LiteralPath (Join-Path $root "scripts\start-release.ps1") -Destination (Join-Path $packageDir "start.ps1")
Copy-Item -LiteralPath (Join-Path $root "scripts\init-db.ps1") -Destination (Join-Path $packageDir "init-db.ps1")
Copy-Item -LiteralPath (Join-Path $root "database\migrations") -Destination (Join-Path $packageDir "database\migrations") -Recurse
Copy-Item -LiteralPath (Join-Path $root "database\seed") -Destination (Join-Path $packageDir "database\seed") -Recurse
Copy-Item -LiteralPath (Join-Path $root "docs\api") -Destination (Join-Path $packageDir "docs\api") -Recurse
Get-ChildItem -LiteralPath $root -Filter "*.doc" -File | ForEach-Object {
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $packageDir $_.Name)
}

$readme = @'
# 医院挂号管理系统发布包

## 运行环境

- JDK 17+
- MySQL 8+

## 初始化数据库

```powershell
.\init-db.ps1
```

默认数据库账号是 `root / 123456`。如需修改：

```powershell
$env:MYSQL_USERNAME="root"
$env:MYSQL_PASSWORD="你的密码"
.\init-db.ps1
```

## 启动系统

```powershell
.\start.ps1
```

启动后打开：

```text
http://localhost:8080
```

系统入口：

- 用户挂号系统：`http://localhost:8080/`
- 管理员登录：`http://localhost:8080/admin/login`
- 默认管理员账号：`admin`
- 默认管理员密码：`admin123`

## 自定义启动参数

```powershell
.\start.ps1 -MysqlUsername root -MysqlPassword 你的密码 -ServerPort 8080
```
'@
$readme | Set-Content -LiteralPath (Join-Path $packageDir "README.md") -Encoding UTF8

Compress-Archive -LiteralPath $packageDir -DestinationPath $zipPath -Force

Write-Output "Package created:"
Write-Output $zipPath
