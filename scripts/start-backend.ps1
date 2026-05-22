if (-not $env:MYSQL_HOST) { $env:MYSQL_HOST = "localhost" }
if (-not $env:MYSQL_PORT) { $env:MYSQL_PORT = "3306" }
if (-not $env:MYSQL_DATABASE) { $env:MYSQL_DATABASE = "hospital_registration" }
if (-not $env:MYSQL_USERNAME) { $env:MYSQL_USERNAME = "root" }
if (-not $env:MYSQL_PASSWORD) { $env:MYSQL_PASSWORD = "123456" }

Set-Location "$PSScriptRoot\..\backend"
mvn spring-boot:run
