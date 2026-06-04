## Why

Quest-Cert 是一个认证在线考试与练习系统，需要从零搭建项目基础架构。当前仓库为空项目，没有任何代码、数据库设计或构建配置。在开发任何业务功能（题库、组卷、考试、收费等）之前，必须先建立完整的项目脚手架，包括前后端工程、数据库基础表、开发工具链和部署配置，为后续所有功能模块提供统一的技术基座。

## What Changes

- 初始化后端项目（Spring Boot 3 + Java 17），搭建标准分层架构（controller / service / mapper / entity / dto / config）
- 初始化前端项目（Vue 3 + Vite + TypeScript + Element Plus），搭建标准目录结构（views / components / router / store / api / utils）
- 设计并创建数据库核心基础表（用户表、角色表、用户角色关联表、操作日志表、系统配置表）
- 集成基础中间件：MyBatis-Plus（ORM）、Redis（缓存/Session）、Flyway（数据库迁移）
- 配置统一响应封装、全局异常处理、跨域配置、日志框架（Logback）
- 配置前端 Axios 请求封装、路由守卫、状态管理（Pinia）
- 提供 Docker Compose 一键开发环境（MySQL 8.0 + Redis + 后端 + 前端）
- 添加 .gitignore、README、EditorConfig、代码格式化配置

## Capabilities

### New Capabilities
- `backend-scaffold`: 后端 Spring Boot 项目脚手架，包含分层架构、统一响应、全局异常、日志、跨域等基础配置
- `frontend-scaffold`: 前端 Vue 3 项目脚手架，包含路由、状态管理、请求封装、UI 框架集成等基础配置
- `database-foundation`: 数据库基础设计，包含核心基础表（用户、角色、日志、配置）和迁移管理
- `dev-environment`: 开发环境配置，包含 Docker Compose 编排、环境变量管理、代码格式化规范

### Modified Capabilities

（无已有 capability，项目从零开始）

## Impact

- **代码**: 新增整个项目前后端代码结构，约 50+ 文件
- **数据库**: 创建 quest_cert 数据库，初始化 5 张核心基础表
- **依赖**: 引入 Spring Boot 3、MyBatis-Plus、Redis、Vue 3、Vite、Element Plus、Pinia、Axios 等
- **基础设施**: 新增 Docker Compose 文件，支持 MySQL 8.0 + Redis 本地环境
- **开发流程**: 建立统一的代码规范、目录规范、提交规范，后续所有功能模块基于此脚手架开发
