# Quest-Cert 认证在线考试与练习系统

Quest-Cert 是一个功能完善的在线认证考试系统，支持题库管理、智能组卷、在线考试、自动阅卷、成绩统计、收缴费管理等核心功能。适用于学校教学测评、企业内部考核、培训机构付费刷题、有偿模拟考试等场景。

## 技术栈

### 后端
- **Java 17** + **Spring Boot 3.2.x**
- **MyBatis-Plus** — ORM 框架
- **Redis** — 缓存与会话管理
- **MySQL 8.0** — 关系型数据库
- **Flyway** — 数据库版本迁移

### 前端
- **Vue 3** (Composition API) + **TypeScript**
- **Vite 5** — 构建工具
- **Element Plus** — UI 组件库
- **Pinia** — 状态管理
- **Vue Router** — 路由管理
- **Axios** — HTTP 请求

### 基础设施
- **Docker** + **Docker Compose** — 容器化部署

## 快速启动

### 前置条件

- Docker & Docker Compose
- JDK 17+ (本地开发)
- Node.js 18+ (本地开发)
- Maven 3.8+ (本地开发)

### 方式一：Docker Compose 一键启动

```bash
# 复制环境变量配置
cp .env.example .env

# 启动全部服务
docker-compose up -d
```

访问：
- 前端：http://localhost:5173
- 后端 API：http://localhost:8080/api

### 方式二：本地开发

```bash
# 1. 启动基础设施（MySQL + Redis）
docker-compose -f docker-compose.dev.yml up -d

# 2. 启动后端
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 3. 启动前端
cd frontend
npm install
npm run dev
```

## 项目结构

```
quest-cert/
├── backend/                  # Spring Boot 后端
│   ├── src/main/java/com/questcert/
│   │   ├── config/           # 配置类
│   │   ├── common/           # 公共模块（响应封装、异常、工具）
│   │   └── modules/          # 业务模块
│   ├── src/main/resources/
│   │   ├── db/migration/     # Flyway 迁移脚本
│   │   └── application.yml   # 配置文件
│   └── pom.xml
├── frontend/                 # Vue 3 前端
│   ├── src/
│   │   ├── api/              # 接口请求
│   │   ├── components/       # 公共组件
│   │   ├── layouts/          # 布局组件
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # Pinia 状态管理
│   │   ├── utils/            # 工具函数
│   │   └── views/            # 页面组件
│   ├── vite.config.ts
│   └── package.json
├── docker-compose.yml        # 全栈 Docker 编排
├── docker-compose.dev.yml    # 开发基础设施
├── .env.example              # 环境变量模板
└── README.md
```

## 开发规范

- **Git 提交**: 使用 Conventional Commits (feat/fix/docs/refactor/...)
- **后端代码风格**: 4 空格缩进，遵循阿里 Java 编码规范
- **前端代码风格**: 2 空格缩进，ESLint + Prettier 自动格式化
- **数据库迁移**: 所有 schema 变更通过 Flyway 脚本管理，命名规范 `V{n}__{description}.sql`

## 系统角色

| 角色 | 说明 |
|------|------|
| 超级管理员 | 系统配置、权限管理、财务总览 |
| 教师考官 | 题库维护、组卷、发布考试、阅卷 |
| 财务管理员 | 订单管理、收费统计、对账 |
| 学生考生 | 参加考试、查看成绩、在线缴费 |

## License

MIT
