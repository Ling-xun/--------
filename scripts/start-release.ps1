param(
    [string]$MysqlHost = "localhost",
    [string]$MysqlPort = "3306",
    [string]$MysqlDatabase = "hospital_registration",
    [string]$MysqlUsername = "root",
    [string]$MysqlPassword = "123456",
    [string]$ServerPort = "8080"
)

# 发布包启动脚本：把传入参数转换为后端读取的环境变量。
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

# 运行打包后的 Spring Boot Jar，前端页面由 Jar 内置静态资源提供。
java -jar $jar.FullName
