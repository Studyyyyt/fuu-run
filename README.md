# 福U跑腿（Fuu-Run）

福U跑腿是一款面向校园/社区场景的综合性跑腿服务平台，采用前后端分离架构，基于 Spring Boot + Vue + Uni-app 开发。项目包含管理后台（Ant Design Pro）和微信小程序端，支持代取快递、代购餐食、万能帮等跑腿服务。

> 声明：本项目仅用于学习交流目的，如需商用或二次开发，请遵守相关法律法规并自行承担合规责任。

---

## 目录

1. [技术栈](#技术栈)
2. [项目结构](#项目结构)
3. [环境要求](#环境要求)
4. [快速开始（Docker 一键部署）](#快速开始docker-一键部署)
5. [环境变量说明](#环境变量说明)
6. [本地开发与构建](#本地开发与构建)
7. [服务器 Docker 部署](#服务器-docker-部署)
8. [HTTPS 与域名配置](#https-与域名配置)
9. [微信小程序发布](#微信小程序发布)
10. [微信支付证书配置](#微信支付证书配置)
11. [管理后台访问](#管理后台访问)
12. [常见问题](#常见问题)
13. [维护与升级](#维护与升级)

---

## 技术栈

### 后端

| 技术 | 说明 | 版本 |
| --- | --- | --- |
| Spring Boot | 容器 + MVC 框架 | 2.7.6 |
| Sa-Token | 权限认证（JWT 模式） | 1.37.0 |
| MyBatis-Plus | ORM 框架 | 3.5.4 |
| Redis | 分布式缓存 / 队列 | 7.x |
| MySQL | 关系型数据库 | 8.0 |
| Redisson | 分布式锁 / 延迟队列 | 3.20.1 |
| Netty | WebSocket 服务 | 4.1.x |
| Undertow | Web 容器 | 2.7.x |

### 前端

| 技术 | 说明 | 版本 |
| --- | --- | --- |
| Umi Max / Ant Design Pro | 管理后台 | 4.x / 6.x |
| Vue 3 | 小程序端框架 | 3.x |
| Uni-app | 跨平台小程序开发 | 3.x |
| NutUI | 小程序组件库 | 1.8.x |

---

## 项目结构

```text
fuu-run-master/
├── fuu-run/                    # 后端多模块 Maven 项目
│   ├── fuu-admin/              # 服务入口（Controller + 启动类）
│   ├── fuu-framework/          # 框架核心（配置、异常、WebSocket）
│   ├── fuu-common/             # 通用模块（枚举、工具类、基础实体）
│   ├── fuu-system/             # 系统模块（用户 / 权限 / OSS / 钱包）
│   ├── fuu-order/              # 订单模块（订单 / 地址 / 学校 / 申诉）
│   ├── fuu-payment/            # 支付模块（微信支付 / 资金流水）
│   ├── fuu-oss/                # OSS 对象存储模块
│   └── pom.xml                 # 父 POM
├── fuu-run-admin/              # 管理后台前端（Umi Max）
├── fuu-run-uni/                # 微信小程序端（Uni-app）
├── deploy/                     # Docker 部署配置
│   ├── docker-compose.yml      # 开发/测试构建版
│   ├── docker-compose.package.yml  # 镜像交付版
│   ├── Dockerfile.backend      # 后端镜像
│   ├── Dockerfile.frontend     # 前端镜像
│   ├── nginx.conf              # Nginx 配置
│   └── .env.example            # 环境变量模板
├── init.sql                    # 数据库初始化脚本
├── build-all.sh                # 一键构建脚本
└── README.md                   # 本文件
```

---

## 环境要求

- JDK 1.8+（构建/运行镜像已使用 JDK 17，但源码兼容 Java 8）
- Maven 3.8+
- Node.js 16+
- Docker + Docker Compose
- MySQL 8.0
- Redis 6+

---

## 快速开始（Docker 一键部署）

> 适合本地测试或服务器初次部署，可快速拉起完整服务。

```bash
# 1. 克隆项目
git clone <仓库地址>
cd fuu-run-master

# 2. 交互式配置环境变量（按提示填写即可）
./scripts/setup-env.sh

# 3. 初始化数据库
mysql -u root -p < init.sql

# 4. 一键构建并启动（会自动编译前后端、构建镜像、启动容器）
./build-all.sh

# 5. 等待服务就绪
# 管理后台：http://localhost:8000
# 后端 API：http://localhost:8081
# WebSocket：ws://localhost:4400/ws
```

---

## 环境变量说明

所有敏感配置统一放在 `deploy/.env`，**切勿提交到 Git**。

| 变量名 | 必填 | 说明 | 示例 |
| --- | --- | --- | --- |
| `MYSQL_PASSWORD` | 是 | MySQL root 密码 | `YourStrongPassword123!` |
| `JWT_SECRET_KEY` | 是 | Sa-Token JWT 签名密钥，建议 32 字节以上 | `openssl rand -base64 32` |
| `REDIS_PASSWORD` | 否 | Redis 密码，无密码留空 | "" |
| `WX_APPID` | 是 | 微信小程序 AppID | `wx1234567890abcdef` |
| `WX_SECRET` | 是 | 微信小程序 AppSecret | "" |
| `WX_TOKEN` | 否 | 微信服务器消息 Token | "" |
| `WX_AES_KEY` | 否 | 微信服务器消息 EncodingAESKey | "" |
| `WX_PAY_APPID` | 是 | 微信支付 AppID（通常与小程序 AppID 一致） | "" |
| `WX_PAY_MCHID` | 是 | 微信支付商户号 | `1234567890` |
| `WX_PAY_APIV3KEY` | 是 | 微信支付 APIv3 密钥 | "" |
| `WX_PAY_PUBLIC_KEY_ID` | 否 | 微信支付公钥 ID（新商户需要） | "" |
| `WX_PAY_RETURN_URL` | 是 | 支付回调地址，必须是公网 HTTPS | `https://your-domain.com/notify/payNotify` |
| `WX_PAY_REFUND_URL` | 是 | 退款回调地址，必须是公网 HTTPS | `https://your-domain.com/notify/refundNotify` |
| `AMAP_KEY` | 是 | 高德地图 Web 服务 Key | "" |
| `EMAIL_HOST` | 否 | 邮箱 SMTP 服务器 | `smtp.example.com` |
| `EMAIL_USER` | 否 | 邮箱账号 | `your@email.com` |
| `EMAIL_PASS` | 否 | 邮箱密码/授权码 | "" |

生成强密码/密钥：

```bash
openssl rand -base64 16   # MySQL 密码
openssl rand -base64 32   # JWT 密钥
```

---

## 本地开发与构建

### 后端

```bash
cd fuu-run
mvn clean package -DskipTests
```

编译产物：`fuu-run/fuu-admin/target/fuu-admin.jar`

### 管理后台

```bash
cd fuu-run-admin
cp .env.example .env
npm install
npm run start:dev    # 本地开发
npm run build        # 生产构建
```

构建产物：`fuu-run-admin/dist/`

### 小程序端

```bash
cd fuu-run-uni
cp .env.example .env.development       # 开发环境
cp .env.production.example .env.production  # 生产环境
npm install
npm run dev:mp-weixin          # 开发调试
npm run build:mp-weixin        # 生产构建
```

构建产物：`fuu-run-uni/dist/build/mp-weixin/`

---

## 服务器 Docker 部署

生产环境部署详见 [`docs/05-Docker部署与运维手册.md`](docs/05-Docker部署与运维手册.md)，下面是核心流程：

```bash
# 1. 上传代码到服务器
git clone <仓库地址> /opt/fuu-run
cd /opt/fuu-run

# 2. 交互式配置环境变量
./scripts/setup-env.sh

# 3. 初始化数据库
mysql -u root -p < init.sql

# 4. 准备证书（微信支付 + HTTPS）
mkdir -p deploy/cert
cp /path/to/apiclient_cert.pem deploy/cert/
cp /path/to/apiclient_key.pem deploy/cert/

# 5. 编译并启动
./build-all.sh
```

离线交付场景（目标服务器无外网）：

```bash
# 在有网络的机器上打包交付目录
./scripts/setup-env.sh
./build-jiaofu.sh

# 将 jiaofu/ 复制到服务器后执行
./jiaofu/start.sh
```

---

## HTTPS 与域名配置

生产环境强烈建议使用 HTTPS。推荐方案：**容器外 Nginx 反向代理 + SSL 证书**。

示例 Nginx 配置：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate /path/to/fullchain.pem;
    ssl_certificate_key /path/to/privkey.pem;

    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8081/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location /ws {
        proxy_pass http://127.0.0.1:4400;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_read_timeout 86400;
    }
}
```

注意：

- 微信小程序要求后端域名、WebSocket 域名、uploadFile 域名都配置在「开发管理 -> 开发设置 -> 服务器域名」中，且必须为 HTTPS/WSS。
- 微信支付回调地址必须是微信服务器能访问到的公网 HTTPS 地址。

---

## 微信小程序发布

1. 申请微信小程序账号，获取 `AppID` 和 `AppSecret`。
2. 修改 `fuu-run-uni/manifest.json` 中 `mp-weixin.appid` 为真实值。
3. 修改 `fuu-run-uni/.env.production`：

```bash
VITE_API_DOMAIN=your-domain.com
VITE_API_PROTOCOL=https
VITE_WS_DOMAIN=your-domain.com
VITE_WS_PROTOCOL=wss
```

4. 执行生产构建：

```bash
cd fuu-run-uni
npm install
npm run build:mp-weixin
```

5. 使用 HBuilder X 或微信开发者工具导入 `dist/build/mp-weixin`，上传体验版/提交审核。
6. 在微信公众平台配置服务器域名、业务域名、WebSocket 域名。

---

## 微信支付证书配置

微信支付需要以下证书/密钥文件：

| 文件 | 用途 | 放置位置 |
| --- | --- | --- |
| `apiclient_cert.pem` | 商户证书 | `cert/apiclient_cert.pem` |
| `apiclient_key.pem` | 商户私钥 | `cert/apiclient_key.pem` |
| `wxpay_public_key.pem` | 微信支付公钥（新商户） | `cert/wxpay_public_key.pem` |

文件在容器内挂载到 `/app/cert/`，并通过 `deploy/.env` 中的 `WX_PAY_*` 变量引用。

详细配置请参考 `docs/11-微信支付配置指南.md`。

---

## 管理后台访问

- 默认地址：`http://localhost:8000`（生产环境请通过 HTTPS 域名访问）
- 默认管理员账号：在 `init.sql` 中查找 `sys_user` 表第一条记录，或根据业务初始化逻辑确定
- 账号类型：超级管理员 `userType = 0`，其他角色按权限配置

---

## 常见问题

### 1. 后端启动报错 "JWT_SECRET_KEY 不能为空"

确认 `deploy/.env` 中已设置 `JWT_SECRET_KEY`，且 `docker compose up` 前已重新构建镜像（旧镜像可能未读取新 .env）。

### 2. 微信小程序真机调试无法连接后端

- 真机无法访问 `localhost`，需使用公网域名或内网穿透（如 ngrok）。
- 检查 `fuu-run-uni/.env.production` 中的域名是否为 HTTPS。
- 检查微信公众平台「服务器域名」是否已配置。

### 3. 支付回调失败

- 回调地址必须是公网 HTTPS。
- 检查 `cert/` 目录是否正确挂载到容器。
- 检查 `WX_PAY_RETURN_URL` 和 `WX_PAY_REFUND_URL` 是否与 Nginx 配置一致。

### 4. WebSocket 连接失败

- 检查防火墙是否放行 4400 端口（或通过 Nginx 反向代理 WSS）。
- 检查微信公众平台是否配置 WSS 域名。

### 5. 数据库中文乱码

确认 MySQL 字符集为 `utf8mb4`，已在 `deploy/docker-compose.yml` 中配置。

---

## 维护与升级

### 数据库变更

当前项目使用 `init.sql` 初始化，**未引入 Flyway**。后续结构变更时：

1. 在 `init.sql` 中追加新的 `ALTER TABLE` 语句（仅对新部署生效）。
2. 对已部署环境，手动在 MySQL 中执行增量 SQL。
3. 建议后续引入 Flyway 或 Liquibase 做版本化管理。

### 日志查看

- 后端日志：`data/logs/backend/project.YYYY-MM-DD.i.log`
- Nginx 日志：`data/logs/nginx/`
- 容器日志：`docker compose logs -f <service>`

### 备份建议

- 定期备份 MySQL：`mysqldump -u root -p fuudb > fuudb_backup.sql`
- 定期备份 `deploy/.env` 和 `cert/` 目录。

### 安全提醒

- `deploy/.env` 和 `cert/` **不要提交到 Git**，已在 `.gitignore` 中排除。
- 生产环境关闭 Swagger：`SPRING_PROFILES_ACTIVE=docker` 或 `prod`。
- actuator 健康端点仅保留 `/actuator/health`，其余端点需要登录才能访问。
- 定期更新依赖版本，关注 Spring Boot、Sa-Token、MySQL 驱动等安全公告。

---

## 相关文档

- `docs/05-Docker部署与运维手册.md`
- `docs/07-管理后台功能验收清单.md`
- `docs/08-小程序端开发指南.md`
- `docs/11-微信支付配置指南.md`
- `docs/12-上线前完成清单.md`
- `docs/运维手册.md`

---

<div align="center">
感谢使用福U跑腿，如果觉得项目不错，欢迎给个 Star 支持！
</div>
