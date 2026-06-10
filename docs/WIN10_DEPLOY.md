# 🖥️ Quest-Cert Win10 本地部署手册（小白版）

> 你已经安装了 JDK 17 和 MySQL 8，本文档将带你完成剩余所有步骤。  
> 预计用时：**15-20 分钟**

---

## 📋 前置条件确认

打开 **命令提示符**（按 `Win + R`，输入 `cmd`，回车），依次验证：

```cmd
java -version
```
应显示类似 `java version "17.x.x"` 或 `openjdk version "17.x.x"`

```cmd
mysql --version
```
应显示类似 `mysql  Ver 8.x.x`

✅ 如果都正常，继续下一步。

---

## 第一步：安装 Node.js（前端需要）

1. 打开浏览器，访问：https://nodejs.org/zh-cn
2. 点击下载 **LTS 长期支持版**（推荐 18.x 或 20.x）
3. 双击安装包，**一路点 Next**，全部默认设置即可
4. 安装完成后，**重新打开** 一个 cmd 窗口，验证：

```cmd
node -v
npm -v
```

应分别显示版本号，如 `v20.x.x` 和 `10.x.x`

---

## 第二步：下载项目代码

### 方式A：使用 Git（推荐）

如果已装 Git：
```cmd
cd C:\
git clone https://github.com/yebo2018/quest-cert.git
cd quest-cert
```

### 方式B：直接下载 ZIP

1. 浏览器访问 https://github.com/yebo2018/quest-cert
2. 点击绿色按钮 `Code` → `Download ZIP`
3. 解压到 `C:\quest-cert`

---

## 第三步：创建数据库

打开 cmd，连接 MySQL：

```cmd
mysql -u root -p
```

输入你的 MySQL root 密码后，执行：

```sql
CREATE DATABASE quest_cert DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
exit;
```

---

## 第四步：配置后端

进入后端目录，创建本地配置文件：

```cmd
cd C:\quest-cert\backend\src\main\resources
```

用记事本打开 `application-local.yml`：

```cmd
notepad application-local.yml
```

**修改 `password` 为你的 MySQL 密码**，保存关闭：

```yaml
# 本地开发配置（无需 Redis）
spring:
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration

  datasource:
    url: jdbc:mysql://localhost:3306/quest_cert?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 你的MySQL密码

logging:
  level:
    com.questcert: debug
```

> ⚠️ 只需要改 `password` 那一行！如果你的 MySQL 用户名不是 root，也改 username。

---

## 第五步：启动后端

打开一个 **新的 cmd 窗口**：

```cmd
cd C:\quest-cert\backend
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```

> 如果提示 `'mvnw.cmd' 不是内部命令`，改用：
> ```cmd
> mvn spring-boot:run -Dspring-boot.run.profiles=local
> ```
> 如果 `mvn` 也不存在，请看下方 **[附录A] 安装 Maven**

等待看到：
```
Started QuestCertApplication in xx seconds
```

✅ 后端启动成功！不要关闭此窗口。

---

## 第六步：启动前端

打开 **另一个新的 cmd 窗口**：

```cmd
cd C:\quest-cert\frontend
npm install
npm run dev
```

等待看到：
```
  VITE v5.x.x  ready in xxx ms

  ➜  Local:   http://localhost:5173/
```

✅ 前端启动成功！

---

## 第七步：访问系统

打开浏览器（推荐 Chrome / Edge），访问：

| 地址 | 说明 |
|------|------|
| http://localhost:5173/ | 普通用户/教师登录 |
| http://localhost:5173/admin-login | 超级管理员登录 |

### 默认账号

| 角色 | 用户名 | 密码 | 登录入口 |
|------|--------|------|----------|
| 超级管理员 | admin | admin123456 | /admin-login |
| 管理员密钥 | — | QC-ADMIN-2026-SECRET | admin-login 页面填写 |

> 首次登录管理员后，建议在「用户管理」中创建教师、学生账号测试。  
> 学生也可以在普通登录页自行注册。

---

## 🎉 部署完成！

系统功能：
- ✅ 题库管理（单选/多选/判断/填空/简答）
- ✅ 智能组卷 & 手动组卷
- ✅ 在线考试 & 自动评分
- ✅ 防作弊（切屏检测）
- ✅ 班级管理 & 定向发布考试
- ✅ 钱包 & 付费考试
- ✅ 错题本 & 成绩查询
- ✅ 财务管理 & 退款审核
- ✅ 操作日志

---

## 📌 日常使用

每次使用只需要：

1. 确保 MySQL 服务在运行（一般开机自启）
2. 打开 cmd → 启动后端：
   ```cmd
   cd C:\quest-cert\backend
   mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
   ```
3. 打开另一个 cmd → 启动前端：
   ```cmd
   cd C:\quest-cert\frontend
   npm run dev
   ```
4. 浏览器访问 http://localhost:5173/

---

## ❓ 常见问题

### Q1: 后端启动报 `Access denied for user 'root'@'localhost'`
**原因**：MySQL 密码不对  
**解决**：检查 `application-local.yml` 中的 password 是否和你的 MySQL 密码一致

### Q2: 后端启动报 `Unknown database 'quest_cert'`
**原因**：没有创建数据库  
**解决**：回到第三步执行 CREATE DATABASE

### Q3: 前端 `npm install` 特别慢
**解决**：设置国内镜像源后重试
```cmd
npm config set registry https://registry.npmmirror.com
npm install
```

### Q4: 后端启动报 `Port 8080 already in use`
**解决**：
```cmd
netstat -ano | findstr :8080
taskkill /PID 对应PID号 /F
```
然后重新启动后端

### Q5: 前端页面打开白屏
**原因**：后端没启动或未连通  
**解决**：确保后端 cmd 窗口显示 `Started` 成功信息，然后刷新页面

### Q6: `mvnw.cmd` 报错找不到
**原因**：项目可能没有 Maven Wrapper  
**解决**：看 [附录A] 安装 Maven

---

## [附录A] 安装 Maven（如果 mvnw 不可用）

1. 访问 https://maven.apache.org/download.cgi
2. 下载 `apache-maven-3.9.x-bin.zip`
3. 解压到 `C:\apache-maven`
4. 配置环境变量：
   - 右键「此电脑」→ 属性 → 高级系统设置 → 环境变量
   - 在「系统变量」中找到 `Path`，点编辑 → 新建
   - 添加：`C:\apache-maven\bin`
   - 确定保存
5. **重新打开** cmd，验证：
   ```cmd
   mvn -version
   ```
6. （可选）配置阿里云镜像加速下载：
   用记事本打开 `C:\apache-maven\conf\settings.xml`，在 `<mirrors>` 标签内添加：
   ```xml
   <mirror>
     <id>aliyun</id>
     <mirrorOf>central</mirrorOf>
     <name>aliyun maven</name>
     <url>https://maven.aliyun.com/repository/central</url>
   </mirror>
   ```

配置好后用 `mvn` 替代 `mvnw.cmd`：
```cmd
cd C:\quest-cert\backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

---

## [附录B] 后端打包为 JAR（不想每次编译）

```cmd
cd C:\quest-cert\backend
mvnw.cmd clean package -DskipTests
```

打包后在 `target/` 目录生成 `quest-cert-0.1.0-SNAPSHOT.jar`，以后直接运行：

```cmd
java -jar target/quest-cert-0.1.0-SNAPSHOT.jar --spring.profiles.active=local
```

---

## [附录C] 想要使用 Redis（可选，推荐进阶用户）

如果将来需要缓存功能：

1. 下载 Windows 版 Redis：https://github.com/tporadowski/redis/releases
2. 解压后双击 `redis-server.exe` 启动
3. 后端启动时不加 `local` profile：
   ```cmd
   mvnw.cmd spring-boot:run
   ```

---

> 💡 **提示**：生产环境部署请参考 `docs/ALIYUN_DEPLOY.md` 或 `docs/DOCKER_DEPLOY.md`
