# 乐句 Happy English

中文触发、英文音频回放的英语学习 App。

## 项目结构

- `android-app/` — Kotlin + Jetpack Compose 客户端
- `backend/` — .NET 8 + SqlSugar Web API
- `admin-web/` — Vue 3 管理后台
- `docker-compose.yml` — MySQL 本地开发

## 快速开始

### 1. 启动 MySQL

```bash
docker compose up -d
```

### 2. 启动后端

```bash
cd backend/HappyEnglish.Api
cp appsettings.example.json appsettings.json   # Windows: copy appsettings.example.json appsettings.json
# 编辑 appsettings.json，填入 MySQL 密码、JWT Key、管理员密码
dotnet run
```

API 默认：`http://localhost:5000`（或 launchSettings 中的端口）  
Swagger：`http://localhost:5000/swagger`

管理员账号：`admin` / `admin123`

### 3. 启动管理后台

```bash
cd admin-web
npm install
npm run dev
```

### 4. Android App

用 Android Studio 打开 `android-app` 目录，Sync Gradle 后运行。

模拟器访问本机 API：`http://10.0.2.2:5000`

## 主要功能（MVP）

- 用户注册/登录
- 我的收藏（搜索、播放音频）
- 抽奖复习（从收藏随机抽句）
- 发现广场（官方句子、收藏）
- 上传句子（中文 + 音频）
- PC 后台维护官方句子
