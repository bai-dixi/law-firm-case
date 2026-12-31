# law-firm-case

**律师事务所案件管理系统** · Spring Boot + Vue 3 全栈

> 前后端分离的案件管理项目：案件管理、状态机流转、费用 / 任务、文件上传下载、多条件分页。

## 功能

- 案件管理
- 费用 / 任务
- 文件上传下载
- 多条件分页
- 基于状态机（`STATUS_FLOW`）的案件状态流转

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 2.7 · MyBatis-Plus · JWT · BCrypt · MySQL 8 |
| 前端 | Vue 3 · Vite · Element Plus · Pinia |

## 实现要点

- **后端**：分层设计、统一 Result 响应、全局异常处理、JWT 拦截器、分页插件
- **前端**：axios 拦截器、路由守卫、Pinia 持久化
- **数据**：7 张表、11 项接口

## 验证

- `mvn package` / `npm build` 通过
- Python 脚本完成 11 项接口端到端联调（鉴权 / 401 / 状态流转）
- 解决中文 Windows 环境下 MySQL 导入 UTF-8 的 ERROR 1067 问题
