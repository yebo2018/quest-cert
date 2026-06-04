# Quest-Cert 认证考试系统 - 云部署文档

## 一、服务器配置推荐

### 1.1 最低配置（50人以内小规模）

| 资源 | 配置 | 说明 |
|------|------|------|
| 云服务器 | 2核4G | 阿里云 ECS / 腾讯云 CVM / 华为云 ECS |
| 系统盘 | 50GB SSD | 系统+应用 |
| 数据盘 | 50GB SSD | MySQL 数据 |
| 带宽 | 5Mbps | 按流量计费更划算 |
| 操作系统 | Ubuntu 22.04 / CentOS 8 | |

**月费估算**：约 150-300 元/月

### 1.2 推荐配置（200-500人中等规模）

| 资源 | 配置 | 说明 |
|------|------|------|
| 应用服务器 | 4核8G × 1 | 后端 + 前端 Nginx |
| 数据库 | 云 RDS MySQL 8.0（2核4G） | 托管数据库，自动备份 |
| 缓存 | 云 Redis（1G） | 托管 Redis |
| 对象存储 | OSS / COS | 存储题目图片等文件（可选） |
| 带宽 | 10Mbps 或 CDN | 前端静态资源走 CDN |
| 操作系统 | Ubuntu 22.04 | |

**月费估算**：约 500-800 元/月

### 1.3 高并发配置（500-2000人大规模考试）

| 资源 | 配置 | 说明 |
|------|------|------|
| 应用服务器 | 4核8G × 2 | Nginx 负载均衡 |
| 数据库 | 云 RDS MySQL 8.0（4核8G，读写分离） | 主从架构 |
| 缓存 | 云 Redis（2G，集群版） | 考试答案缓存 |
| 负载均衡 | SLB / CLB | 应用层负载均衡 |
| CDN | 全站加速 | 静态资源 + API 加速 |
| 对象存储 | OSS / COS | |
| 带宽 | 按流量计费 | |
| 操作系统 | Ubuntu 22.04 | |

**月费估算**：约 1500-3000 元/月

---

## 二、环境依赖

| 组件 | 版本 | 用途 |
|------|------|------|
| JDK | 17+ | 后端运行 |
| Node.js | 18+ | 前端构建（仅构建时需要） |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.0+ | 缓存/会话 |
| Nginx | 1.24+ | 反向代理/静态资源 |
| Docker (可选) | 24+ | 容器化部署 |

---

## 三、部署方式

### 方式一：Docker Compose 一键部署（推荐）

#### 3.1 安装 Docker

```bash
# Ubuntu
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER
sudo systemctl enable docker

# 安装 Docker Compose
sudo apt install docker-compose-plugin
```

#### 3.2 准备配置文件

```bash
# 克隆代码
git clone https://github.com/your-org/quest-cert.git
cd quest-cert

# 创建环境变量文件
cp .env.example .env
vim .env  # 修改为你的配置
```

**`.env` 生产环境必改项**：

```bash
# 数据库密码（务必修改！）
MYSQL_PASSWORD=YourStrongPassword@2026

# JWT 密钥（务必修改！使用随机字符串）
JWT_SECRET=YourRandomJwtSecretKeyAtLeast256BitsLong2026!!

# Redis 密码
REDIS_PASSWORD=YourRedisPassword

# 后端生产环境
SPRING_PROFILES_ACTIVE=prod

# 支付配置（按需开启）
WECHAT_PAY_ENABLED=true
WECHAT_APP_ID=...
# ... 其他支付参数

# 小程序
WECHAT_MINI_APP_ID=...
WECHAT_MINI_APP_SECRET=...
```

#### 3.3 创建生产环境 Docker Compose

```bash
cat > docker-compose.prod.yml << 'YAML'
version: "3.8"

services:
  mysql:
    image: mysql:8.0
    container_name: quest-cert-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_PASSWORD}
      MYSQL_DATABASE: quest_cert
      TZ: Asia/Shanghai
    ports:
      - "127.0.0.1:3306:3306"  # 仅本机访问
    volumes:
      - mysql-data:/var/lib/mysql
      - ./backup:/backup
    command: >
      --character-set-server=utf8mb4
      --collation-server=utf8mb4_general_ci
      --max-connections=500
      --innodb-buffer-pool-size=1G
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: quest-cert-redis
    restart: always
    command: redis-server --requirepass ${REDIS_PASSWORD} --maxmemory 512mb --maxmemory-policy allkeys-lru
    ports:
      - "127.0.0.1:6379:6379"
    volumes:
      - redis-data:/data

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: quest-cert-backend
    restart: always
    environment:
      MYSQL_HOST: mysql
      MYSQL_PORT: 3306
      MYSQL_DATABASE: quest_cert
      MYSQL_USERNAME: root
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
      REDIS_HOST: redis
      REDIS_PORT: 6379
      REDIS_PASSWORD: ${REDIS_PASSWORD}
      SPRING_PROFILES_ACTIVE: prod
      JWT_SECRET: ${JWT_SECRET}
      WECHAT_PAY_ENABLED: ${WECHAT_PAY_ENABLED:-false}
      WECHAT_APP_ID: ${WECHAT_APP_ID:-}
      WECHAT_MCH_ID: ${WECHAT_MCH_ID:-}
      WECHAT_API_V3_KEY: ${WECHAT_API_V3_KEY:-}
      WECHAT_SERIAL_NUMBER: ${WECHAT_SERIAL_NUMBER:-}
      WECHAT_NOTIFY_URL: ${WECHAT_NOTIFY_URL:-}
      ALIPAY_ENABLED: ${ALIPAY_ENABLED:-false}
      ALIPAY_APP_ID: ${ALIPAY_APP_ID:-}
      ALIPAY_PRIVATE_KEY: ${ALIPAY_PRIVATE_KEY:-}
      ALIPAY_PUBLIC_KEY: ${ALIPAY_PUBLIC_KEY:-}
      ALIPAY_NOTIFY_URL: ${ALIPAY_NOTIFY_URL:-}
      ALIPAY_RETURN_URL: ${ALIPAY_RETURN_URL:-}
      WECHAT_MINI_APP_ID: ${WECHAT_MINI_APP_ID:-}
      WECHAT_MINI_APP_SECRET: ${WECHAT_MINI_APP_SECRET:-}
    ports:
      - "127.0.0.1:8080:8080"
    volumes:
      - ./logs:/app/logs
      - ./certs:/app/certs  # 微信支付证书
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_started

  nginx:
    image: nginx:alpine
    container_name: quest-cert-nginx
    restart: always
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/conf.d:/etc/nginx/conf.d
      - ./frontend/dist:/usr/share/nginx/html
      - ./ssl:/etc/nginx/ssl  # SSL证书
    depends_on:
      - backend

volumes:
  mysql-data:
  redis-data:
YAML
```

#### 3.4 Nginx 配置

```bash
mkdir -p nginx/conf.d

cat > nginx/conf.d/quest-cert.conf << 'NGINX'
# HTTP → HTTPS 重定向
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;

    # SSL 证书（可用 Let's Encrypt 免费申请）
    ssl_certificate /etc/nginx/ssl/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/privkey.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Strict-Transport-Security "max-age=31536000" always;

    # 前端静态资源
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;

        # 缓存策略
        location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff2?)$ {
            expires 30d;
            add_header Cache-Control "public, immutable";
        }
    }

    # 后端 API 代理
    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # 文件上传大小限制
        client_max_body_size 20m;

        # 超时设置
        proxy_connect_timeout 60s;
        proxy_read_timeout 120s;
    }

    # 支付回调（确保可达）
    location /api/payment/notify/ {
        proxy_pass http://backend:8080/api/payment/notify/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
NGINX
```

#### 3.5 构建并启动

```bash
# 1. 构建前端
cd frontend
npm install
npm run build  # 生成 dist/ 目录
cd ..

# 2. 启动所有服务
docker compose -f docker-compose.prod.yml up -d --build

# 3. 查看状态
docker compose -f docker-compose.prod.yml ps

# 4. 查看日志
docker compose -f docker-compose.prod.yml logs -f backend
```

#### 3.6 验证部署

```bash
# 健康检查
curl https://your-domain.com/api/health

# 管理员登录
curl -X POST https://your-domain.com/api/auth/admin-login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123456","secretKey":"QC-ADMIN-2026-SECRET"}'
```

---

### 方式二：传统手动部署

#### 步骤概要

```bash
# 1. 安装 JDK 17
apt install openjdk-17-jdk

# 2. 安装 MySQL 8.0
apt install mysql-server-8.0
mysql_secure_installation

# 3. 安装 Redis
apt install redis-server
# 修改 /etc/redis/redis.conf 设置密码

# 4. 安装 Nginx
apt install nginx

# 5. 构建后端
cd backend
mvn clean package -DskipTests
# 产物: target/quest-cert-0.1.0-SNAPSHOT.jar

# 6. 构建前端
cd frontend
npm install && npm run build
# 产物: dist/

# 7. 部署后端（systemd 服务）
cat > /etc/systemd/system/quest-cert.service << SERVICE
[Unit]
Description=Quest-Cert Backend
After=mysql.service redis.service

[Service]
User=www-data
ExecStart=/usr/bin/java -jar -Xms512m -Xmx1024m -Dspring.profiles.active=prod /opt/quest-cert/quest-cert.jar
Restart=always
RestartSec=10
EnvironmentFile=/opt/quest-cert/.env

[Install]
WantedBy=multi-user.target
SERVICE

systemctl enable quest-cert
systemctl start quest-cert

# 8. 部署前端
cp -r frontend/dist/* /var/www/quest-cert/
# 配置 Nginx 指向该目录
```

---

## 四、SSL 证书（HTTPS）

支付回调**必须使用 HTTPS**，否则微信/支付宝无法推送通知。

### 免费证书（Let's Encrypt）

```bash
# 安装 certbot
apt install certbot python3-certbot-nginx

# 申请证书（需要域名已解析到服务器）
certbot --nginx -d your-domain.com

# 自动续期
certbot renew --dry-run
```

### 付费证书

购买后将 `.pem` 文件放入 `ssl/` 目录。

---

## 五、数据库初始化

首次启动时 Flyway 会自动执行所有迁移脚本（V1-V22），无需手动建表。

**首次启动后请立即**：
1. 修改 admin 默认密码
2. 修改管理员登录密钥（`sys_admin_secret` 表）
3. 检查 `sys_config` 中 `payment_enabled` 配置

```sql
-- 修改管理员密钥
UPDATE sys_admin_secret SET secret_key = 'YOUR-NEW-SECRET-KEY' WHERE id = 1;
```

---

## 六、备份策略

```bash
# 创建每日备份脚本
cat > /opt/quest-cert/backup.sh << 'BACKUP'
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR=/opt/quest-cert/backup

mkdir -p $BACKUP_DIR

# 数据库备份
docker exec quest-cert-mysql mysqldump -u root -p"$MYSQL_PASSWORD" quest_cert | gzip > $BACKUP_DIR/db_$DATE.sql.gz

# 保留最近30天
find $BACKUP_DIR -name "*.sql.gz" -mtime +30 -delete

echo "Backup completed: db_$DATE.sql.gz"
BACKUP

chmod +x /opt/quest-cert/backup.sh

# 加入 crontab（每天凌晨3点）
echo "0 3 * * * /opt/quest-cert/backup.sh >> /var/log/quest-cert-backup.log 2>&1" | crontab -
```

---

## 七、监控和告警

### 7.1 健康检查

```bash
# 简单监控脚本
cat > /opt/quest-cert/monitor.sh << 'MONITOR'
#!/bin/bash
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/health)
if [ "$RESPONSE" != "200" ]; then
    echo "[ALERT] Quest-Cert backend is down! HTTP: $RESPONSE" | mail -s "服务告警" admin@your-domain.com
    docker compose -f /opt/quest-cert/docker-compose.prod.yml restart backend
fi
MONITOR

# 每5分钟检查一次
echo "*/5 * * * * /opt/quest-cert/monitor.sh" >> /var/spool/cron/crontabs/root
```

### 7.2 日志管理

```bash
# 后端日志位置
logs/quest-cert.log        # 当天日志
logs/quest-cert.2026-06-03.log  # 历史日志（按天滚动，保留30天）

# 查看实时日志
docker logs -f quest-cert-backend

# 查看错误日志
docker logs quest-cert-backend 2>&1 | grep ERROR
```

---

## 八、性能优化建议

| 场景 | 优化措施 |
|------|----------|
| 大规模并发考试（500+人同时） | JVM 堆内存调至 2G+；数据库连接池调至 100；考试答案先写 Redis 再异步入库 |
| 前端加载慢 | 开启 Gzip；静态资源上 CDN；路由懒加载（已实现） |
| 数据库慢查询 | 开启慢查询日志；为高频查询添加索引；考虑读写分离 |
| 支付高峰 | Redis 分布式锁保护扣款；订单号预生成 |

---

## 九、安全检查清单（上线前必做）

- [ ] 修改 admin 默认密码（`admin123456` → 强密码）
- [ ] 修改管理员登录密钥（数据库 `sys_admin_secret`）
- [ ] 修改 JWT Secret（`.env` 中 `JWT_SECRET`）
- [ ] 修改 MySQL root 密码
- [ ] 修改 Redis 密码
- [ ] 确保数据库端口（3306）和 Redis 端口（6379）不对公网暴露
- [ ] 配置 HTTPS（支付必须）
- [ ] 关闭 Swagger UI（生产环境 `springdoc.swagger-ui.enabled=false`）
- [ ] 检查 CORS 配置仅允许正式域名
- [ ] 配置防火墙，仅开放 80/443 端口
- [ ] 配置数据库自动备份
- [ ] 测试支付回调通知可达

---

## 十、域名和备案

| 要求 | 说明 |
|------|------|
| 域名 | 需要购买域名并解析到服务器 IP |
| ICP备案 | 国内服务器必须备案（约 7-20 工作日） |
| 公安备案 | 涉及支付的网站建议公安备案 |
| 微信支付域名 | 需在商户平台配置支付授权目录和回调域名 |
| 支付宝域名 | 需在开放平台配置应用网关和回调地址 |
| 小程序域名 | 需在微信公众平台配置 request 合法域名 |

---

## 十一、快速部署命令汇总

```bash
# === 完整部署一条龙 ===

# 1. 准备服务器（假设 Ubuntu 22.04，root 登录）
apt update && apt install -y git docker.io docker-compose-plugin

# 2. 克隆代码
git clone https://github.com/your-org/quest-cert.git /opt/quest-cert
cd /opt/quest-cert

# 3. 配置环境变量
cp .env.example .env
nano .env  # 修改密码、密钥、支付参数

# 4. 构建前端
cd frontend && npm install && npm run build && cd ..

# 5. 启动
docker compose -f docker-compose.prod.yml up -d --build

# 6. 验证
curl http://localhost/api/health

# 7. 申请 SSL
apt install certbot python3-certbot-nginx
certbot --nginx -d your-domain.com

# Done! 访问 https://your-domain.com
```
