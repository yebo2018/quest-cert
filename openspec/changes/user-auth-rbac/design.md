## Context

Quest-Cert 项目脚手架已完成，数据库基础表（sys_user, sys_role, sys_user_role）已就绪。后端已有统一响应封装、全局异常处理、MyBatis-Plus 配置。前端已有 Axios 封装（含 401 拦截）、路由守卫占位、Pinia user store 占位。本次需要在此基础上实现完整的认证授权体系。

系统四种角色权限边界：
- SUPER_ADMIN: 全部权限
- TEACHER: 题库、组卷、考试、阅卷相关
- FINANCE: 订单、财务相关
- STUDENT: 考试、个人中心相关

## Goals / Non-Goals

**Goals:**
- JWT 无状态认证，Token 有效期 24 小时，支持刷新
- 密码 BCrypt 加密存储
- 基于角色的接口级权限控制，使用自定义 @RequireRole 注解
- 管理员可 CRUD 用户、分配角色、重置密码
- 学生可自助注册（默认 STUDENT 角色）
- 前端实现完整登录流程、Token 管理、权限路由

**Non-Goals:**
- 不实现细粒度的菜单/按钮级权限（后续迭代）
- 不实现 OAuth2 / 第三方登录
- 不实现短信/邮箱验证码
- 不实现 Token 黑名单（简单方案，过期即失效）

## Decisions

### 1. 认证方案：JWT (JSON Web Token)

**选择**: 自签 JWT，存储在前端 localStorage，请求头 Bearer Token 方式传递

**理由**:
- 无状态，后端不需要维护 Session，利于水平扩展
- 与 Spring Security 集成方便
- 前后端分离场景标准方案

**替代方案**:
- Session + Redis: 有状态，需要额外存储，但更安全（可主动失效）
- OAuth2: 过重，不适合当前单体架构

### 2. 权限框架：Spring Security 6

**选择**: Spring Security 6 + 自定义 JWT Filter

**理由**:
- Spring Boot 3 官方安全框架，社区支持好
- SecurityFilterChain 配置简洁
- 支持方法级别的权限注解

### 3. 角色权限模型：RBAC Level 0

**选择**: 用户-角色直接关联，角色决定接口访问权限，不引入权限表

**理由**:
- 系统只有 4 种固定角色，无需动态权限配置
- 简单高效，通过 @RequireRole 注解在 Controller 层控制
- 后续如需细粒度权限，可扩展为 RBAC Level 1（引入权限表）

### 4. 密码存储：BCrypt

**选择**: BCryptPasswordEncoder (strength=10)

**理由**: Spring Security 默认推荐，彩虹表无法破解，自带盐值

### 5. API 路径设计

```
公开接口（无需认证）:
  POST /api/auth/login          - 登录
  POST /api/auth/register       - 学生注册

认证接口（需 Token）:
  GET  /api/auth/me             - 获取当前用户信息
  PUT  /api/auth/password       - 修改密码
  POST /api/auth/refresh        - 刷新 Token

管理接口（需 SUPER_ADMIN）:
  GET    /api/admin/users       - 用户列表（分页）
  POST   /api/admin/users       - 创建用户
  PUT    /api/admin/users/{id}  - 更新用户
  DELETE /api/admin/users/{id}  - 删除用户（逻辑删除）
  PUT    /api/admin/users/{id}/status   - 启用/禁用
  PUT    /api/admin/users/{id}/password - 重置密码
  PUT    /api/admin/users/{id}/roles    - 分配角色
```

## Risks / Trade-offs

| Risk | Mitigation |
|------|------------|
| JWT 无法主动失效（用户被禁用后 Token 仍有效） | Token 有效期设为 24h；关键操作增加用户状态二次校验 |
| localStorage 存 Token 有 XSS 风险 | 前端做好输入过滤；后续可改为 HttpOnly Cookie |
| 单一 Token 无 Refresh Token | 简化方案，24h 过期后重新登录；后续可加 Refresh Token |
