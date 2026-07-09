# Quest-Cert 阿里云上云操作手册（新手版）

> 从购买服务器到系统上线，全程图文指引，零基础也能完成。
>
> 最新架构（v0.3.0+）：**一体化单 jar + 去 Docker + 超管后台配支付 + 系统内置备份**。

---

## 一、项目架构速览（必读）

在动手之前，花 1 分钟看懂这个系统长什么样：

- **只有 1 个进程**：一个 `quest-cert-0.1.0-SNAPSHOT.jar` 同时提供前端页面 + 后端 API。
- **只依赖 2 样东西**：JDK 17+ 和 MySQL 8.0+。就这两个。
- **不需要的东西**：Redis、Node.js、Nginx（非必须，生产仅可选做 HTTPS 反代）、Docker（项目已彻底去 Docker 化）。
- **前端已在 jar 里**：Vue 编译产物在构建时打包内嵌到 jar 的 static 目录，运行时一个进程搞定一切。
- **端口**：8080。访问 `http://你的IP:8080` 就是前端页面，API 前缀 `/api`，Swagger 文档 `http://你的IP:8080/swagger-ui.html`。
- **数据库表**：Flyway 首次启动自动建（V1~V23），**无需手动导入任何 SQL**。
- **支付配置**：微信/支付宝参数在**超管后台网页里填**，不写配置文件。
- **备份**：系统内置每天凌晨 3 点自动 `mysqldump`，不需要自己写脚本。

---

## 二、购买阿里云服务器

### 2.1 进入控制台

1. 访问 https://www.aliyun.com 注册并登录
2. 控制台 → 云服务器 ECS → 创建实例

### 2.2 推荐配置

| 配置项 | 推荐值 | 说明 |
|--------|--------|------|
| 付费模式 | 按量或包年包月 | 测试用按量，正式用包月更划算 |
| 地域 | 离用户近的区域 | 如华东1（杭州） |
| 实例规格 | ecs.c7.large（2核4G） | 小规模足够；中等规模选 4核8G |
| 操作系统 | Ubuntu 22.04 LTS 64位 | 本文档以此为准 |
| 系统盘 | 40GB ESSD | |
| 数据盘 | 50GB ESSD（可选） | 单独挂载存数据库数据 |
| 带宽 | 5Mbps（按固定带宽） | 或选按流量计费 |
| 安全组 | 开放 22/80/443 端口 | 后续配置 |

### 2.3 设置 root 密码

创建实例时设置 root 密码，**记下来别丢了**。

### 2.4 安全组配置

控制台 → ECS → 安全组 → 配置规则 → 入方向添加：

| 端口范围 | 授权对象 | 说明 |
|----------|----------|------|
| 22/22 | 0.0.0.0/0 | SSH 远程连接 |
| 80/80 | 0.0.0.0/0 | HTTP |
| 443/443 | 0.0.0.0/0 | HTTPS |
| 8080/8080 | 0.0.0.0/0 | 应用端口（测试用；生产建议走 Nginx 反代再关掉） |

> ⚠️ **绝对不要**开放 3306（MySQL）到公网！

---

## 三、连接服务器

### Windows 用户

1. 下载 MobaXterm：https://mobaxterm.mobatek.net/download.html
2. Session → SSH → Remote host = 你的服务器公网IP，Username = root
3. 输入密码登录

### macOS / Linux 用户

```bash
ssh root@你的服务器IP
# 输入密码
```

---

## 四、安装基础环境（JDK 17 + MySQL 8.0 + Git）

以下命令**全部在服务器上逐条执行**：

### 4.1 系统更新

```bash
apt update && apt upgrade -y
```

### 4.2 安装 JDK 17

```bash
apt install openjdk-17-jdk -y
java -version
# 看到 openjdk version "17.x.x" 即成功
```

### 4.3 安装 MySQL 8.0

```bash
apt install mysql-server -y
systemctl start mysql
systemctl enable mysql

# 设置 root 密码
mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'QuestCert@2026'; FLUSH PRIVILEGES;"

# 创建数据库
mysql -u root -p'QuestCert@2026' -e "CREATE DATABASE IF NOT EXISTS quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"

# 验证
mysql -u root -p'QuestCert@2026' -e "SHOW DATABASES;"
```

> 💡 密码 `QuestCert@2026` 是示例，生产请换成强密码。后面所有地方用到这个密码都要一致。

### 4.4 安装 Git

```bash
apt install git -y
```

> 📌 **不需要装**：Node.js、Maven、Nginx、Docker。部署时只需要上面三样。

---

## 五、部署项目

> 两种方式任选：方式 A 从源码构建（推荐，能拿到最新代码），方式 B 直接上传 jar（如果你已经有构建好的 jar）。

### 方式 A：从源码构建（推荐）

#### 5A.1 克隆代码

```bash
mkdir -p /opt/quest-cert
cd /opt/quest-cert
git clone https://github.com/your-org/quest-cert.git .
```

> 把 `your-org` 替换为你的实际仓库地址。

#### 5A.2 构建 jar（使用项目自带的 Maven Wrapper，不需要装 Maven）

```bash
cd backend
chmod +x mvnw          # 给 wrapper 执行权限
./mvnw clean package -DskipTests
# 等待 3-5 分钟，看到 BUILD SUCCESS 即成功
# 产物：backend/target/quest-cert-0.1.0-SNAPSHOT.jar（前端已内嵌）
```

> 🎉 这个 jar 已经包含了前端 Vue 编译产物，直接就能提供完整服务。不需要额外执行 `npm run build`。

#### 5A.3 复制 jar 到部署目录

```bash
cp target/quest-cert-0.1.0-SNAPSHOT.jar /opt/quest-cert/quest-cert.jar
```

### 方式 B：直接上传 jar（适合已构建好的场景）

1. 用 MobaXterm / WinSCP / scp 把 `quest-cert-0.1.0-SNAPSHOT.jar` 上传到服务器
2. 放到 `/opt/quest-cert/quest-cert.jar`（一个文件搞定）

---

## 六、配置为系统服务（systemd 托管）

让 jar 开机自启、崩溃自动重启。

```bash
cat > /etc/systemd/system/quest-cert.service << 'SERVICE'
[Unit]
Description=Quest-Cert 考试系统
After=mysql.service
Wants=mysql.service

[Service]
User=root
WorkingDirectory=/opt/quest-cert
ExecStart=/usr/bin/java -jar \
    -Xms512m -Xmx1024m \
    -Dspring.profiles.active=prod \
    -DSERVER_PORT=8080 \
    -Dspring.datasource.password=QuestCert@2026 \
    -Djwt.secret=请换成你自己的随机长字符串至少32位 \
    quest-cert.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
SERVICE

# 启动
systemctl daemon-reload
systemctl start quest-cert
systemctl enable quest-cert

# 查看状态
systemctl status quest-cert

# 实时日志
journalctl -u quest-cert -f
```

> ⚠️ **生产安全建议**：用 EnvironmentFile 方式存敏感配置，避免密码直接写在 systemd 文件里（见下方 6.1）。

### 6.1【推荐】用 EnvironmentFile 保护数据库密码和 JWT secret

```bash
# 创建敏感配置文件（仅 root 可读）
cat > /etc/quest-cert/env.conf << 'ENV'
SPRING_DATASOURCE_PASSWORD=QuestCert@2026
JWT_SECRET=你的随机长字符串至少32位
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=prod
ENV

chmod 600 /etc/quest-cert/env.conf    # 只有 root 能读
```

然后 systemd 的 ExecStart 改成：

```
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m quest-cert.jar
EnvironmentFile=/etc/quest-cert/env.conf
```

> 🌟 这样敏感信息不会出现在 `systemctl status` 或 `journalctl` 输出里。

---

## 七、验证部署

### 7.1 后端健康检查

```bash
curl http://localhost:8080/api/health
```

### 7.2 浏览器访问

打开浏览器访问 `http://你的服务器公网IP:8080`，看到 Quest-Cert 登录页面即成功。

### 7.3 默认账号

| 角色 | 入口 | 用户名 | 密码 | 管理员密钥 |
|------|------|--------|------|-----------|
| 超级管理员 | `/admin-login` | admin | admin123456 | QC-ADMIN-2026-SECRET |
| 学生 | `/login` | 自行注册 | — | — |

> ⚠️ **上线前务必**：登录后台修改 admin 密码，修改管理员密钥（见第九章安全加固）。

---

## 八、配置域名和 HTTPS（可选但推荐）

### 8.1 购买域名

阿里云控制台 → 域名 → 注册域名（如 `exam.yourdomain.com`）

### 8.2 域名解析

域名管理 → 解析设置 → 添加记录：

| 类型 | 主机记录 | 记录值 |
|------|----------|--------|
| A | @ | 你的服务器公网IP |

### 8.3 ICP 备案

阿里云控制台 → ICP 备案 → 按流程提交（约 7-20 工作日）。

> ⚠️ 国内服务器必须完成备案才能用域名访问。备案期间可以用 IP 访问。

### 8.4 安装 Nginx（仅用于 HTTPS 反代）

```bash
apt install nginx -y
systemctl start nginx && systemctl enable nginx
```

### 8.5 配置 Nginx 反代

```bash
cat > /etc/nginx/sites-available/quest-cert << 'NGINX'
server {
    listen 80;
    server_name exam.yourdomain.com;   # 换成你的域名

    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;

    # 前端页面 + API 全部反代到后端 8080
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        client_max_body_size 20m;
        proxy_read_timeout 120s;
    }

    # 健康检查
    location /api/health {
        proxy_pass http://127.0.0.1:8080/api/health;
    }
}
NGINX

# 启用配置
ln -sf /etc/nginx/sites-available/quest-cert /etc/nginx/sites-enabled/
rm -f /etc/nginx/sites-enabled/default

# 测试并重启
nginx -t && systemctl restart nginx
```

### 8.6 申请免费 HTTPS 证书（Let's Encrypt）

```bash
apt install certbot python3-certbot-nginx -y
certbot --nginx -d exam.yourdomain.com
# 按提示输入邮箱、同意条款，自动配置好 HTTPS

# 设置自动续期
echo "0 0 1 * * certbot renew --quiet && systemctl reload nginx" | crontab -
```

### 8.7 安全加固：关闭 8080 公网端口

配置好 HTTPS 后，在阿里云安全组里**删掉 8080 入方向规则**。所有流量走 Nginx 443 端口。

---

## 九、安全加固（上线前必做）

系统已内置了多项安全防护（BCrypt 密码哈希 strength=12、图形验证码、IP 封禁、账号锁定、登录审计），以下是你需要手动做的：

### 9.1 修改默认密码

登录超管后台 → 右上角头像 → 修改密码 → 换成强密码。

### 9.2 修改管理员密钥

```bash
mysql -u root -p'QuestCert@2026' quest_cert

-- 生成新的 BCrypt 哈希（可以用在线工具 https://bcrypt.online/ ，strength=12）
-- 替换下面这个哈希值：
UPDATE sys_admin_secret SET secret_key = '<新的BCrypt哈希>' WHERE id = 1;
```

### 9.3 修改 JWT secret

编辑 `/etc/quest-cert/env.conf`，把 `JWT_SECRET` 换成**随机长字符串（至少 32 位）**，不要用弱密码。改完后 `systemctl restart quest-cert`。

### 9.4 配置防火墙

```bash
ufw enable
ufw allow 22      # SSH
ufw allow 80      # HTTP
ufw allow 443     # HTTPS
ufw deny 3306     # 禁止外部访问 MySQL
ufw status
```

### 9.5 Swagger 文档（生产建议关闭）

如果不需要对外暴露 API 文档，编辑源码 `backend/src/main/resources/application-prod.yml`（或直接用启动参数 `-Dspringdoc.swagger-ui.enabled=false`），重新构建部署。

---

## 十、数据备份

### 10.1 系统内置备份（自动运行，不需手动配）

系统在启动后会自动在 **每天凌晨 3 点** 执行全库 `mysqldump`，备份文件输出到 `data/backup/` 目录，默认保留最近 7 份，超出自动清理。

你可以在超管后台「数据备份」菜单里看到备份列表，也可以手动点「立即备份」、下载、删除。

### 10.2 备份配置项（application.yml 内的默认值，可按需调整）

```yaml
backup:
  enabled: true                         # 关闭备份整个模块
  dir: ./data/backup                    # 输出目录
  cron: 0 0 3 * * ?                    # 自动备份 cron（每天凌晨 3 点）
  keep: 7                               # 保留份数
  mysqldump-path:                      # 留空走 PATH；Linux 上通常不用填
```

在 systemd 启动参数里也可以覆盖，例如 `-Dbackup.dir=/opt/quest-cert/backup`。

### 10.3【可选】服务器级 crontab 双保险

如果你希望额外在服务器层面再做一层备份（冗余保险），可以加一条 crontab：

```bash
(crontab -l 2>/dev/null; echo "0 4 * * * mysqldump -u root -p'QuestCert@2026' quest_cert | gzip > /opt/quest-cert/server-backup/db_\$(date +\%Y\%m\%d_\%H\%M\%S).sql.gz && find /opt/quest-cert/server-backup -name '*.sql.gz' -mtime +30 -delete") | crontab -
```

> 📌 这**不是必需的**——系统本身已内置备份。这只是给谨慎的同学多一层保障。

---

## 十一、更新部署

当代码更新后，重新构建并部署：

```bash
cd /opt/quest-cert
git pull

# 重新构建（使用项目自带的 Maven Wrapper，不需要装 Maven）
cd backend
chmod +x mvnw
./mvnw clean package -DskipTests

# 复制新 jar
cp target/quest-cert-0.1.0-SNAPSHOT.jar /opt/quest-cert/quest-cert.jar

# 重启服务
systemctl restart quest-cert

# 查看日志确认启动成功
journalctl -u quest-cert -f
```

> 🎉 前端已经在 jar 里了，不需要额外构建前端、不需要 `npm run build`、不需要复制 dist。

---

## 十二、常见问题

| 问题 | 原因 | 解决 |
|------|------|------|
| 浏览器访问 IP:8080 无反应 | 安全组没开 8080 | 检查安全组入方向规则 |
| 502 Bad Gateway | 后端没启动 | `systemctl status quest-cert` 查看 |
| 域名无法访问 | 域名解析或备案未完成 | 检查 DNS 解析记录和 ICP 备案状态 |
| HTTPS 证书错误 | 证书过期或域名不匹配 | `certbot renew --dry-run` 测试 |
| 数据库连接失败 | MySQL 密码不一致 | 检查 `env.conf` 或 systemd 中的密码配置 |
| Flyway 迁移失败 | 数据库已有冲突数据 | `DROP DATABASE quest_cert; CREATE DATABASE quest_cert;` 后重启（⚠️会丢数据） |
| 备份提示"mysqldump 命令未找到" | mysqldump 不在 PATH | `which mysqldump` 确认路径；或在 application.yml 里指定绝对路径 |
| 磁盘满了 | 备份/日志积压 | `df -h` 查看，清理旧备份和日志 |
| 管理员登录提示"请使用管理员专属入口" | 用了普通登录入口 | 改用 `/admin-login` |
| 忘记管理员密码 | — | 直连 MySQL 执行重置 SQL（见 deploy-win10/README.md 的 Q7） |

---

## 十三、费用参考

| 项目 | 规格 | 月费（约） |
|------|------|----------|
| ECS 2核4G | 包年包月 | ¥100-200 |
| ECS 4核8G | 包年包月 | ¥300-500 |
| 域名 | .com | ¥60/年 |
| SSL 证书 | Let's Encrypt | 免费 |
| **总计（最低）** | | **¥100-200/月** |

> 💡 新用户可使用阿里云新人优惠，首年低至 ¥90/年。

---

## 十四、支付配置（超管后台操作）

系统已完整对接微信支付和支付宝支付，**配置方式为超管后台网页填写，热重载即时生效**。

1. 用超级管理员登录 → 左侧菜单「**支付配置**」
2. 分「微信支付」和「支付宝」两个标签页，打开启用开关，填写参数：

**微信支付**需填：
- AppID、商户号 MchID、APIv3 密钥、证书序列号、商户私钥（PEM 内容）、回调通知地址

**支付宝**需填：
- AppID、应用私钥（PEM）、支付宝公钥、网关地址、异步通知地址、同步跳转地址

3. 点「保存并生效」→ 系统即时重载对应支付 SDK。

> 💡 密钥字段显示 `********` 表示"已配置未改动"，**留着不动即保留原值**，只有重新填写才会覆盖。
> ⚠️ 支付回调地址必须**公网可达**。本地测试用 ngrok/frp 内网穿透。
> ⚠️ 未配置或配置不全时，对应渠道下单会返回"未开通/未配置"。

---

> 📖 本文档对应的源码仓库：`https://github.com/your-org/quest-cert.git`（请替换为你的实际仓库地址）。
> 📖 本地开发部署见 `LOCAL_DEPLOY.md`，Win10 一键部署见 `WIN10_DEPLOY.md`。