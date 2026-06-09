# Docker 部署与运维手册

## 1. 概述

本文档记录福U跑腿（社区生活服务平台）的 Docker 化部署配置，涵盖本地开发环境、测试环境的容器化部署方案。

## 2. 技术架构

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Nginx     │────▶│  Spring Boot│────▶│    MySQL    │     │    Redis    │
│  (前端)      │     │   (后端)     │     │   (数据库)   │     │   (缓存)     │
│  端口: 8000  │     │ 端口:8081   │     │  端口: 3306  │     │  端口: 6379  │
│             │     │ WS: 4400    │     │             │     │             │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

| 服务 | 容器名 | 镜像 | 端口映射 | 说明 |
|------|--------|------|---------|------|
| MySQL | fuu-mysql | mysql:8.0 | 3306:3306 | 数据持久化到 mysql_data |
| Redis | fuu-redis | redis:7-alpine | 6379:6379 | 数据持久化到 redis_data |
| 后端 | fuu-backend | 本地构建 | 8081:8081, 4400:4400 | Spring Boot + Undertow + Netty WS |
| 前端 | fuu-frontend | 本地构建 | 8000:80 | Nginx 静态资源 + 反向代理 |

## 3. 快速启动

### 3.1 前置条件

- Docker Engine 20.10+
- Docker Compose v2+
- 本地已构建后端 JAR 包 (`fuu-run/fuu-admin/target/fuu-admin.jar`)

### 3.2 首次部署

```bash
# 进入项目根目录
cd /Users/cherry/Documents/github/fuu-run-master

# 构建并启动所有服务
docker compose up -d --build

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f
```

### 3.3 单独重启某个服务

```bash
# 仅重启后端（修改配置后）
docker compose up -d --force-recreate backend

# 仅重启前端（修改 nginx 配置或重新构建后）
docker compose up -d --force-recreate frontend

# 重启 MySQL
docker compose restart mysql
```

## 4. 配置文件说明

### 4.1 后端配置 (`application-docker.yml`)

位于 `fuu-run/fuu-admin/src/main/resources/application-docker.yml`

核心配置项：

| 配置项 | 默认值 | 环境变量覆盖 | 说明 |
|--------|--------|-------------|------|
| MySQL URL | `jdbc:mysql://mysql:3306/fuudb?...allowPublicKeyRetrieval=true` | - | 容器内通过服务名 `mysql` 连接 |
| MySQL 密码 | `123456` | `MYSQL_PASSWORD` | 生产环境必须修改 |
| Redis 地址 | `redis` | - | 容器内通过服务名 `redis` 连接 |
| JWT 密钥 | `docker-default-jwt-key-change-in-production` | `JWT_SECRET_KEY` | 生产环境必须修改 |
| 微信小程序 | 空 | `WX_APPID`, `WX_SECRET` | 小程序登录必需 |
| 微信支付 | 空 | `WX_PAY_MCHID`, `WX_PAY_APIV3KEY` | 支付功能必需 |
| 高德地图 | 空 | `AMAP_KEY` | 地址解析必需 |
| 邮箱配置 | 空 | `EMAIL_HOST`, `EMAIL_USER` | 工单通知必需 |

### 4.2 Nginx 配置 (`nginx.conf`)

```nginx
# 前端静态资源
location / {
    root /usr/share/nginx/html;
    try_files $uri $uri/ /index.html;
}

# 后端 API 代理
location /api/ {
    proxy_pass http://backend:8081/;
}

# 前端 /dev/ 接口代理（Umi 请求前缀）
location /dev/ {
    proxy_pass http://backend:8081/;
}

# WebSocket 代理
location /ws {
    proxy_pass http://backend:4400;
    proxy_http_version 1.1;
    proxy_set_header Upgrade $http_upgrade;
    proxy_set_header Connection "upgrade";
}
```

### 4.3 环境变量注入

```bash
# 示例：启动时传入环境变量
docker compose up -d -e MYSQL_PASSWORD=your_password -e JWT_SECRET_KEY=your_secret
```

## 5. 常见问题排查

### 5.1 后端容器反复重启

**现象**：`docker ps` 中 backend 状态为 `Restarting`

**排查步骤**：

```bash
# 查看最近日志
docker logs fuu-backend --tail 100
```

| 错误关键字 | 原因 | 解决方案 |
|-----------|------|---------|
| `Public Key Retrieval is not allowed` | MySQL 8.0 认证插件问题 | 已在 JDBC URL 中添加 `allowPublicKeyRetrieval=true` |
| `Connection refused` | MySQL 未就绪 | 检查 `depends_on` 健康检查是否通过 |
| `WxPayService.setConfig` NPE | 微信支付空配置 | `WxPayAutoConfiguration` 已添加空保护 |
| `Redis AUTH failed` | Redis 密码不匹配 | 确保 `spring.redis.password` 与 Redis 实际密码一致（无密码则注释） |
| `Undertow stopping` | Bean 初始化失败 | 查看更前面的异常堆栈 |

### 5.2 前端页面空白或 404

**排查**：

```bash
# 检查 nginx 配置是否挂载正确
docker exec fuu-frontend cat /etc/nginx/conf.d/default.conf

# 检查 dist 文件是否存在
docker exec fuu-frontend ls -la /usr/share/nginx/html/
```

### 5.3 登录成功但后续请求 401

**原因**：Sa-Token 默认配置 `is-concurrent: false`，同一账号多次登录会踢掉之前的 Token。

**解决**：
- 单人单设备使用时正常
- 如需多设备并发登录，修改 `application-docker.yml`：

```yaml
sa-token:
  is-concurrent: true
```

### 5.4 图片无法显示（ERR_NAME_NOT_RESOLVED）

**原因**：前端头像/Logo 使用了线上七牛云域名 `qiniu.singoval.com`，本地 Docker 环境无法解析。

**影响**：仅影响图片展示，不影响功能逻辑。

**解决**：本地测试时可忽略，或替换为本地图片地址。

## 6. 数据持久化

| 卷名 | 挂载路径 | 说明 |
|------|---------|------|
| mysql_data | /var/lib/mysql | MySQL 数据文件 |
| redis_data | /data | Redis 数据文件 |

**数据备份**：

```bash
# 备份数据库
docker exec fuu-mysql mysqldump -uroot -p123456 fuudb > backup_$(date +%Y%m%d).sql

# 恢复数据库
docker exec -i fuu-mysql mysql -uroot -p123456 fuudb < backup_20250607.sql
```

## 7. 健康检查

```bash
# MySQL 健康检查
docker exec fuu-mysql mysqladmin -uroot -p123456 ping

# Redis 健康检查
docker exec fuu-redis redis-cli ping

# 后端健康检查
curl http://localhost:8081/actuator/health

# 前端健康检查
curl -I http://localhost:8000
```

## 8. 生产环境部署建议

1. **修改所有默认密码**：MySQL root 密码、JWT 密钥、Redis 密码（如启用）
2. **启用 HTTPS**：Nginx 配置 SSL 证书
3. **限制端口暴露**：仅暴露 80/443，关闭 3306、6379、8081 的外部映射
4. **日志收集**：配置 Docker 日志驱动，接入 ELK 或 Loki
5. **监控告警**：接入 Prometheus + Grafana 监控 JVM、MySQL、Redis
