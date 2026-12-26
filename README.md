# law-firm-case · 律师事务所案件管理系统

**全栈项目** · Spring Boot 2.7 · MyBatis-Plus · JWT · BCrypt · Vue 3 · Vite · Element Plus · Pinia · MySQL 8

## 特性

- 后端：分层设计、统一 Result 响应、全局异常处理、JWT 拦截器与分页插件
- 前端：axios 拦截器、路由守卫、Pinia 持久化
- 基于状态机（`STATUS_FLOW`）实现案件流转：案件管理、费用 / 任务、文件上传下载、多条件分页
- 覆盖 7 张表、11 项接口

## 验证

- `mvn package` / `npm build` 通过
- 编写 Python 脚本完成 11 项接口端到端联调（鉴权 / 401 / 状态流转）
- 解决中文 Windows 环境中 MySQL 导入 UTF-8 的 ERROR 1067
