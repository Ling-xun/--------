# 后端开发启动脚本：设置默认 MySQL 连接参数后运行 Spring Boot。
if (-not $env:MYSQL_HOST) { $env:MYSQL_HOST = "localhost" }
if (-not $env:MYSQL_PORT) { $env:MYSQL_PORT = "3306" }
if (-not $env:MYSQL_DATABASE) { $env:MYSQL_DATABASE = "hospital_registration" }
if (-not $env:MYSQL_USERNAME) { $env:MYSQL_USERNAME = "root" }
if (-not $env:MYSQL_PASSWORD) { $env:MYSQL_PASSWORD = "123456" }

Set-Location "$PSScriptRoot\..\backend"
# 使用 Maven 插件启动，适合本地开发调试。
mvn spring-boot:run
