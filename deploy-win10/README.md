# Quest-Cert 认证考试系统 · Win10 一键部署包

> 版本：v0.3.0（一体化 · 安全加固 · 数据备份 · 微信支付宝支付）
> 打包时间：见 quest-cert.jar 文件时间戳
> 部署形态：单 jar 一体化（前端 + 后端 + 静态资源 同一进程）

---

## 📦 包内文件

```
deploy-win10/
├── quest-cert.jar       ← 系统主程序（前端已内嵌，无需另起 nginx）
├── application.yml      ← 配置文件（数据库密码、备份、支付等）
├── start.bat            ← 双击启动
├── stop.bat             ← 双击停止
├── init-db.bat          ← 一键创建 quest_cert 数据库
├── sql/                 ← V1 ~ V23 Flyway 迁移脚本（jar 内已内嵌，此目录仅备份用）
└── README.md            ← 本文件
```

---

## ✅ 前置条件

| 依赖 | 版本要求 | 说明 |
|------|---------|------|
| JDK  | 17+     | 推荐 Eclipse Temurin / Microsoft OpenJDK |
| MySQL| 8.0+    | 服务必须启动，root 账号能连本机 |
| mysqldump | 随 MySQL 附带 | 需能在命令行调用（用于数据备份，见下方说明） |

**不需要**：Redis、Nginx、Node.js、Docker（本部署包全部通过单 jar 提供）。

### mysqldump 加入 PATH（数据备份功能需要）

MySQL 默认安装目录：`C:\Program Files\MySQL\MySQL Server 8.0\bin\`

任选其一：
1. **推荐**：将上面这个 `bin\` 目录加进系统环境变量 PATH，然后重开命令行。
2. **替代**：编辑 `application.yml`，把 `backup.mysqldump-path` 改成 `mysqldump.exe` 的**绝对路径**（记得双反斜杠或用正斜杠）：
   ```yaml
   backup:
     mysqldump-path: C:/Program Files/MySQL/MySQL Server 8.0/bin/mysqldump.exe
   ```

验证：命令行执行 `mysqldump --version` 能看到版本号即成功。

---

## 🚀 三步部署

### 第 1 步：修改数据库密码

用记事本打开 `application.yml`，找到 `password:` 那行，改成你的 MySQL root 密码，保存。

### 第 2 步：创建数据库

双击 `init-db.bat`，输入 MySQL root 密码回车。

看到"数据库 quest_cert 已创建"即成功。表结构无需手动导入 —— Flyway 会在首次启动时自动执行 V1 ~ V23 建表 + 建默认管理员。

### 第 3 步：启动系统

双击 `start.bat`。等到窗口出现：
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

**⚠️ 生产环境务必修改：**
1. 登录后立即改 admin 密码
2. 密钥 `QC-ADMIN-2026-SECRET` 在源代码中出现过，请连 MySQL 后重设：
   ```sql
   -- 生成新哈希（strength=12）：可用 https://bcrypt.online/ 或后端启动时的 BCryptPasswordEncoder
   UPDATE sys_admin_secret SET secret_key = '<新的BCrypt哈希>' WHERE id = 1;
   ```

---

## 🛡️ 安全防护（已内置，无需额外配置）

| 机制 | 效果 |
|------|------|
| BCrypt 密码哈希 | strength=12，离线爆破成本高 |
| 图形验证码 | 连续 3 次登录失败后，同一 IP 的登录请求要求填验证码 |
| IP 封禁 | 同一 IP 10 分钟内失败 10 次，封 30 分钟 |
| 账号锁定 | 同账号 5 次失败，锁定该账号 30 分钟 |
| 登录审计 | 每次登录（成功/失败）都写 `sys_login_log` 表，含 IP/UA/时间/失败原因 |
| JWT 无状态 | 关闭 Session，token 过期 24 小时 |
| 管理员密钥 | 已 BCrypt 哈希存储，不落明文 |

---

## 💾 数据备份

**自动备份**：每天凌晨 3 点自动全库备份，输出到 `data\backup\` 目录，命名 `quest_cert_YYYYMMDD_HHMMSS.sql`。默认保留最近 7 份，超出自动清理。

**手动备份**：
- 登录管理员账号 → 左侧菜单"数据备份" → 点击"立即备份"
- 表格里可"下载"（保存到本地）或"删除"某条备份记录

**恢复数据**（灾难恢复场景）：
```bash
# 命令行
mysql -u root -p quest_cert < data\backup\quest_cert_YYYYMMDD_HHMMSS.sql
```

**配置调整**（application.yml）：
```yaml
backup:
  enabled: true          # 关闭备份功能整个模块（含 cron 和手动接口）
  dir: ./data/backup     # 输出目录
  cron: 0 0 3 * * ?      # 自动备份 cron（每日 3 点）；改成 0 0 */6 * * ? 就是每 6 小时一次
  keep: 7                # 保留份数
```

---

## 💳 支付配置（微信 / 支付宝，可选）

> 🆕 v0.3.0 起，支付参数**改为在后台由超级管理员配置**，不再写在 `application.yml` 里。
> 保存后立即生效、无需重启；密钥类字段在页面上以 `********` 脱敏显示。

开通步骤：

1. 用**超级管理员**账号登录 → 左侧菜单 **「支付配置」**
2. 切到「微信支付」或「支付宝」标签页，打开启用开关，填写：
   - **微信**：AppID、商户号 MchID、APIv3 密钥、证书序列号、商户私钥(PEM 内容)、回调通知地址
   - **支付宝**：AppID、应用私钥(PEM)、支付宝公钥、网关地址、异步通知地址、同步跳转地址
3. 点「保存并生效」——系统即时重载对应支付 SDK

页面顶部会显示两个渠道的实时生效状态（微信/支付宝：已生效 / 未生效）。

> 💡 密钥字段显示为 `********` 时表示"已配置未改动"，**留着不动即可保留原值**；只有重新填写才会覆盖。
> ⚠️ 支付回调地址必须**公网可达**。本地测试建议用 ngrok / frp 等内网穿透。
> ⚠️ 未配置或配置不全时，对应渠道下单会返回"未开通/未配置"（不影响余额支付与其它功能）。

---

## ⚠️ 常见问题

### Q1: 启动时报 `Access denied for user 'root'`
`application.yml` 里的 `password` 不对，改成正确的 MySQL 密码。

### Q2: 启动时报 `Unknown database 'quest_cert'`
先双击 `init-db.bat` 建库。

### Q3: 启动时报 `Flyway migration failed`
先在 MySQL 里手动 `DROP DATABASE quest_cert; CREATE DATABASE quest_cert ...`，然后重启 start.bat 让 Flyway 从零重跑。**注意会丢数据**——生产环境请先手动恢复 SQL 备份。

### Q4: 8080 端口被占用
- 双击 `stop.bat` 停旧进程；或
- 改 `application.yml` 的 `server.port: 8080` 为 `9090` 或其他。

### Q5: 浏览器打开是 API JSON 而非页面
你可能访问了 `/api/xxx`。请访问根路径 `http://localhost:8080/`。

### Q6: 备份提示"mysqldump 命令未找到"
看上面「mysqldump 加入 PATH」章节。

### Q7: 忘记管理员密码
直连 MySQL 手动重置：
```sql
-- 新密码为 admin123456（BCrypt strength=12）
UPDATE sys_user 
SET password = '$2a$12$K/NbGVrP5O/cYrBGpsiCM.hDPeokFed5xFcuCfn.Xj3cDE0IlTIGC',
    login_fail_count = 0, 
    lock_until = NULL
WHERE username = 'admin';
```

### Q8: 想清除临时封 IP
```sql
DELETE FROM sys_login_log WHERE ip = '<你的IP>';
-- 内存计数器随下次启动清零，或等 30 分钟自动过期
```

---

## 📋 系统功能一览

- ✅ 用户/角色/权限（超管/教师/财务/学生）
- ✅ 题库管理（单选/多选/判断/填空/简答，Excel 导入导出）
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

## 📞 生产环境建议

- 修改 JWT secret（`application.yml` 里 `jwt.secret`），换成随机长字符串
- 修改管理员密钥（`sys_admin_secret` 表）
- MySQL root 密码用强密码，考虑单独建 quest_cert 专用账号并授限权限
- 建议在前面挂 Nginx 反代 + HTTPS
- 备份目录 `data\backup` 建议定期同步到外部存储（NAS / OSS）
- 想删备份可到管理端 UI 或直接删磁盘 + 清 `sys_backup_record` 记录

生产/云上部署详见项目 `docs/` 目录（ALIYUN_DEPLOY / DOCKER_DEPLOY / LOCAL_DEPLOY）。
