# Quest-Cert 本地部署手册（新手版）

> 从零开始，一步步教你在自己电脑上跑起来。适用于 Windows / macOS / Linux。

---

## 一、需要安装的软件

| 软件 | 版本 | 用途 | 下载地址 |
|------|------|------|----------|
| JDK | 17+ | 运行后端 | https://adoptium.net/ |
| MySQL | 8.0+ | 数据库 | https://dev.mysql.com/downloads/ |
| Redis | 7.0+ | 缓存 | https://redis.io/download/ |
| Node.js | 18+ | 前端运行 | https://nodejs.org/ |
| Maven | 3.8+ | 后端构建 | https://maven.apache.org/download.cgi |
| Git | 任意 | 获取代码 | https://git-scm.com/ |

---

## 二、安装 JDK 17

### Windows
1. 访问 https://adoptium.net/ ，点击 "Latest LTS Release" 下载 `.msi` 安装包
2. 双击运行，一路 Next，勾选 "Set JAVA_HOME variable"
3. 打开 CMD 验证：
```cmd
java -version
```
看到 `openjdk version "17.x.x"` 即成功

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
3. 设置 root 密码为 `root123456`
4. 勾选 "Start MySQL Server at System Startup"
5. 验证：
```cmd
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### macOS
```bash
brew install mysql
brew services start mysql
# 设置密码
mysql -u root -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123456'; FLUSH PRIVILEGES;"
# 验证
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### Linux (Ubuntu)
```bash
sudo apt update && sudo apt install mysql-server -y
sudo systemctl start mysql && sudo systemctl enable mysql
# 设置密码
sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root123456'; FLUSH PRIVILEGES;"
# 验证
mysql -u root -proot123456 -e "SELECT VERSION();"
```

### 创建数据库（所有系统都要做）
```bash
mysql -u root -proot123456 -e "CREATE DATABASE quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"
```

---

## 四、安装 Redis

### Windows
Windows 没有官方 Redis，两种方式：

**方式A：Memurai（推荐）**
1. 访问 https://www.memurai.com/get-memurai 下载免费开发版
2. 安装后自动启动

**方式B：通过 WSL**
```cmd
wsl --install
wsl
sudo apt install redis-server -y
sudo service redis-server start
```

### macOS
```bash
brew install redis
brew services start redis
redis-cli ping  # 返回 PONG 即成功
```

### Linux (Ubuntu)
```bash
sudo apt install redis-server -y
sudo systemctl start redis && sudo systemctl enable redis
redis-cli ping  # 返回 PONG
```

---

## 五、安装 Node.js

### 所有系统
访问 https://nodejs.org/ 下载 LTS 版本安装即可。

安装后验证：
```bash
node -v    # 应显示 v18.x 或 v20.x
npm -v     # 应显示 9.x 或 10.x
```

加速配置（国内镜像）：
```bash
npm config set registry https://registry.npmmirror.com
```

---

## 六、安装 Maven

### Windows
1. 访问 https://maven.apache.org/download.cgi 下载 `apache-maven-3.9.x-bin.zip`
2. 解压到 `C:\maven`
3. 环境变量 → 系统变量 → 新建 `MAVEN_HOME` = `C:\maven`
4. Path 中添加 `%MAVEN_HOME%\bin`
5. CMD 验证：`mvn -version`

### macOS
```bash
brew install maven
mvn -version
```

### Linux
```bash
sudo apt install maven -y
mvn -version
```

### Maven 国内镜像加速
创建或编辑 `~/.m2/settings.xml`（Windows 路径 `C:\Users\你的用户名\.m2\settings.xml`）：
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

## 七、获取代码并配置

```bash
git clone https://github.com/your-org/quest-cert.git
cd quest-cert
cp .env.example .env
```

`.env` 文件默认值即可直接使用，如果你 MySQL 密码不同，修改 `MYSQL_PASSWORD`。

---

## 八、启动后端

```bash
cd backend
mvn clean compile        # 首次编译（下载依赖约5-10分钟）
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

看到 `Started QuestCertApplication` 即成功。

浏览器访问 http://localhost:8080/api/health 验证。

---

## 九、启动前端

打开新终端（后端别关）：
```bash
cd frontend
npm install         # 首次安装依赖
npm run dev         # 启动
```

看到 `http://localhost:5173/` 即成功。

---

## 十、登录系统

| 入口 | 地址 | 账号 | 密码 | 密钥 |
|------|------|------|------|------|
| 管理员 | http://localhost:5173/admin-login | admin | admin123456 | QC-ADMIN-2026-SECRET |
| 普通用户 | http://localhost:5173/login | 自行注册 | | |

---

## 十一、每日启动速查

```bash
# 1. MySQL（已设开机自启则跳过）
# 2. Redis（已设开机自启则跳过）
# 3. 后端
cd quest-cert/backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev
# 4. 前端（新终端）
cd quest-cert/frontend && npm run dev
# 5. 浏览器访问 http://localhost:5173
```

---

## 十二、常见问题

| 问题 | 原因 | 解决 |
|------|------|------|
| Access denied for user 'root' | MySQL 密码不对 | 修改 `.env` 中 MYSQL_PASSWORD |
| Communications link failure | MySQL 没启动 | 启动 MySQL 服务 |
| Unable to connect to Redis | Redis 没启动 | 启动 Redis 服务 |
| npm install 很慢 | 网络问题 | `npm config set registry https://registry.npmmirror.com` |
| Port 8080 already in use | 端口被占 | 关掉占用程序或改端口 |
| 管理员登录提示"请使用管理员专属入口" | 用了普通入口 | 改用 `/admin-login` |
