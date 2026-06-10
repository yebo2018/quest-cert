# Quest-Cert 认证考试系统 - Win10 部署包

## 📦 包内文件说明

```
deploy-win10/
├── quest-cert.jar      ← 系统主程序（前后端一体）
├── application.yml     ← 配置文件（需修改数据库密码）
├── start.bat           ← 双击启动系统
├── stop.bat            ← 双击停止系统
├── init-db.bat         ← 一键创建数据库
├── sql/                ← 数据库脚本备份（自动执行，无需手动）
└── README.md           ← 本文件
```

---

## 🚀 三步部署

### 前提条件
- ✅ 已安装 JDK 17（你已有）
- ✅ 已安装 MySQL 8（你已有）
- ✅ MySQL 服务正在运行

### 第一步：修改数据库密码

用记事本打开 `application.yml`，找到第 15 行：

```yaml
    password: root123456
```

改为 **你的 MySQL root 密码**，保存。

### 第二步：创建数据库

双击 `init-db.bat`，按提示输入 MySQL 密码。

或者手动执行：
```sql
mysql -u root -p
CREATE DATABASE quest_cert DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
exit;
```

### 第三步：启动系统

双击 `start.bat`，等待出现：
```
Started QuestCertApplication in xx seconds
```

然后打开浏览器访问：**http://localhost:8080**

---

## 🔐 登录信息

| 角色 | 地址 | 用户名 | 密码 | 密钥 |
|------|------|--------|------|------|
| 管理员 | http://localhost:8080/admin-login | admin | admin123456 | QC-ADMIN-2026-SECRET |
| 学生 | http://localhost:8080 | 自行注册 | — | — |

---

## ⚠️ 常见问题

### Q: 启动报 "Access denied"
改 `application.yml` 里的 `password` 为正确的 MySQL 密码

### Q: 启动报 "Unknown database"
先运行 `init-db.bat` 或手动创建数据库

### Q: 端口 8080 被占用
- 双击 `stop.bat` 停止旧进程
- 或改 `application.yml` 第 2 行 `port: 8080` 为其他端口如 `9090`

### Q: 浏览器打开空白
等后端完全启动后（看到 `Started` 字样）再刷新页面

### Q: MySQL 未启动
- 按 `Win+R` 输入 `services.msc` 回车
- 找到 `MySQL` 或 `MySQL80` 服务，右键 → 启动

---

## 📋 系统功能一览

- 题库管理（单选/多选/判断/填空/简答）
- 智能组卷 & 手动组卷
- 在线考试 & 自动阅卷
- 防作弊（切屏检测、题目乱序）
- 班级管理 & 定向发布考试
- 付费考试 & 钱包充值
- 错题本 & 成绩统计
- 财务管理 & 退款审核
- 操作日志
- 多角色：超级管理员 / 教师 / 财务 / 学生
- API 文档：http://localhost:8080/api/swagger-ui.html

---

> 生产环境部署（含HTTPS/域名/Docker）请参考项目 docs/ 目录下的其他文档
