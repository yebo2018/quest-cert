## 1. 后端依赖与配置

- [x] 1.1 pom.xml 添加 Spring Security、jjwt (JWT) 依赖
- [x] 1.2 application.yml 添加 JWT 配置（secret、expiration）
- [x] 1.3 创建 V6__insert_default_admin.sql 迁移脚本（插入 admin 账号，BCrypt 密码）

## 2. JWT 工具与安全配置

- [x] 2.1 创建 JwtUtils 工具类（生成 Token、解析 Token、校验 Token、获取 Claims）
- [x] 2.2 创建 SecurityConfig 配置类（SecurityFilterChain，配置公开/保护路径，禁用 CSRF/Session）
- [x] 2.3 创建 JwtAuthenticationFilter（OncePerRequestFilter，解析请求头 Token，设置 SecurityContext）
- [x] 2.4 创建 @RequireRole 自定义注解和 RoleAuthInterceptor 拦截器（校验角色权限）
- [x] 2.5 创建 SecurityUtils 工具类（获取当前登录用户 ID/用户名/角色）

## 3. 认证模块（Auth）

- [x] 3.1 创建 LoginDTO、RegisterDTO、ChangePasswordDTO 请求对象
- [x] 3.2 创建 LoginVO（token, userInfo）、UserInfoVO 响应对象
- [x] 3.3 创建 SysUserMapper 接口（继承 BaseMapper）
- [x] 3.4 创建 SysRoleMapper、SysUserRoleMapper 接口
- [x] 3.5 创建 AuthService（login, register, getCurrentUser, changePassword, refreshToken）
- [x] 3.6 创建 AuthController（POST /auth/login, POST /auth/register, GET /auth/me, PUT /auth/password, POST /auth/refresh）

## 4. 用户管理模块（Admin）

- [x] 4.1 创建 UserQueryDTO（分页、关键字、状态过滤）、CreateUserDTO、UpdateUserDTO
- [x] 4.2 创建 UserPageVO 响应对象
- [x] 4.3 创建 UserService（分页查询、创建、更新、删除、状态切换、密码重置、角色分配）
- [x] 4.4 创建 UserController（GET/POST/PUT/DELETE /admin/users 系列接口，标注 @RequireRole）

## 5. 前端认证改造

- [x] 5.1 创建 api/auth.ts（login, register, getMe, changePassword 接口）
- [x] 5.2 改造 stores/user.ts（对接真实登录/登出/获取用户信息逻辑）
- [x] 5.3 改造 LoginView.vue（对接真实登录 API，错误提示）
- [x] 5.4 改造 router/index.ts 路由守卫（校验 Token 有效性，未登录跳转登录页）
- [x] 5.5 改造 DefaultLayout.vue（显示真实用户信息，退出登录清除 Token）

## 6. 前端用户管理页面

- [x] 6.1 创建 api/user.ts（用户管理 CRUD 接口）
- [x] 6.2 创建 views/admin/UserManagement.vue（用户列表、搜索、分页、状态切换、操作按钮）
- [x] 6.3 创建用户新增/编辑对话框组件（表单含用户名、密码、昵称、邮箱、手机号、角色选择）
- [x] 6.4 添加用户管理路由（/admin/users），仅 SUPER_ADMIN 可见
- [x] 6.5 更新 DefaultLayout.vue 侧边栏菜单（根据角色动态显示菜单项）

## 7. 集成测试

- [x] 7.1 重启后端验证：admin/admin123456 登录成功，返回 JWT Token
- [x] 7.2 验证前端完整登录流程：登录 → 获取用户信息 → 进入仪表盘 → 退出登录
