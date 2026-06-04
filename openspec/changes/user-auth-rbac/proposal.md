## Why

项目脚手架已搭建完成，数据库中已有 sys_user、sys_role、sys_user_role 表结构，但系统尚无任何认证与授权能力。用户无法注册、无法登录、无法区分角色权限。作为所有业务功能的前置依赖，必须首先实现完整的用户认证（Authentication）与基于角色的访问控制（RBAC Authorization），让四种角色（超级管理员、教师考官、财务管理员、学生考生）能够安全登录并访问各自权限范围内的功能。

## What Changes

- 实现用户注册接口（学生自助注册，管理员可创建任意角色用户）
- 实现用户登录接口（用户名+密码），返回 JWT Token
- 实现 JWT Token 签发、刷新、校验机制
- 实现 Spring Security 集成，基于 JWT 的无状态认证
- 实现基于角色的接口权限控制（RBAC），使用自定义注解标记接口权限
- 实现获取当前用户信息接口、修改密码接口
- 实现管理员用户管理（CRUD、启用/禁用、重置密码、分配角色）
- 前端实现登录页对接真实 API、Token 存储、路由权限守卫、动态菜单
- 初始化超级管理员账号（admin / admin123456）

## Capabilities

### New Capabilities
- `user-authentication`: 用户认证能力，包含注册、登录、JWT Token 管理、密码加密、当前用户信息
- `role-based-access-control`: 基于角色的访问控制，包含角色权限校验、接口鉴权注解、权限拦截
- `user-management`: 管理员用户管理能力，包含用户 CRUD、角色分配、状态管理、密码重置

### Modified Capabilities

（无已有 capability 被修改）

## Impact

- **后端**: 新增 Spring Security + JWT 依赖，新增 auth 模块（controller/service/dto）、security 配置、权限注解
- **数据库**: 新增 V6 迁移脚本插入默认管理员账号
- **前端**: 改造登录页对接真实 API，新增权限路由守卫、用户管理页面
- **API**: 新增 /api/auth/login, /api/auth/register, /api/auth/me, /api/admin/users 等接口
