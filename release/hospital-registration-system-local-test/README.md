# 鍖婚櫌鎸傚彿绠＄悊绯荤粺鍙戝竷鍖?
## 杩愯鐜

- JDK 17+
- MySQL 8+

## 鍒濆鍖栨暟鎹簱

```powershell
.\init-db.ps1
```

榛樿鏁版嵁搴撹处鍙锋槸 `root / 123456`銆傚闇€淇敼锛?
```powershell
$env:MYSQL_USERNAME="root"
$env:MYSQL_PASSWORD="浣犵殑瀵嗙爜"
.\init-db.ps1
```

## 鍚姩绯荤粺

```powershell
.\start.ps1
```

鍚姩鍚庢墦寮€锛?
```text
http://localhost:8080
```

## 鑷畾涔夊惎鍔ㄥ弬鏁?
```powershell
.\start.ps1 -MysqlUsername root -MysqlPassword 浣犵殑瀵嗙爜 -ServerPort 8080
```
