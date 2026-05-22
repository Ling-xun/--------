param(
    [string]$MysqlHost = "localhost",
    [string]$MysqlPort = "3306",
    [string]$MysqlDatabase = "hospital_registration",
    [string]$MysqlUsername = "root",
    [string]$MysqlPassword = "123456",
    [string]$ServerPort = "8080"
)

$env:MYSQL_HOST = $MysqlHost
$env:MYSQL_PORT = $MysqlPort
$env:MYSQL_DATABASE = $MysqlDatabase
$env:MYSQL_USERNAME = $MysqlUsername
$env:MYSQL_PASSWORD = $MysqlPassword
$env:SERVER_PORT = $ServerPort

$jar = Get-ChildItem -LiteralPath $PSScriptRoot -Filter "*.jar" | Select-Object -First 1
if (-not $jar) {
    throw "No jar file found in $PSScriptRoot"
}

java -jar $jar.FullName
