# 🖥️ Quest-Cert Win10 部署手册

> 你已经安装了 **JDK 17** 和 **MySQL 8.0**，只需 3 步完成部署。
> 无需安装 Node.js 或其他额外软件。
> 预计用时：**5 分钟**
>
> 最新架构（v0.3.0+）：**一体化单 jar + 去 Docker + 超管后台配支付 + 系统内置备份**。

---

## 📦 部署包内容

项目根目录下的 `deploy-win10/` 文件夹即为完整部署包，可直接复制到目标电脑。

```
deploy-win10/
├── quest-cert.jar       ← 系统主程序（前端已内嵌，约 96MB）
├── application.yml       ← 配置文件（数据库密码、备份、服务器端口等）
├── start.bat             ← 双击启动
├── stop.bat              ← 双击停止
├── init-db.bat           ← 一键创建 quest_cert 数据库
├── sql/                 ← V1~V23 Flyway 迁移脚本备份（jar 内已内嵌，此目录仅备份用）
└── README.md            ← 本手册
```

> 🎉 **一个 jar 搞定一切**：前端 Vue 页面、后端 Spring Boot API、Swagger 文档，全在同一个进程里。不需要 Redis、Nginx、Docker。

---

## ✅ 前置条件

| 依赖 | 版本要求 | 检查方法 |
|------|---------|----------|
| JDK | 17+ | 打开 CMD，输入 `java -version`，看到 "17.x" 即 OK |
| MySQL | 8.0+ | 服务必须启动（`Win+R` → `services.msc` → 找 MySQL80） |
| mysqldump | 随 MySQL 附带 | 用于数据备份（见下方配置说明） |

**不需要**：Redis、Nginx、Node.js、Docker。

### mysqldump 加入 PATH（备份功能需要）

MySQL 默认安装目录：`C:\Program Files\MySQL\MySQL Server 8.0\bin\`

任选其一：

1. **推荐**：把这个 `bin\` 目录加到系统环境变量 PATH，然后重开命令行
2. **替代**：编辑 `application.yml`，把 `backup.mysqldump-path` 改成 `mysqldump.exe` 的绝对路径（用正斜杠）：
   ```yaml
   backup:
     mysqldump-path: C:/Program Files/MySQL/MySQL Server 8.0/bin/mysqldump.exe
   ```

验证：打开 CMD 输入 `mysqldump --version`，能看到版本号即成功。

---

## 🚀 三步部署

### 第 1 步：修改数据库密码

用**记事本**打开 `application.yml`，找到这一行：

```yaml
    password: root123456
```

改成**你的 MySQL root 密码**（比如安装时设的 `root123456`），保存关闭。

### 第 2 步：创建数据库

双击 `init-db.bat`，输入你的 MySQL 密码回车。

看到「数据库 quest_cert 已创建」即成功。

> 💡 也可以手动操作：打开 CMD → `mysql -u root -p` → 输入密码 → 执行 `CREATE DATABASE quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;` → `exit;`。
> 
> 🎉 **不需要手动导入任何 SQL 脚本**——首次启动时 Flyway 会自动执行 V1~V23 建表 + 创建默认管理员。

### 第 3 步：启动系统

双击 `start.bat`，等待命令行窗口出现：

```
Started QuestCertApplication in x.xx seconds
```

打开浏览器访问：**http://localhost:8080**

关闭窗口 = 停止服务。或双击 `stop.bat` 一键停。

---

## 🔐 登录信息

| 角色 | 入口地址 | 用户名 | 密码 | 管理员密钥 |
|------|---------|--------|------|-----------|
| 超级管理员 | http://localhost:8080/admin-login | admin | admin123456 | QC-ADMIN-2026-SECRET |
| 学生 | http://localhost:8080/login | 自行注册 | — | — |

> ⚠️ **首次登录后立即修改密码！** `QC-ADMIN-2026-SECRET` 在源码中出现过，生产环境务必通过数据库重设。

---

## 🛡️ 安全防护（已内置，无需额外配置）

| 机制 | 效果 |
|------|------|
| BCrypt 密码哈希 | strength=12，离线暴力破解成本极高 |
| 图形验证码 | 连续 3 次登录失败后，同一 IP 需填写验证码 |
| IP 封禁 | 同一 IP 在 10 分钟内失败 10 次，封禁 30 分钟 |
| 账号锁定 | 同一账号连续失败 5 次，锁定 30 分钟 |
| 登录审计 | 每次登录（成功/失败）写入 `sys_login_log` 表，含 IP、UA、时间、失败原因 |
| JWT 无状态 | token 过期时间 24 小时 |
| 管理员密钥 | BCrypt 哈希存储，不落明文 |

---

## 💾 数据备份（系统已内置，无需手动脚本）

### 自动备份

每天凌晨 3 点自动全库备份，输出到 `data\backup\` 目录，文件名格式：`quest_cert_YYYYMMDD_HHMMSS.sql`。默认保留最近 **7 份**，超出自动清理。

### 手动备份

登录超管后台 → 左侧菜单「**数据备份**」→ 点击「**立即备份**」。表格里可以**下载**或**删除**某条备份记录。

### 恢复数据（灾难恢复）

```cmd
mysql -u root -p quest_cert < data\backup\quest_cert_20260709_030000.sql
```

### 配置调整（application.yml）

```yaml
backup:
  enabled: true               # 关闭备份整个模块（包括 cron 和手动接口）
  dir: ./data/backup         # 输出目录
  cron: 0 0 3 * * ?         # cron 表达式（每天 3 点）；改成 0 0 */6 * * ? 就是每 6 小时
  keep: 7                    # 保留份数
  mysqldump-path:          # 留空走 PATH；Windows 若没加 PATH 就填绝对路径
```

---

## 💳 支付配置（超管后台操作，热重载生效）

> 🆕 v0.3.0 起，微信支付和支付宝的配置参数**改为在超管后台网页里填写**，不再写在 `application.yml` 里。保存后即时生效、无需重启。

开通步骤：

1. 用超级管理员登录 → 左侧菜单「**支付配置**」
2. 切到「微信支付」或「支付宝」标签页，打开启用开关，填写参数：

   **微信支付**需填：
   - AppID、商户号 MchID、APIv3 密钥、证书序列号、商户私钥（PEM 内容）、回调通知地址

   **支付宝**需填：
   - AppID、应用私钥（PEM）、支付宝公钥、网关地址、异步通知地址、同步跳转地址

3. 点「**保存并生效**」→ 系统即时重载对应支付 SDK。

页面顶部会显示两个渠道的实时生效状态（**已生效** / **未生效**）。

> 💡 密钥类字段在页面上以 `********` 脱敏显示。显示 `********` 表示「已配置未改动」，**留着不动即保留原值**；只有重新填写才会覆盖。
> ⚠️ 支付回调地址必须**公网可达**。本地测试请用 ngrok / frp 做内网穿透。
> ⚠️ 未配置或配置不全时，对应渠道下单会返回「未开通／未配置」提示（不影响余额支付与其他功能）。

---

## ⚠️ 常见问题

### 启动报 `Access denied for user 'root'@'localhost'`

`application.yml` 里的 `password` 不对，改成你正确的 MySQL 密码。

### 启动报 `Unknown database 'quest_cert'`

先双击 `init-db.bat` 建库。

### 启动报 `Flyway migration failed`

先在 MySQL 里手动执行 `DROP DATABASE quest_cert; CREATE DATABASE quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;`，然后重启。⚠️**注意：这会清空所有数据**——生产环境请先恢复 SQL 备份再操作。

### 8080 端口被占用

- 双击 `stop.bat` 停掉旧进程；或
- 改 `application.yml` 第 2 行 `port: 8080` 为 `9090`，然后用 http://localhost:9090 访问

### 浏览器打开后白屏

后端还没启动完，等命令行窗口出现 `Started` 字样后刷新页面。

### 浏览器打开是 API JSON 而不是页面

你可能访问了 `/api/xxx` 这类路径。请访问根路径 `http://localhost:8080/`。

### MySQL 服务没启动

按 `Win+R` → 输入 `services.msc` → 找到 `MySQL80` → 右键「启动」。

### 备份提示 "mysqldump 命令未找到"

看上面「mysqldump 加入 PATH」章节。要么加 PATH，要么在 `application.yml` 里填绝对路径。

### 忘记管理员密码

直连 MySQL 手动重置：

```sql
-- 新密码为 admin123456（BCrypt strength=12 哈希）
UPDATE sys_user
SET password = '$2a$12$K/NbGVrP5O/cYrBGpsiCM.hDPeokFed5xFcuCfn.Xj3cDE0IlTIGC',
    login_fail_count = 0,
    lock_until = NULL
WHERE username = 'admin';
```

### 想清除临时 IP 封禁

```sql
DELETE FROM sys_login_log WHERE ip = '<你的IP>';
-- 内存计数器随下次重启清零，或等 30 分钟自动过期
```

---

## 📋 系统功能一览

- ✅ 用户/角色/权限（超管 / 教师 / 财务 / 学生）
- ✅ 题库管理（单选 / 多选 / 判断 / 填空 / 简答，Excel 导入导出）
- ✅ 智能组卷 + 手动组卷 + 试卷预览
- ✅ 班级管理 + 定向发布考试
- ✅ 在线考试（防作弊：切屏检测、题目乱序、选项乱序）
- ✅ 自动阅卷 + 主观题人工阅卷
- ✅ 考试统计 + 错题本 + 成绩分析
- ✅ 钱包充值 + 付费考试 + 我的订单
- ✅ 微信 Native / 支付宝网站支付（超管后台配置，热重载生效）
- ✅ 财务总览 + 全部订单 + 交易流水 + 退款审核
- ✅ 系统操作日志 + 登录审计日志
- ✅ 数据备份（自动 + 手动 + 下载）
- ✅ 图形验证码 + IP 封禁 + 账号锁定
- ✅ API 文档：http://localhost:8080/swagger-ui.html

---

> 📖 源码仓库：`https://github.com/your-org/quest-cert.git`（请替换为你的实际仓库地址）。
> 📖 上云部署见 `ALIYUN_DEPLOY.md`，本地开发部署见 `LOCAL_DEPLOY.md`。