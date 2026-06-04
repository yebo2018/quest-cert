## Context

Quest-Cert 是一个认证在线考试与练习系统，当前仓库为空项目。本次 change 的目标是从零搭建项目脚手架，为后续所有业务功能模块（题库、组卷、考试、收费等）提供统一的技术基座。

系统面向培训机构、学校、企业等场景，需要支持多角色（超级管理员、教师考官、财务管理员、学生考生），支持大规模并发在线考试，同时具备收缴费商业化能力。

当前约束：
- 团队开发，需要统一的代码规范和目录规范
- 需要快速搭建、易部署、易维护
- 后续功能迭代频繁，架构需预留扩展性

## Goals / Non-Goals

**Goals:**
- 建立前后端分离的标准项目结构，后续开发者可直接在此基础上编写业务代码
- 提供完整的数据库迁移管理方案，确保 schema 变更可追溯、可回滚
- 配置统一的请求/响应规范，减少后续开发中的重复工作
- 一键启动本地开发环境，降低新成员上手门槛
- 建立核心基础表（用户、角色、权限关联、日志、系统配置），为用户认证模块做准备

**Non-Goals:**
- 不实现具体的业务功能（登录认证、题库 CRUD 等属于后续 change）
- 不做生产级部署配置（K8s、CI/CD 等后续补充）
- 不实现完整的 RBAC 鉴权逻辑（仅建表，逻辑在 user-auth-rbac change 中实现）
- 不集成支付相关配置（属于 payment-system change）

## Decisions

### 1. 后端技术栈：Spring Boot 3 + Java 17

**选择**: Spring Boot 3.2.x + Java 17 + Maven

**理由**:
- Spring Boot 3 是当前 LTS 版本，生态成熟，文档丰富
- Java 17 LTS 长期支持，性能优于 Java 8/11
- Maven 相比 Gradle 在国内 Java 团队中普及度更高，学习成本低

**替代方案**:
- Gradle：构建速度更快，但 DSL 学习曲线高
- Spring Boot 2.7：即将 EOL，不推荐新项目使用
- Go/Node.js：团队技术栈为 Java，无切换必要

### 2. 前端技术栈：Vue 3 + Vite + TypeScript + Element Plus

**选择**: Vue 3 Composition API + Vite 5 + TypeScript + Element Plus + Pinia

**理由**:
- Vue 3 Composition API 更利于逻辑复用和 TypeScript 集成
- Vite 开发体验远优于 Webpack（HMR 毫秒级热更新）
- Element Plus 是最成熟的 Vue 3 后台 UI 库，组件丰富
- Pinia 是 Vue 官方推荐的状态管理方案，轻量且类型安全

**替代方案**:
- React + Ant Design：同样优秀，但 Vue 在国内后台系统中更主流
- Webpack：成熟但慢，新项目没有理由选择
- Vuex：已被 Pinia 取代

### 3. ORM：MyBatis-Plus

**选择**: MyBatis-Plus 3.5.x

**理由**:
- 在 MyBatis 基础上增强，零侵入，保留 SQL 灵活性
- 内置代码生成器、分页插件、乐观锁、逻辑删除等
- 国内 Java 项目使用率最高，社区活跃

**替代方案**:
- JPA/Hibernate：对复杂 SQL 控制力不够，考试系统有大量统计查询
- 纯 MyBatis：样板代码太多，开发效率低

### 4. 数据库迁移：Flyway

**选择**: Flyway

**理由**:
- 与 Spring Boot 无缝集成，启动时自动执行迁移
- 版本化管理 SQL 脚本，团队协作不冲突
- 支持回滚和基线

**替代方案**:
- Liquibase：功能更丰富但配置复杂
- 手动 SQL：不可追溯、不可重复执行

### 5. 缓存/会话：Redis

**选择**: Redis 7.x

**理由**:
- 后续用户认证需要 Session / Token 缓存
- 考试场景需要缓存考生答题进度（防掉线）
- 收费场景需要分布式锁防止重复下单

### 6. 项目目录结构：单仓前后端分离

**选择**: 单 Git 仓库，顶级目录分为 `backend/` 和 `frontend/`

**理由**:
- 项目规模适中，单仓管理简单，无需维护多仓同步
- Docker Compose 统一编排更方便
- 后续如需拆分可随时迁移

**结构**:
```
quest-cert/
├── backend/                # Spring Boot 后端
│   ├── src/main/java/com/questcert/
│   │   ├── config/         # 配置类
│   │   ├── common/         # 公共模块（响应封装、异常、工具等）
│   │   ├── modules/        # 业务模块（后续按 user/exam/paper 等拆分）
│   │   └── QuestCertApplication.java
│   ├── src/main/resources/
│   │   ├── db/migration/   # Flyway 迁移脚本
│   │   ├── application.yml
│   │   └── application-dev.yml
│   └── pom.xml
├── frontend/               # Vue 3 前端
│   ├── src/
│   │   ├── api/            # 接口请求
│   │   ├── assets/         # 静态资源
│   │   ├── components/     # 公共组件
│   │   ├── layouts/        # 布局组件
│   │   ├── router/         # 路由
│   │   ├── stores/         # Pinia 状态管理
│   │   ├── utils/          # 工具函数
│   │   ├── views/          # 页面组件
│   │   ├── App.vue
│   │   └── main.ts
│   ├── index.html
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── package.json
├── docker-compose.yml
├── .gitignore
├── .editorconfig
└── README.md
```

### 7. 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

错误响应:
```json
{
  "code": 40001,
  "message": "参数校验失败",
  "data": null
}
```

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| Spring Boot 3 + Java 17 对部署服务器 JDK 版本有要求 | Docker 镜像内置 JDK 17，不依赖宿主机环境 |
| 单仓结构在团队规模扩大后可能引起合并冲突 | 目录隔离清晰，前后端独立开发；如需拆分，结构已为此预留 |
| Flyway 迁移脚本一旦执行不可修改 | 严格命名规范（V{版本}__{描述}.sql），开发环境可 clean 重来 |
| Redis 增加了本地开发依赖 | Docker Compose 一键拉起，无需手动安装 |
| Element Plus 风格较固定，后续定制可能有限 | 通过 CSS 变量和主题配置满足基本定制需求 |

## Open Questions

- 是否需要在初始阶段集成 Swagger/OpenAPI 文档？（建议集成，便于前后端对接）
- 是否需要配置 Prettier/ESLint 的 Git hooks（husky + lint-staged）？（建议配置，保证代码质量）
- 后续是否考虑微服务拆分？（当前单体足够，预留模块化结构即可）
