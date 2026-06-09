# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

福U跑腿（Fuu-Run）—— 基于 Spring Boot + Vue + Uni-app 的校园跑腿服务平台。前后端分离架构，包含管理后台（Ant Design Pro）和微信小程序端（Uni-app）。

## 技术栈

- **后端**: Spring Boot 2.7.6、JDK 1.8、Maven、Sa-Token（权限认证）、MyBatis-Plus（ORM）、Redisson（分布式锁 + 延迟队列）、Netty（WebSocket）、Undertow（Web 容器）
- **数据库**: MySQL 8.0、Redis
- **管理后台前端**: Umi Max (Ant Design Pro)、TypeScript、Node.js 16+
- **小程序端**: Uni-app (Vue 3)、NutUI、HBuilder X 开发

## 项目结构

```
├── fuu-run/                    # 后端多模块 Maven 项目
│   ├── fuu-admin/              # 服务入口（Spring Boot 启动类 + 所有 Controller）
│   ├── fuu-framework/          # 框架核心（配置、全局异常、Netty WebSocket、限流）
│   ├── fuu-common/             # 通用模块（枚举、工具类、BaseEntity/BaseController）
│   ├── fuu-system/             # 系统模块（用户/权限/角色/OSS/钱包）
│   ├── fuu-order/              # 订单模块（订单/地址/学校/标签/跑腿申请/申诉）
│   ├── fuu-payment/            # 支付模块（微信支付/资金流水）
│   ├── fuu-oss/                # OSS 对象存储模块
│   └── pom.xml                 # 父 POM，版本号统一管理
├── fuu-run-admin/              # 管理后台前端（Ant Design Pro）
├── fuu-run-uni/                # 微信小程序端（Uni-app）
├── init.sql                    # 数据库初始化脚本
└── deployment/                 # 服务器部署文档
```

## 模块依赖关系

模块间依赖方向（上层依赖下层）：

- `fuu-admin`（入口）→ `fuu-framework` + `fuu-system` + `fuu-order` + `fuu-payment`
- `fuu-framework` → `fuu-common`
- `fuu-system` → `fuu-common` + `fuu-oss`
- `fuu-order` → `fuu-common` + `fuu-system` + `fuu-payment`
- `fuu-payment` → `fuu-common` + `fuu-system`
- `fuu-oss` → `fuu-common`

**重要**: 所有 Controller 集中在 `fuu-admin` 模块，Service/Mapper/DTO/VO 分散在各业务模块。

## 常用命令

### 后端

```bash
# 构建打包
cd fuu-run && mvn clean package

# 本地开发运行（默认 dev 环境）
cd fuu-run/fuu-admin && mvn spring-boot:run

# 或直接运行启动类: com.karrecy.FuuAdminApplication
```

### 管理后台前端

```bash
cd fuu-run-admin

# 安装依赖
npm install

# 启动开发服务器（默认端口 8000）
npm run start:dev

# 代码检查
npm run lint

# 构建
npm run build
```

### 小程序端

```bash
cd fuu-run-uni

# 安装依赖（sass + dayjs + nutui-uniapp）
npm install

# 使用 HBuilder X 打开项目，运行到微信开发者工具
```

## 核心架构要点

### 1. 订单生命周期自动化（延迟队列）

基于 Redisson 延迟队列实现，队列名定义在 `fuu-common/.../constant/QueueNames.java`：

- `ORDER_PAY_CANCEL` — 超时未支付自动取消（默认 15 分钟）
- `ORDER_PENDING_ACCEPT_CANCEL` — 超时未接单自动取消
- `ORDER_DELIVERED_AUTO_COMPLETE` — 送达后超时自动完成（默认 24 小时）
- `ORDER_PAY_SUCCESS` / `ORDER_REFUND_SUCCESS` — 支付/退款异步回调
- `ORDER_CHAT_STORAGE` / `ORDER_CHAT_NOTIFY` — 聊天消息异步存储/通知

监听器实现位于 `fuu-order/.../listener/`（`OrderListener`、`PayListener`、`ChatListener`），在 `ApplicationReadyEvent` 时注册队列订阅。

### 2. 实时通信（Netty WebSocket）

独立的 Netty WebSocket 服务，与 HTTP 服务分离：

- 端口: `4400`（配置项 `chat.websocket.port`）
- 路径: `/ws`
- 核心类: `NioWebSocketServer`、`NioWebSocketHandler`、`ChannelAuthHandler`
- 通道管理: `NioWebSocketChannelPool`

### 3. 权限认证（Sa-Token）

- Token 名称: `Authorization`，前缀: `Bearer`
- JWT 模式（`sa-token-jwt`）
- 权限实现: `SaPermissionImpl`（`fuu-framework` 模块）
- 多端登录: 同一账号不允许并发登录（`is-concurrent: false`）

### 4. 配置说明

主要配置文件: `fuu-admin/src/main/resources/application.yml`

运行前必须配置：

- `spring.datasource.url/username/password` — MySQL 连接
- `spring.redis.host/port` — Redis 连接
- `amap.key` — 高德地图 API Key
- `wx.miniapp.configs` — 微信小程序 AppID/Secret
- `wx.pay` — 微信支付商户配置（mchId、apiV3Key、回调地址）
- `email` — 邮箱服务器（工单通知）
- `sa-token.jwt-secret-key` — JWT 密钥

微信支付证书（`apiclient_key.pem`、`apiclient_cert.pem`）放置于 `fuu-admin/src/main/resources/cert/`。

环境配置: 默认激活 `dev` profile。`application-dev.yml` 仅覆盖 Redis 配置。

### 5. 数据库初始化

1. 创建数据库 `fuudb`
2. 执行根目录 `init.sql` 初始化表结构和基础数据

### 6. 代码规范

- 实体类 PO 后缀: `*PO`，VO 后缀: `*VO`，DTO 后缀: `*DTO`
- Mapper 继承 `BaseMapperPlus`（自定义扩展基类）
- Controller 继承 `BaseController`
- 逻辑删除字段值: 删除 = `2`，未删除 = `0`
- 主键策略: `ASSIGN_ID`（雪花算法）

## 部署说明

服务器部署文档见 `deployment/快速部署服务器.md`。
