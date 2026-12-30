# 新闻管理系统（News Management System）

基于 Spring Boot 和 Vue 3 的前后端分离新闻管理系统，面向游客、记者和管理员，覆盖新闻浏览、编辑、审核、发布与后台管理等业务流程。

## 功能模块

- **公开新闻门户**：新闻列表、栏目筛选、新闻详情。
- **记者端**：撰写、编辑新闻，保存草稿并提交审核；支持富文本、图片和附件。
- **管理员端**：新闻审核、发布、退回及删除、用户管理、用户 Excel 导入和导出、新闻统计及操作日志查看。
- **认证与会话**：图形验证码、JWT、Redis 会话与单点登录、登录失败次数与账户锁定控制。
- **操作日志**：利用 AOP 注解记录相关操作。

## 技术栈

| 层级 | 技术 |
|---|---|
| 后端 | Java 8、Spring Boot 2.7.18、Spring MVC、MyBatis-Plus 3.5.3.1、Druid、Maven |
| 数据存储 | MySQL 8、Redis |
| 前端 | Vue 3、Vite 6、Element Plus、Pinia、Vue Router、Axios |
| 其他 | JJWT、Apache POI、ECharts、Quill、CryptoJS |

## 项目结构

```text
news-management-system/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/news/
│       │   ├── controller/    # REST API
│       │   ├── service/       # 业务逻辑
│       │   ├── mapper/        # 数据访问
│       │   ├── entity/        # 数据模型
│       │   ├── interceptor/   # JWT 校验
│       │   ├── aspect/        # AOP 日志
│       │   ├── config/        # Spring 配置
│       │   └── util/          # 验证码、Excel、JWT 等
│       └── resources/
│           ├── application.properties
│           ├── application-prod.properties
│           └── db/news_db.sql
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   └── src/                   # 页面、路由、API、状态管理
├── .gitignore
└── README.md
```

前端通过 `/api` 调用 Spring Boot 后端。MyBatis-Plus 操作 MySQL，Redis 存储验证码和登录令牌。新闻状态包括草稿（draft）、已提交（submitted）、已发布（published）和已退回（rejected）。

## 本地启动

### 1. 环境准备

- JDK 8、Maven 3.x
- MySQL 8.x、Redis
- Node.js 20+（建议 LTS）、npm

### 2. 初始化数据库

在 MySQL 客户端执行 `backend/src/main/resources/db/news_db.sql`。脚本创建 `news_db` 数据库、部门、用户、新闻和操作日志四张表，并初始化部门数据。

为避免公开预置账户和弱密码，仓库不包含原始数据库导出或已有用户记录。请在本地数据库自行设置一组新的测试账号密码：

```sql
USE news_db;
-- 将下面两个占位字符串替换成你自行设置的不同密码，再执行。
SET @admin_password = 'REPLACE_WITH_YOUR_ADMIN_PASSWORD';
SET @reporter_password = 'REPLACE_WITH_YOUR_REPORTER_PASSWORD';

INSERT INTO sys_user (login_account, password, user_name, role, department_id, status)
VALUES
('admin', MD5(@admin_password), '系统管理员', 'admin', 1, 1),
('reporter', MD5(@reporter_password), '测试记者', 'reporter', 1, 1);
```

仅用于本地开发。原项目密码存储使用 MD5，不适合生产环境。

### 3. 启动后端

确保 MySQL、Redis 已运行。使用环境变量提供本地配置，不要将真实密码与 JWT 密钥写入 Git。

Windows PowerShell（在项目根目录执行）：

```powershell
cd backend
$env:NEWS_DB_USER = "root"
$env:NEWS_DB_PASSWORD = Read-Host "MySQL password"
$env:NEWS_REDIS_PASSWORD = Read-Host "Redis password (leave empty if none)"
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:NEWS_JWT_SECRET = [BitConverter]::ToString($bytes).Replace("-", "")
$rng.Dispose()
mvn spring-boot:run
```

默认配置：

| 环境变量 | 默认值或说明 |
|---|---|
| NEWS_DB_URL | 本地 MySQL 3306 端口，news_db |
| NEWS_DB_USER | root（本地开发示例） |
| NEWS_DB_PASSWORD | 必填：本地数据库密码 |
| NEWS_REDIS_HOST | localhost |
| NEWS_REDIS_PORT | 6379 |
| NEWS_REDIS_PASSWORD | 默认为空 |
| NEWS_JWT_SECRET | 必填：自建随机密钥 |
| NEWS_UPLOAD_PATH | upload（相对后端工作目录或 JAR 所在目录） |

后端默认监听 `8080` 端口。若 IDE 启动项目，将同样的环境变量配置到运行配置中。需要保留 JWT 会话时，在本机安全保存并复用同一随机密钥。

### 4. 启动前端

另开终端，在项目根目录执行：

```bash
cd frontend
npm ci
npm run dev
```

打开 http://localhost:3000 。Vite 已配置将 `/api` 代理至 http://localhost:8080 。

## 主要接口

| 模块 | 接口示例 |
|---|---|
| 登录认证 | POST /api/getVerifyCode、POST /api/loginCheck、GET /api/checkToken |
| 新闻 | GET/POST /api/news/list、GET /api/news/detail/{id} |
| 新闻管理 | POST /api/news/add、/api/news/edit、/api/news/submit/{id}、/api/news/publish/{id}、/api/news/reject/{id} |
| 用户 | POST /api/user/list、/api/user/add、/api/user/update、GET /api/user/export |
| 文件 | POST /api/upload/image、/api/upload/file、/api/upload/avatar |
| 统计与日志 | GET /api/news/statistics、POST /api/operationLog/list |

## 注意事项

此仓库保留历史课程项目的原有业务实现，主要对配置和项目资料进行了安全整理，并非生产级应用。原实现中包含 MD5 密码存储、固定前端 AES 示例密钥、默认新增用户密码等历史设计；正式部署前应使用安全密码散列、HTTPS、严格权限校验和安全文件上传机制，并更新依赖。请勿直接暴露开发环境至公网。

原始数据库导出、个人课程报告、IDE 私有文件、运行时上传文件以及未经公开审查的 API 工具导出文件未纳入仓库。
