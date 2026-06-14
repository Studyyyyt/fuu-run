# Docker 部署与运维手册

## 1. 5 分钟快速开始

只需要两条命令，即可在本地或服务器上完成部署：

```bash
# 第一步：交互式配置环境变量（必填）
./scripts/setup-env.sh

# 第二步：编译并启动所有服务
./build-all.sh
```

启动后访问：

- 管理后台：`http://localhost:8000`
- 后端 API：`http://localhost:8081`
- WebSocket：`ws://localhost:4400/ws`

---

## 2. 脚本速查表

| 场景 | 脚本 | 说明 |
| --- | --- | --- |
| 首次配置 | `./scripts/setup-env.sh` | 交互式生成 `deploy/.env`，引导填写所有必填参数 |
| 本地开发/测试 | `./build-all.sh` | 编译前后端 + 构建镜像 + 启动 Docker 服务 |
| 服务器离线交付 | `./build-jiaofu.sh` | 生成 `jiaofu/` 目录，包含镜像 tar 和启动脚本，适合无网环境 |
| 服务器启动 | `cd deploy && ./deploy.sh` | 已有 `deploy/app/` 编译产物时，直接启动服务 |
| 环境清理 | `./clean-docker.sh` | 停止并删除福U跑腿相关的容器、镜像、卷、网络 |
| 快速生成密钥 | `./generate-secrets.sh` | 仅生成随机 MySQL 密码和 JWT 密钥，供参考 |

### 2.1 脚本调用关系

```text
开发/测试：
  ./scripts/setup-env.sh  →  ./build-all.sh

服务器离线交付：
  ./scripts/setup-env.sh  →  ./build-jiaofu.sh
  → 将 jiaofu/ 复制到服务器  →  ./jiaofu/start.sh

服务器已有源码：
  ./scripts/setup-env.sh  →  ./build-all.sh 或手动编译
  → cd deploy && ./deploy.sh
```

---

## 3. 详细部署流程

### 3.1 首次部署（本地或服务器）

```bash
# 1. 进入项目根目录
cd /Users/cherry/Documents/github/fuu-run-master

# 2. 交互式配置（按提示填写即可）
./scripts/setup-env.sh

# 3. 编译并启动
./build-all.sh
```

### 3.2 离线交付部署（无网服务器）

在有网络的机器上：

```bash
./scripts/setup-env.sh
./build-jiaofu.sh
```

将生成的 `jiaofu/` 目录复制到目标服务器：

```bash
scp -r jiaofu/ root@your-server:/opt/
```

在目标服务器上：

```bash
cd /opt/jiaofu
cp .env.example .env
# 编辑 .env 填入真实配置
vim .env
./start.sh
```

### 3.3 仅启动服务（已有编译产物）

如果 `deploy/app/app.jar` 和 `deploy/app/dist/` 已存在：

```bash
cd deploy
./deploy.sh
```

---

## 4. 配置项说明

所有配置统一在 `deploy/.env` 中管理，不要手动编辑 `application.yml`。

### 4.1 必填项

| 配置项 | 说明 | 示例 |
| --- | --- | --- |
| `MYSQL_PASSWORD` | MySQL root 密码 | 自动生成或自定义 |
| `JWT_SECRET_KEY` | JWT 签名密钥 | 建议 32 字节以上 |
| `WX_APPID` | 微信小程序 AppID | `wx1234567890abcdef` |
| `WX_SECRET` | 微信小程序 AppSecret | 从微信公众平台获取 |
| `WX_PAY_APPID` | 微信支付 AppID | 通常与小程序 AppID 一致 |
| `WX_PAY_MCHID` | 微信支付商户号 | `1234567890` |
| `WX_PAY_APIV3KEY` | 微信支付 APIv3 密钥 | 从商户平台获取 |
| `WX_PAY_RETURN_URL` | 支付回调地址 | `https://your-domain.com/notify/payNotify` |
| `WX_PAY_REFUND_URL` | 退款回调地址 | `https://your-domain.com/notify/refundNotify` |
| `AMAP_KEY` | 高德地图 Web 服务 Key | 从高德开放平台获取 |

### 4.2 常见坑

1. **回调地址必须是公网 HTTPS**：微信服务器只接受 HTTPS，且域名需在微信公众平台「服务器域名」中配置。
2. **微信小程序 AppID 要一致**：`WX_APPID` 和 `WX_PAY_APPID` 通常相同。
3. **首次启动前需初始化数据库**：

   ```bash
   mysql -u root -p < init.sql
   ```

4. **微信支付证书**：将 `apiclient_cert.pem`、`apiclient_key.pem` 放到 `deploy/cert/` 目录。

---

## 5. 日常运维命令

### 5.1 查看日志

```bash
# 后端日志
docker compose logs -f backend

# 前端日志
docker compose logs -f frontend

# 全部日志
docker compose logs -f
```

### 5.2 重启服务

```bash
# 重启后端
docker compose restart backend

# 重启全部
docker compose restart
```

### 5.3 数据库备份与恢复

```bash
# 备份
docker exec fuu-mysql mysqldump -uroot -pYourPassword fuudb > backup_$(date +%Y%m%d).sql

# 恢复
docker exec -i fuu-mysql mysql -uroot -pYourPassword fuudb < backup_20250607.sql
```

### 5.4 清理环境

```bash
./clean-docker.sh
```

注意：此脚本会删除容器、镜像、卷和网络，数据也会清空，请谨慎使用。

---

## 6. 常见问题

### 6.1 后端启动报错 "JWT_SECRET_KEY 不能为空"

**原因**：`deploy/.env` 中未配置 JWT 密钥，或启动时未读取到。

**解决**：

```bash
./scripts/setup-env.sh
```

### 6.2 支付回调失败

**原因**：回调地址不是公网 HTTPS，或域名未在微信公众平台配置。

**解决**：

1. 确认 `WX_PAY_RETURN_URL` 以 `https://` 开头
2. 在微信公众平台「开发管理 → 开发设置 → 服务器域名」中添加该域名
3. 确认 `deploy/cert/` 证书正确挂载

### 6.3 管理后台页面空白

**原因**：前端 dist 未正确构建或 Nginx 配置未生效。

**解决**：

```bash
# 检查编译产物是否存在
ls deploy/app/dist/

# 重新构建前端
cd fuu-run-admin && npm run build
```

### 6.4 小程序无法连接后端

**原因**：小程序访问的域名未配置，或使用了 HTTP/localhost。

**解决**：

1. 确认 `fuu-run-uni/.env.production` 中域名为真实 HTTPS 域名
2. 在微信公众平台配置服务器域名和 socket 域名
3. 真机调试时必须使用公网域名，不能用 `localhost`

### 6.5 容器启动失败，提示端口被占用

**原因**：本地已有其他服务占用了 3306、6379、8081、8000 或 4400 端口。

**解决**：

```bash
# 查看端口占用
lsof -i :3306

# 停止占用服务后再启动
./build-all.sh
```

---

## 7. 生产环境建议

1. **启用 HTTPS**：通过 Nginx 反向代理配置 SSL 证书
2. **限制端口暴露**：仅暴露 80/443，关闭 3306、6379 的外网映射
3. **定期备份**：MySQL 数据、`deploy/.env`、`deploy/cert/`
4. **不要提交敏感文件**：`.env`、证书、JAR 包已加入 `.gitignore`
