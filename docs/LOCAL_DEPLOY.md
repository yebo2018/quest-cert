# Quest-Cert 本地部署手册（新手版）

> 从零开始，一步步教你在自己电脑上跑起来。适用于 Windows / macOS / Linux。
>
> 最新架构（v0.3.0+）：**一体化单 jar + 去 Docker + 超管后台配支付 + 系统内置备份**。

---

## 一、架构速览（30 秒看懂）

在动手之前，花半分钟搞清楚：

- 这个系统运行时**只有一个 jar 进程**，前端页面和后端 API 都由它提供。
- 你只需要装 **JDK 17+** 和 **MySQL 8.0+**，其他什么都不需要。
- 不需要 Redis、不需要 Nginx、不需要 Node.js（除非你想自己改前端源码）、不需要 Docker。
- 首次启动 jar 时 Flyway 自动建表 V1~V23 + 创建默认管理员，**不用手动导入 SQL**。
- 前端已经打包内嵌在 jar 里，访问 `http://localhost:8080` 就是完整页面。

---

## 二、安装 JDK 17

### Windows

1. 访问 https://adoptium.net/ ，点击 "Latest LTS Release"，下载 `.msi` 安装包
2. 双击运行，一路 Next，**勾选 "Set JAVA_HOME variable"**
3. 打开 CMD 验证：
```cmd
java -version
```
看到 `openjdk version "17.x.x"` 即成功。

### macOS

```bash
brew install openjdk@17
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
java -version
```

### Linux (Ubuntu)

```bash
sudo apt update && sudo apt install openjdk-17-jdk -y
java -version
```

---

## 三、安装 MySQL 8.0

### Windows

1. 访问 https://dev.mysql.com/downloads/installer/ 下载 MySQL Installer
2. 运行安装程序，选择 "Developer Default"
3. 设置 root 密码为 `root123456`（记下来）
4. 勾选 "Start MySQL Server at System Startup"
5. 验证：
```cmd
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### macOS

```bash
brew install mysql
brew services start mysql
mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123456'; FLUSH PRIVILEGES;"
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### Linux (Ubuntu)

```bash
sudo apt update && sudo apt install mysql-server -y
sudo systemctl start mysql && sudo systemctl enable mysql
sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root123456'; FLUSH PRIVILEGES;"
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### 创建数据库（所有系统都要做）

```bash
mysql -u root -proot123456 -e "CREATE DATABASE IF NOT EXISTS quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"
```

> 🎉 数据库建好了就行——**不需要手动导入任何 SQL**。首次启动 jar 时 Flyway 会自动建所有表。

---

## 四、启动项目（两种方式任选）

### 方式 A：直接跑 jar（最快，推荐）

如果你已经有构建好的 `quest-cert-0.1.0-SNAPSHOT.jar`：

```bash
# 先用环境变量告诉程序数据库密码（上一步设的 root123456）
# Windows CMD：
set SPRING_DATASOURCE_PASSWORD=root123456

# macOS / Linux：
export SPRING_DATASOURCE_PASSWORD=root123456

# 启动
java -jar -Dspring.profiles.active=dev quest-cert-0.1.0-SNAPSHOT.jar
```

看到 `Started QuestCertApplication in x.xx seconds` 即成功。

### 方式 B：从源码用 Maven Wrapper 启动（适合开发者）

项目自带 `mvnw` / `mvnw.cmd`（Maven Wrapper），**不需要单独装 Maven**。

```bash
# 1. 克隆代码
git clone https://github.com/your-org/quest-cert.git
cd quest-cert/backend

# 2. 用 Maven Wrapper 启动（首次会下载依赖，约 3-5 分钟）
# macOS / Linux：
chmod +x mvnw
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Windows CMD：
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

看到 `Started QuestCertApplication` 即成功。

### 方式 C（可选）：先 package 再 java -jar

```bash
cd backend
chmod +x mvnw          # macOS/Linux
./mvnw clean package -DskipTests
# Windows：mvnw.cmd clean package -DskipTests

# 产物在 backend/target/quest-cert-0.1.0-SNAPSHOT.jar
# 然后按方式 A 启动
```

---

## 五、访问系统

打开浏览器：

| 地址 | 说明 |
|------|------|
| http://localhost:8080 | 系统首页（前端页面） |
| http://localhost:8080/admin-login | 超级管理员登录入口 |
| http://localhost:8080/login | 学生登录/注册 |
| http://localhost:8080/swagger-ui.html | API 接口文档 |
| http://localhost:8080/api/health | 健康检查 |

### 默认账号

| 角色 | 用户名 | 密码 | 管理员密钥 |
|------|--------|------|-----------|
| 超级管理员 | admin | admin123456 | QC-ADMIN-2026-SECRET |
| 学生 | 自行注册 | — | — |

> ⚠️ 首次登录后建议立即修改密码。

---

## 六、支付配置（超管后台操作，本地测试用内网穿透）

系统已完整对接微信支付和支付宝支付。**配置方式：超管后台网页填写，热重载即时生效**，不需要改配置文件。

1. 用超级管理员登录 → 左侧菜单「**支付配置**」
2. 分「微信支付」和「支付宝」两个标签页，打开启用开关，填写参数
3. 点「保存并生效」→ 系统即时重载

> ⚠️ 支付回调地址必须是**公网可达的 URL**。本地开发测试请用 ngrok 或 frp 做内网穿透：
> - ngrok：`ngrok http 8080` → 得到一个公网 URL，填到回调地址栏
> - frp：自建 frp 服务端，把本地 8080 映射到公网

---

## 七、每日启动速查

```bash
# 1. 确认 MySQL 在运行（已设开机自启则跳过）
# Windows：Win+R → services.msc → 找 MySQL80 → 确保"正在运行"
# macOS：brew services list | grep mysql
# Linux：systemctl status mysql

# 2. 启动项目
cd quest-cert/backend
# macOS / Linux：
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# Windows：
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev

# 3. 浏览器访问 http://localhost:8080
```

---

## 八、常见问题

| 问题 | 原因 | 解决 |
|------|------|------|
| `Access denied for user 'root'` | MySQL 密码不对 | 检查密码是 `root123456`，或在启动参数里改成你的密码 |
| `Communications link failure` | MySQL 没启动 | 启动 MySQL 服务 |
| `Unknown database 'quest_cert'` | 没建数据库 | `CREATE DATABASE quest_cert ...`（见第三章） |
| `Port 8080 already in use` | 端口被占 | 关掉占用程序，或用 `SERVER_PORT=9090` 启动 |
| `Flyway migration failed` | 数据库已有冲突数据 | `DROP DATABASE quest_cert; CREATE DATABASE quest_cert;` 后重启（⚠️会丢数据） |
| 管理员登录提示"请使用管理员专属入口" | 用了普通 `/login` | 改用 `/admin-login` |
| 浏览器打开是 API JSON 而非页面 | 访问了 `/api/xxx` | 请访问根路径 `http://localhost:8080/` |
| `mvnw: command not found` | 没在 backend 目录执行 | `cd backend` 后再跑 |
| `mvnw: Permission denied` | 没给执行权限 | `chmod +x mvnw`（macOS/Linux） |
| Maven 依赖下载慢 | 国内网络问题 | 创建 `~/.m2/settings.xml` 配阿里云镜像（见下方） |

### Maven 国内镜像加速

创建 `~/.m2/settings.xml`（Windows 路径：`C:\Users\你的用户名\.m2\settings.xml`）：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <name>阿里云仓库</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

---

## 九、安全贴士（本地开发不用太紧张）

系统已内置：BCrypt 密码哈希（strength=12）、图形验证码、IP 封禁、账号锁定、登录审计等。

本地开发建议：
- 改一下 JWT secret：在启动参数加 `-Djwt.secret=你的随机长字符串`
- 换掉管理员密钥：登录 MySQL 后 `UPDATE sys_admin_secret SET secret_key = '新的BCrypt哈希' WHERE id = 1;`

生产环境部署详见 `ALIYUN_DEPLOY.md`（上云操作手册）。

---

## 十、备份说明

系统已内置自动备份：每天凌晨 3 点全库 `mysqldump`，输出到 `data/backup/` 目录，保留最近 7 份。

也可以登录超管后台 →「数据备份」→ 手动点「立即备份」、下载、删除。

---

## 十一、想改前端源码？（仅限开发者）

> ⚠️ 正常部署**不需要** Node.js。以下仅适合想自己改 Vue 代码的开发者。

```bash
cd frontend
npm install            # 首次安装依赖
npm run dev           # 启动前端开发服务器（默认 5173 端口）
# 改完代码后：
npm run build         # 构建（产物会放到 backend/src/main/resources/static/）
```

改完后回到 backend 目录，重新 `./mvnw clean package -DskipTests` 构建 jar，前端改动就打包进 jar 了。

---

> 📖 源码仓库：`https://github.com/your-org/quest-cert.git`（请替换为你的实际仓库地址）。
> 📖 上云部署见 `ALIYUN_DEPLOY.md`，Win10 一键部署见 `WIN10_DEPLOY.md`。