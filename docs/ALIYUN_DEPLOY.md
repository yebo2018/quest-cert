# Quest-Cert 阿里云部署手册（新手版）

> 从购买服务器到系统上线，全程图文指引，零基础也能完成。

---

## 一、购买阿里云服务器

### 1.1 进入控制台
1. 访问 https://www.aliyun.com 注册并登录
2. 进入控制台 → 云服务器 ECS → 创建实例

### 1.2 选配（推荐方案）

| 配置项 | 推荐值 | 说明 |
|--------|--------|------|
| 付费模式 | 按量或包年包月 | 测试用按量，正式用包月更划算 |
| 地域 | 离用户近的区域 | 如华东1（杭州） |
| 实例规格 | ecs.c7.large（2核4G） | 小规模足够；中等规模选 4核8G |
| 操作系统 | Ubuntu 22.04 LTS 64位 | 本文档以此为准 |
| 系统盘 | 40GB ESSD | |
| 数据盘 | 50GB ESSD | 存数据库数据 |
| 带宽 | 5Mbps（按固定带宽） | 或选按流量计费 |
| 安全组 | 开放 22/80/443 端口 | 后续配置 |

### 1.3 设置密码
创建实例时设置 root 密码，记住它。

### 1.4 安全组配置
控制台 → ECS → 安全组 → 配置规则 → 入方向添加：

| 端口范围 | 授权对象 | 说明 |
|----------|----------|------|
| 22/22 | 0.0.0.0/0 | SSH 远程连接 |
| 80/80 | 0.0.0.0/0 | HTTP |
| 443/443 | 0.0.0.0/0 | HTTPS |

> ⚠️ 不要开放 3306（MySQL）和 6379（Redis）到公网！

---

## 二、连接服务器

### Windows 用户
1. 下载 MobaXterm：https://mobaxterm.mobatek.net/download.html
2. 打开 MobaXterm → Session → SSH
3. 填写：Remote host = 你的服务器公网IP，Username = root
4. 输入密码登录

### macOS / Linux 用户
```bash
ssh root@你的服务器IP
# 输入密码
```

---

## 三、安装基础环境

以下命令全部在服务器上执行：

### 3.1 系统更新
```bash
apt update && apt upgrade -y
```

### 3.2 安装 JDK 17
```bash
apt install openjdk-17-jdk -y
java -version
# 看到 openjdk version "17.x" 即成功
```

### 3.3 安装 MySQL 8.0
```bash
apt install mysql-server -y
systemctl start mysql
systemctl enable mysql

# 设置 root 密码
mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'QuestCert@2026'; FLUSH PRIVILEGES;"

# 创建数据库
mysql -u root -p'QuestCert@2026' -e "CREATE DATABASE quest_cert DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;"

# 验证
mysql -u root -p'QuestCert@2026' -e "SHOW DATABASES;"
```

### 3.4 安装 Redis
```bash
apt install redis-server -y

# 设置密码
sed -i 's/# requirepass foobared/requirepass QuestCertRedis2026/' /etc/redis/redis.conf

# 只允许本机访问
sed -i 's/^bind .*/bind 127.0.0.1/' /etc/redis/redis.conf

systemctl restart redis
systemctl enable redis

# 验证
redis-cli -a QuestCertRedis2026 ping
# 返回 PONG
```

### 3.5 安装 Nginx
```bash
apt install nginx -y
systemctl start nginx
systemctl enable nginx

# 验证：浏览器访问 http://你的服务器IP 看到 Nginx 欢迎页
```

### 3.6 安装 Node.js（构建前端用）
```bash
curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
apt install nodejs -y
npm config set registry https://registry.npmmirror.com
node -v && npm -v
```

### 3.7 安装 Maven
```bash
apt install maven -y
mvn -version
```

### 3.8 安装 Git
```bash
apt install git -y
```

---

## 四、部署项目

### 4.1 获取代码
```bash
mkdir -p /opt/quest-cert
cd /opt/quest-cert
git clone https://github.com/your-org/quest-cert.git .
```

### 4.2 配置环境变量
```bash
cp .env.example .env
nano .env
```

**修改以下关键项**（按 Ctrl+O 保存，Ctrl+X 退出）：

```bash
# 数据库密码（和上面安装时设置的一致）
MYSQL_PASSWORD=QuestCert@2026

# Redis 密码
REDIS_PASSWORD=QuestCertRedis2026

# JWT 密钥（改成你自己的随机字符串，至少32位）
JWT_SECRET=MyQuestCertProductionJwtSecret2026RandomKey!!

# 生产环境
SPRING_PROFILES_ACTIVE=prod
```

### 4.3 构建后端
```bash
cd /opt/quest-cert/backend
mvn clean package -DskipTests
# 等待 3-5 分钟，看到 BUILD SUCCESS 即成功
# 产物在 target/quest-cert-0.1.0-SNAPSHOT.jar
```

### 4.4 构建前端
```bash
cd /opt/quest-cert/frontend
npm install
npm run build
# 产物在 dist/ 目录
```

### 4.5 部署前端到 Nginx
```bash
# 复制前端文件
rm -rf /var/www/quest-cert
cp -r /opt/quest-cert/frontend/dist /var/www/quest-cert
```

---

## 五、配置 Nginx

```bash
cat > /etc/nginx/sites-available/quest-cert << 'NGINX'
server {
    listen 80;
    server_name _;  # 后续改为你的域名

    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;

    # 前端
    location / {
        root /var/www/quest-cert;
        index index.html;
        try_files $uri $uri/ /index.html;

        # 静态资源缓存
        location ~* \.(js|css|png|jpg|ico|svg|woff2?)$ {
            expires 30d;
        }
    }

    # 后端 API
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        client_max_body_size 20m;
        proxy_read_timeout 120s;
    }
}
NGINX

# 启用配置
ln -sf /etc/nginx/sites-available/quest-cert /etc/nginx/sites-enabled/
rm -f /etc/nginx/sites-enabled/default

# 测试并重启
nginx -t && systemctl restart nginx
```

---

## 六、配置后端为系统服务

```bash
cat > /etc/systemd/system/quest-cert.service << 'SERVICE'
[Unit]
Description=Quest-Cert Backend
After=mysql.service redis.service
Wants=mysql.service redis.service

[Service]
User=root
WorkingDirectory=/opt/quest-cert/backend
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m \
    -Dspring.profiles.active=prod \
    -Dspring.datasource.password=QuestCert@2026 \
    -Dspring.data.redis.password=QuestCertRedis2026 \
    -Djwt.secret=MyQuestCertProductionJwtSecret2026RandomKey!! \
    /opt/quest-cert/backend/target/quest-cert-0.1.0-SNAPSHOT.jar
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

# 查看日志
journalctl -u quest-cert -f
```

---

## 七、验证部署

```bash
# 后端健康检查
curl http://localhost:8080/api/health

# 前端访问（浏览器）
# http://你的服务器IP
```

如果一切正常，你应该能看到 Quest-Cert 登录页面。

---

## 八、配置域名和 HTTPS

### 8.1 购买域名
阿里云控制台 → 域名 → 注册域名（如 `exam.example.com`）

### 8.2 域名解析
域名管理 → 解析设置 → 添加记录：

| 类型 | 主机记录 | 记录值 |
|------|----------|--------|
| A | @ | 你的服务器IP |
| A | www | 你的服务器IP |

### 8.3 ICP 备案
阿里云控制台 → ICP 备案 → 按流程提交（约 7-20 工作日）

> ⚠️ 国内服务器必须完成备案才能使用域名访问。备案期间可以用 IP 访问。

### 8.4 申请免费 SSL 证书

**方式 A：阿里云免费证书**
1. 控制台 → SSL 证书 → 免费证书 → 申请
2. 下载 Nginx 格式证书
3. 上传到服务器：
```bash
mkdir -p /etc/nginx/ssl
# 将下载的 .pem 和 .key 文件上传到 /etc/nginx/ssl/
```

**方式 B：Let's Encrypt（推荐）**
```bash
apt install certbot python3-certbot-nginx -y
certbot --nginx -d exam.example.com
# 按提示输入邮箱，同意条款
# 自动配置好 HTTPS

# 设置自动续期
certbot renew --dry-run
```

### 8.5 更新 Nginx 配置（使用域名）
```bash
nano /etc/nginx/sites-available/quest-cert
# 将 server_name _; 改为 server_name exam.example.com;

nginx -t && systemctl restart nginx
```

---

## 九、安全加固（上线前必做）

### 9.1 修改默认密码

```bash
mysql -u root -p'QuestCert@2026' quest_cert

-- 修改管理员登录密钥
UPDATE sys_admin_secret SET secret_key = '你的新密钥' WHERE id = 1;

-- 管理员登录后在界面修改 admin 密码
```

### 9.2 关闭 Swagger（生产环境）
编辑 `/opt/quest-cert/backend/src/main/resources/application-prod.yml`：
```yaml
springdoc:
  swagger-ui:
    enabled: false
```

### 9.3 配置防火墙
```bash
ufw enable
ufw allow 22     # SSH
ufw allow 80     # HTTP
ufw allow 443    # HTTPS
ufw deny 3306    # 禁止外部访问 MySQL
ufw deny 6379    # 禁止外部访问 Redis
ufw status
```

---

## 十、数据备份

```bash
# 创建备份脚本
cat > /opt/quest-cert/backup.sh << 'SCRIPT'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
DIR=/opt/quest-cert/backup
mkdir -p $DIR
mysqldump -u root -p'QuestCert@2026' quest_cert | gzip > $DIR/db_$DATE.sql.gz
find $DIR -name "*.sql.gz" -mtime +30 -delete
echo "[$DATE] Backup done"
SCRIPT

chmod +x /opt/quest-cert/backup.sh

# 每天凌晨3点自动备份
(crontab -l 2>/dev/null; echo "0 3 * * * /opt/quest-cert/backup.sh >> /var/log/quest-cert-backup.log 2>&1") | crontab -
```

---

## 十一、更新部署

当代码更新后：
```bash
cd /opt/quest-cert
git pull

# 重新构建后端
cd backend
mvn clean package -DskipTests
systemctl restart quest-cert

# 重新构建前端
cd ../frontend
npm install
npm run build
cp -r dist/* /var/www/quest-cert/

# 完成
```

---

## 十二、常见问题

| 问题 | 解决 |
|------|------|
| 浏览器访问 IP 无反应 | 检查安全组是否开放 80 端口 |
| 502 Bad Gateway | 后端没启动：`systemctl status quest-cert` 查看 |
| 域名无法访问 | 检查域名解析和 ICP 备案 |
| HTTPS 证书错误 | 检查证书文件路径是否正确 |
| 数据库连接失败 | 检查 MySQL 密码配置是否一致 |
| 磁盘满了 | `df -h` 查看，清理旧日志和备份 |

---

## 十三、费用参考

| 项目 | 规格 | 月费(约) |
|------|------|----------|
| ECS 2核4G | 包年包月 | ¥100-200 |
| ECS 4核8G | 包年包月 | ¥300-500 |
| 域名 | .com | ¥60/年 |
| SSL 证书 | Let's Encrypt | 免费 |
| 总计（最低） | | **¥100-200/月** |

> 💡 新用户可使用阿里云新人优惠，首年低至 ¥90/年。
