# 🖥️ Quest-Cert Win10 部署手册

> 你已经安装了 **JDK 17** 和 **MySQL 8**，只需 3 步完成部署。  
> 无需安装 Node.js、Redis 或其他软件。  
> 预计用时：**5 分钟**

---

## 部署方式一：使用部署包（推荐，最简单）

### 获取部署包

项目根目录下的 `deploy-win10/` 文件夹即为完整部署包，可直接复制到目标电脑。

包含文件：

| 文件 | 说明 |
|------|------|
| `quest-cert.jar` | 系统主程序（前后端一体，101MB） |
| `application.yml` | 配置文件 |
| `start.bat` | 双击启动 |
| `stop.bat` | 双击停止 |
| `init-db.bat` | 一键创建数据库 |
| `sql/` | 数据库脚本备份 |

### 第一步：修改配置

用**记事本**打开 `application.yml`，找到这一行：

```yaml
    password: root123456
```

改成**你的 MySQL root 密码**，保存关闭。

### 第二步：创建数据库

双击 `init-db.bat`，输入你的 MySQL 密码即可。

也可以手动操作：
```
打开命令提示符(cmd)，输入：
mysql -u root -p
（输入密码）
CREATE DATABASE quest_cert DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
exit;
```

### 第三步：启动

双击 `start.bat`，等待出现：

```
Started QuestCertApplication in xx seconds
```

打开浏览器访问：

| 地址 | 说明 |
|------|------|
| http://localhost:8080 | 普通用户登录（学生可自助注册） |
| http://localhost:8080/admin-login | 管理员登录 |
| http://localhost:8080/api/swagger-ui.html | API 接口文档 |

### 默认账号

| 角色 | 用户名 | 密码 | 管理员密钥 |
|------|--------|------|-----------|
| 超级管理员 | admin | admin123456 | QC-ADMIN-2026-SECRET |

> ⚠️ 正式使用前请登录管理后台修改密码！

### 停止服务

双击 `stop.bat` 或直接关闭启动窗口。

---

## 部署方式二：源码部署（需额外安装 Node.js）

适合需要修改代码的开发者。

### 额外安装

**Node.js**：https://nodejs.org/zh-cn ，下载 LTS 版，一路 Next 安装。

### 步骤

```cmd
:: 1. 下载代码
git clone https://github.com/yebo2018/quest-cert.git
cd quest-cert

:: 2. 创建数据库（同上）

:: 3. 修改后端配置中的数据库密码
notepad backend\src\main\resources\application-local.yml

:: 4. 启动后端
cd backend
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local

:: 5. 另开一个 cmd 窗口，启动前端
cd quest-cert\frontend
npm install
npm run dev
```

源码模式访问地址：http://localhost:5173

---

## ❓ 常见问题

### 启动报 Access denied for user 'root'@'localhost'
`application.yml` 中的 `password` 不对，改为你的 MySQL 密码。

### 启动报 Unknown database 'quest_cert'
先创建数据库：双击 `init-db.bat` 或手动执行 CREATE DATABASE。

### 端口 8080 被占用
方法 1：双击 `stop.bat` 杀掉旧进程  
方法 2：改 `application.yml` 第 2 行 `port: 8080` 为 `9090`，然后用 http://localhost:9090 访问

### 浏览器打开后白屏
后端还没启动完，等 cmd 窗口出现 `Started` 后刷新页面。

### MySQL 服务没启动
按 `Win+R` → 输入 `services.msc` → 找到 MySQL80 → 右键启动。

### npm install 下载慢（源码部署）
```cmd
npm config set registry https://registry.npmmirror.com
npm install
```

### Maven 编译下载慢（源码部署）
编辑 Maven 的 `settings.xml`，在 `<mirrors>` 内添加阿里云镜像：
```xml
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <url>https://maven.aliyun.com/repository/central</url>
</mirror>
```

---

## 📋 系统功能

| 模块 | 功能 |
|------|------|
| 题库管理 | 单选/多选/判断/填空/简答，分类管理 |
| 试卷管理 | 手动组卷、智能组卷、试卷预览 |
| 考试管理 | 发布考试、时间控制、次数限制、定向发布 |
| 在线考试 | 答题、倒计时、自动提交、自动评分 |
| 防作弊 | 切屏检测、题目/选项乱序 |
| 班级管理 | 创建班级、管理学员、考试定向 |
| 付费考试 | 钱包充值、在线购买、退款审核 |
| 错题本 | 自动收集、查看解析 |
| 成绩统计 | 考试通过率、分数分布、排名 |
| 用户管理 | 多角色（管理员/教师/财务/学生） |
| 财务管理 | 订单管理、交易流水、财务总览 |
| 操作日志 | 全操作留痕 |
