# 医院挂号管理系统

基于 Spring Boot、Vue 3 和 MySQL 的前后端分离医院挂号管理系统。

## 技术栈

- 后端：Java 17、Spring Boot 3、Spring Data JPA、Maven
- 前端：Vue 3、Vite、Pinia、Vue Router、Axios
- 数据库：MySQL 8

## 模块

- 用户挂号系统
- 科室管理
- 医生管理
- 患者管理
- 排班管理
- 挂号预约
- 管理看板

## 快速启动

默认管理员账号：

```text
账号：admin
密码：admin123
```

访问入口：

- 用户系统：`http://localhost:5173/`
- 管理员登录：`http://localhost:5173/admin/login`
- 管理员系统：登录后进入 `http://localhost:5173/dashboard`

1. 创建数据库并导入脚本：

```powershell
.\scripts\init-db.ps1
```

2. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend
npm install
npm run dev
```

## 打包给别人

```powershell
.\scripts\package-release.ps1
```

生成的压缩包在 `release/` 目录。对方解压后执行：

```powershell
.\init-db.ps1
.\start.ps1
```

然后打开 `http://localhost:8080`。

## 生成 Windows 可执行版

```powershell
.\scripts\package-exe.ps1
```

生成的可执行版在 `release/exe/HospitalRegistrationSystem/`，其中
`HospitalRegistrationSystem.exe` 可以双击启动。压缩包在 `release/` 目录。
