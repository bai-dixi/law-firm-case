# law-firm-case

**律师事务所案件管理系统** · Spring Boot + Vue 3 全栈项目

面向律所内部业务，采用前后端分离架构。围绕案件从待立案到归档的全过程，集中管理客户与律师档案、文档、任务和费用。

## 构建与验证

- **构建**：后端 `mvn package` 与前端 `npm run build` 均已通过。
- **接口联调**：使用 Python 脚本完成 11 项接口端到端联调，覆盖鉴权、401 响应和案件状态流转。
- **环境兼容**：解决了中文 Windows 环境下向 MySQL 导入 UTF-8 数据时出现的 ERROR 1067。

## 业务模块

| 模块 | 说明 |
|---|---|
| 工作台 | 案件/客户/律师/待办统计，状态分布、类型分布、月度趋势图表 |
| 案件管理 | 案件建档、状态流转（待立案→已立案→审理中→已结案→已归档）、案号自动生成 |
| 客户管理 | 客户档案 CRUD、搜索 |
| 律师管理 | 律师档案 CRUD，擅长领域、在职状态 |
| 案件文档 | 文档上传/下载/删除，按案件归档 |
| 任务日程 | 任务登记、完成状态切换、按日期/案件筛选 |
| 费用管理 | 收入/支出记录，总收入/支出/净收入汇总 |
| 用户管理 | 用户 CRUD、角色（管理员/律师/助理）、密码重置 |

## 技术栈

- **后端**：Java 11 · Spring Boot 2.7 · MyBatis-Plus 3.5 · MySQL 8 · JWT 认证 · BCrypt 密码哈希
- **前端**：Vue 3 · Vite 5 · Element Plus · Pinia · Vue Router · Axios · ECharts

## 设计要点

- **后端分层**：控制器提供 REST 接口，服务层处理业务逻辑，Mapper 负责数据访问与统计查询。公共模块统一响应格式和异常处理。
- **前端状态与请求**：Axios 封装接口请求，Pinia 管理用户状态，Vue Router 通过路由守卫检查登录状态。

## 项目结构

```
├── backend/          # Spring Boot 后端
│   └── src/main/java/com/lawfirm/
│       ├── config/     # CORS、拦截器、MyBatis-Plus 分页配置
│       ├── controller/ # REST 接口
│       ├── entity/     # 实体类（7 张表）
│       ├── mapper/     # MyBatis-Plus Mapper（含统计 SQL）
│       ├── service/    # 业务逻辑
│       ├── util/       # JWT 工具
│       └── common/     # 统一返回、异常处理
├── frontend/         # Vue 3 前端
│   └── src/
│       ├── api/        # Axios 封装与接口定义
│       ├── views/      # 页面（登录、工作台、各管理模块）
│       ├── layout/     # 侧边栏 + 顶栏布局
│       ├── router/     # 路由与登录守卫
│       └── store/      # Pinia 用户状态
└── sql/lawfirm.sql   # 建库建表 + 初始数据脚本
```

## 本地启动

### 1. 初始化数据库

安装 MySQL 8（或 5.7）后，执行脚本创建数据库和表，并导入初始数据：

```bash
mysql -uroot -p < sql/lawfirm.sql
```

### 2. 启动后端（默认端口 8080）

修改 `backend/src/main/resources/application.yml` 中的数据库密码，然后执行：

```bash
cd backend
mvn spring-boot:run        # 或 mvn package 后 java -jar target/law-firm-backend-1.0.0.jar
```

### 3. 启动前端（默认端口 5173）

```bash
cd frontend
npm install
npm run dev
```

在浏览器中打开 http://localhost:5173

## 默认账号与角色

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员 |
| lawyer01 | 123456 | 律师 |
| clerk01 | 123456 | 助理 |

> ⚠️ **生产环境配置**：请修改 `application.yml` 中的 JWT secret，并在用户管理中重置默认密码。

## 接口约定与文件存储

- **鉴权**：接口统一使用 `/api` 前缀。登录接口 `/api/auth/login` 免鉴权，其余接口需在请求头中携带 `Authorization: Bearer <token>`。
- **响应格式**：`{ "code": 200, "message": "...", "data": ... }`
- **文件存储**：上传文件默认保存在后端运行目录下的 `upload/`，可通过 `upload.dir` 修改。
