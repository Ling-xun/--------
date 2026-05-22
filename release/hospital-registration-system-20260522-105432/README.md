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

绯荤粺鍏ュ彛锛?
- 鐢ㄦ埛鎸傚彿绯荤粺锛歚http://localhost:8080/`
- 绠＄悊鍛樼櫥褰曪細`http://localhost:8080/admin/login`
- 榛樿绠＄悊鍛樿处鍙凤細`admin`
- 榛樿绠＄悊鍛樺瘑鐮侊細`admin123`

## 鑷畾涔夊惎鍔ㄥ弬鏁?
```powershell
.\start.ps1 -MysqlUsername root -MysqlPassword 浣犵殑瀵嗙爜 -ServerPort 8080
```
