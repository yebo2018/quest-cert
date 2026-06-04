## 1. 项目根目录与工程配置

- [x] 1.1 创建根目录 .gitignore（覆盖 backend/frontend/IDE/env/build output）
- [x] 1.2 创建 .editorconfig（Java 4-space, Vue/TS/JSON 2-space, UTF-8, LF）
- [x] 1.3 创建 .env.example 环境变量模板文件
- [x] 1.4 创建 README.md（项目概述、技术栈、快速启动指南、目录结构说明）

## 2. 后端项目初始化

- [x] 2.1 创建 backend/ 目录及 Maven pom.xml（Spring Boot 3.2.x + Java 17，含 spring-boot-starter-web, mybatis-plus, redis, flyway, validation, lombok 等依赖）
- [x] 2.2 创建主启动类 QuestCertApplication.java 及 application.yml / application-dev.yml 配置文件
- [x] 2.3 创建包结构：config/, common/result/, common/exception/, common/utils/, modules/

## 3. 后端基础设施代码

- [x] 3.1 实现统一响应封装 Result<T> 类（code, message, data 三字段 + 静态工厂方法）
- [x] 3.2 实现 BusinessException 自定义业务异常类（含 code 和 message）
- [x] 3.3 实现 GlobalExceptionHandler（@RestControllerAdvice，处理 ValidationException、BusinessException、RuntimeException）
- [x] 3.4 配置 CORS（CorsConfig，开发环境允许 localhost:5173）
- [x] 3.5 配置 Logback（logback-spring.xml，dev 控制台 DEBUG，prod 文件按日轮转）
- [x] 3.6 配置 MyBatis-Plus（分页插件 MybatisPlusConfig、自动填充 create_time/update_time 的 MetaObjectHandler、逻辑删除配置）
- [x] 3.7 配置 Redis（RedisConfig，自定义 RedisTemplate 序列化为 JSON）
- [x] 3.8 创建一个 /api/health 健康检查接口，返回统一响应格式，验证后端启动正常

## 4. 数据库迁移脚本

- [x] 4.1 创建 V1__create_sys_user.sql（sys_user 表，含 username unique 约束、逻辑删除、时间戳字段）
- [x] 4.2 创建 V2__create_sys_role.sql（sys_role 表，并 INSERT 四个初始角色：SUPER_ADMIN, TEACHER, FINANCE, STUDENT）
- [x] 4.3 创建 V3__create_sys_user_role.sql（sys_user_role 关联表，含 user_id + role_id 唯一索引）
- [x] 4.4 创建 V4__create_sys_operation_log.sql（sys_operation_log 操作日志表）
- [x] 4.5 创建 V5__create_sys_config.sql（sys_config 系统配置表，并 INSERT 默认配置：site_name, payment_enabled）

## 5. 后端基础实体类

- [x] 5.1 创建 BaseEntity 公共基类（id, createTime, updateTime, deleted 字段 + MyBatis-Plus 注解）
- [x] 5.2 创建 SysUser, SysRole, SysUserRole, SysOperationLog, SysConfig 实体类（继承 BaseEntity）

## 6. 前端项目初始化

- [x] 6.1 使用 Vite 初始化 Vue 3 + TypeScript 项目到 frontend/ 目录，配置 package.json 基础信息
- [x] 6.2 安装核心依赖：vue-router, pinia, axios, element-plus, unplugin-vue-components, unplugin-auto-import
- [x] 6.3 安装开发依赖：eslint, prettier, @typescript-eslint/parser, eslint-plugin-vue, eslint-config-prettier
- [x] 6.4 创建 src/ 目录结构：api/, assets/, components/, layouts/, router/, stores/, utils/, views/

## 7. 前端基础配置

- [x] 7.1 配置 vite.config.ts（Element Plus 自动导入插件、开发服务器端口 5173、/api 代理到 localhost:8080）
- [x] 7.2 配置 tsconfig.json（路径别名 @ → src/，严格模式）
- [x] 7.3 配置 ESLint + Prettier（.eslintrc.cjs, .prettierrc，添加 npm scripts: lint, format）

## 8. 前端核心模块

- [x] 8.1 实现 Axios 请求封装 utils/request.ts（baseURL, timeout, 请求拦截器添加 token, 响应拦截器处理错误/401 跳转）
- [x] 8.2 配置 Vue Router（router/index.ts，定义 /login 路由和 / 主布局路由，添加路由守卫占位）
- [x] 8.3 配置 Pinia store（stores/user.ts，定义 token, userInfo 状态和 setToken, clearAuth actions）
- [x] 8.4 创建基础布局组件 layouts/DefaultLayout.vue（侧边栏 + 顶栏 + 内容区占位）
- [x] 8.5 创建 views/login/LoginView.vue 登录页占位（基础表单 UI，无实际逻辑）
- [x] 8.6 创建 views/dashboard/DashboardView.vue 仪表盘占位页
- [x] 8.7 更新 App.vue 和 main.ts 入口文件，集成 router + pinia + element-plus

## 9. Docker 与开发环境

- [x] 9.1 创建 backend/Dockerfile（多阶段构建：Maven 编译 + JDK 17 运行）
- [x] 9.2 创建 frontend/Dockerfile（Node 构建 + Nginx 运行）
- [x] 9.3 创建 docker-compose.yml（MySQL 8.0 + Redis 7 + backend + frontend 全栈编排，含 volume 持久化）
- [x] 9.4 创建 docker-compose.dev.yml（仅 MySQL + Redis 基础设施服务，用于本地开发）

## 10. 集成验证

- [x] 10.1 验证后端可独立启动（连接 MySQL + Redis），Flyway 自动建表，/api/health 接口正常返回
- [x] 10.2 验证前端可独立启动（npm run dev），页面正常渲染，代理请求到后端正常
- [x] 10.3 验证 docker-compose.dev.yml 可一键启动 MySQL + Redis 基础设施
