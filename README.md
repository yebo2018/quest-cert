# Quest-Cert 认证在线考试与练习系统

Quest-Cert 是一个功能完善的在线认证考试系统，支持题库管理、智能组卷、在线考试、自动阅卷、成绩统计、收缴费管理等核心功能。适用于学校教学测评、企业内部考核、培训机构付费刷题、有偿模拟考试等场景。

## 技术栈

### 后端
- **Java 17** + **Spring Boot 3.2.x**
- **MyBatis-Plus** — ORM 框架
- **MySQL 8.0** — 关系型数据库
- **Flyway** — 数据库版本迁移

> 认证采用无状态 JWT，无需 Redis 等会话存储。前端已打包内嵌进后端 jar，**整个系统就是一个 jar + 一个 MySQL**，无需任何容器或额外中间件。

### 前端
- **Vue 3** (Composition API) + **TypeScript**
- **Vite 5** — 构建工具
- **Element Plus** — UI 组件库
- **Pinia** — 状态管理
- **Vue Router** — 路由管理
- **Axios** — HTTP 请求

## 部署方式

系统采用**单进程一体化**架构：后端 jar 已内嵌前端页面，运行时只需 **1 个 jar + 1 个 MySQL**，无需 Nginx、Redis、Docker 等任何额外组件。

### 方式一：Windows 一键部署包（推荐，面向非技术用户）

`deploy-win10/` 目录（或发布的 `deploy-win10.zip`）是开箱即用的部署包，只需装好 MySQL + JDK 17，然后：

```
1. 解压 deploy-win10.zip
2. 双击 init-db.bat      —— 创建 quest_cert 数据库
3. 双击 start.bat        —— 启动系统（首次启动 Flyway 自动建表）
4. 浏览器打开 http://localhost:8080
```

详见 [`deploy-win10/README.md`](deploy-win10/README.md)（含 MySQL 安装、JDK 配置、防火墙、数据备份、生产安全建议等完整说明）。

### 方式二：Linux / 服务器部署（直接跑 jar）

```bash
# 前置：已安装 JDK 17+ 和 MySQL 8.0，并建好空库 quest_cert
# 1. 打包（在有 JDK+Maven+Node 的机器上执行一次即可）
cd backend && ./mvnw clean package -DskipTests
# 产物：backend/target/quest-cert-0.1.0-SNAPSHOT.jar（已内嵌前端）

# 2. 运行（生产务必用环境变量注入密钥，切勿用默认值）
# JWT_SECRET 用 openssl rand -base64 48 生成一段随机串后填入
export JWT_SECRET="替换成openssl随机生成的长字符串"
export MYSQL_HOST=localhost MYSQL_PORT=3306
export MYSQL_DATABASE=quest_cert MYSQL_USERNAME=root MYSQL_PASSWORD="你的MySQL密码"
java -jar target/quest-cert-0.1.0-SNAPSHOT.jar

# 访问 http://<服务器IP>:8080
```

首次启动 Flyway 会自动执行全部迁移建表并初始化默认管理员。更多云部署细节见 [`docs/`](docs/) 目录。

### 方式三：本地开发

```bash
# 1. 建好空库 quest_cert（MySQL 8.0）
# 2. 启动后端（已内置前端静态资源，dev profile）
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# 访问 http://localhost:8080

# 3.（可选）前端热更新：单独起 Vite dev server
cd frontend
npm install
npm run dev   # http://localhost:5173，vite 代理 /api 到后端 8080
```

> 如你确有容器化需求，可基于 `backend/target/*.jar` 自行编写 Dockerfile；本项目默认不提供、也不依赖 Docker，以降低非技术用户的部署门槛。

## 关键端点

- 应用（前端 + 后台）：http://localhost:8080
- 后端 API：http://localhost:8080/api
- 接口文档：http://localhost:8080/api/swagger-ui.html

## 项目结构

```
quest-cert/
├── backend/                  # Spring Boot 后端（打包后内嵌前端，一个 jar 跑全栈）
│   ├── src/main/java/com/questcert/
│   │   ├── config/           # 配置类（安全、SPA 路由、JWT、备份等）
│   │   ├── common/           # 公共模块（响应封装、异常、工具、校验注解）
│   │   └── modules/          # 业务模块（题库/组卷/考试/支付/系统等）
│   ├── src/main/resources/
│   │   ├── db/migration/     # Flyway 迁移脚本 V1..Vn
│   │   ├── static/           # 前端构建产物（打包时内嵌）
│   │   └── application.yml   # 配置文件
│   └── pom.xml
├── frontend/                 # Vue 3 前端源码
│   └── src/{api,components,layouts,router,stores,utils,views}
├── deploy-win10/             # Windows 一键部署包（jar + 脚本 + SQL + 手册）
├── docs/                     # 各环境部署文档（本地/阿里云/Win10/小程序）
├── miniprogram/              # 微信小程序端
├── openspec/                 # 需求与设计规格（历史归档）
└── README.md
```

## 开发规范

- **Git 提交**: 使用 Conventional Commits (feat/fix/docs/refactor/...)
- **后端代码风格**: 4 空格缩进，遵循阿里 Java 编码规范
- **前端代码风格**: 2 空格缩进，ESLint + Prettier 自动格式化
- **数据库迁移**: 所有 schema 变更通过 Flyway 脚本管理，命名规范 `V{n}__{description}.sql`

## 支付对接

微信支付、支付宝已对接，采用**数据库动态配置**：无需改代码/配置文件，超级管理员在「后台 → 支付配置」页填写 AppID / 商户号 / 密钥并启用即可生效（密钥在页面脱敏显示）。未配置时对应渠道自动视为「未启用」。

## 系统角色

| 角色 | 说明 |
|------|------|
| 超级管理员 | 系统配置、支付配置、权限管理、财务总览、数据备份 |
| 教师考官 | 题库维护、组卷、发布考试、阅卷 |
| 财务管理员 | 订单管理、收费统计、对账 |
| 学生考生 | 参加考试、查看成绩、在线缴费 |

## License

MIT
