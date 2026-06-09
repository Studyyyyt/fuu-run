#!/bin/bash

# ============================================
# 福U跑腿 - 一键构建脚本（新手版）
# 用法: ./build-all.sh
# 作用: 自动编译前后端代码，重新构建镜像并启动服务
# ============================================

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # 无颜色

# 获取脚本所在目录（项目根目录）
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR" || exit 1

echo ""
echo "=========================================="
echo -e "  ${BLUE}福U跑腿 - 一键构建脚本${NC}"
echo "=========================================="
echo ""

# 检查 Docker 是否运行
echo -e "${BLUE}[1/6] 检查 Docker 环境...${NC}"
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker 未运行！${NC}"
    echo "请先启动 Docker Desktop 或 Docker 服务，然后重新运行此脚本。"
    exit 1
fi
if ! docker compose version > /dev/null 2>&1 && ! docker-compose version > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker Compose 未安装！${NC}"
    echo "请安装 Docker Compose 后重试。"
    exit 1
fi
# 兼容旧版 docker-compose 和新版 docker compose
if docker compose version > /dev/null 2>&1; then
    COMPOSE_CMD="docker compose"
else
    COMPOSE_CMD="docker-compose"
fi
echo -e "${GREEN}✓ Docker 环境正常${NC}"
echo ""

# 检查 .env 文件是否存在
echo -e "${BLUE}[2/6] 检查配置文件...${NC}"
ENV_FILE=""
if [ -f ".env" ]; then
    ENV_FILE=".env"
    echo -e "${GREEN}✓ 项目根目录 .env 已存在${NC}"
elif [ -f "deploy/.env" ]; then
    ENV_FILE="deploy/.env"
    echo -e "${GREEN}✓ deploy/.env 已存在${NC}"
else
    echo -e "${YELLOW}⚠ .env 文件不存在，正在从模板创建...${NC}"
    if [ -f "deploy/.env.example" ]; then
        cp deploy/.env.example deploy/.env
        echo -e "${YELLOW}⚠ 请编辑 deploy/.env 文件，填入你的配置后再运行此脚本。${NC}"
        echo "   关键配置项：MYSQL_PASSWORD、JWT_SECRET_KEY、WX_APPID、WX_SECRET"
        exit 1
    else
        echo -e "${YELLOW}⚠ .env 文件不存在，使用默认配置继续...${NC}"
    fi
fi
echo ""

# 编译后端
echo -e "${BLUE}[3/6] 编译后端代码...${NC}"
echo "   （首次编译需要下载依赖，可能需要 5-10 分钟，请耐心等待）"
echo ""

docker run --rm \
    -v "${SCRIPT_DIR}/fuu-run:/app" \
    -v "$HOME/.m2:/root/.m2" \
    -w /app \
    maven:3.8-eclipse-temurin-17 \
    mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo ""
    echo -e "${RED}[错误] 后端编译失败！${NC}"
    echo "请查看上面的报错信息，常见原因："
    echo "  1. 网络问题导致 Maven 依赖下载失败 — 请检查网络并重试"
    echo "  2. 代码语法错误 — 请检查最近的代码修改"
    exit 1
fi

echo ""
echo -e "${GREEN}✓ 后端编译成功${NC}"
echo ""

# 编译前端
echo -e "${BLUE}[4/6] 编译管理后台前端...${NC}"
echo ""

if [ ! -d "fuu-run-admin" ]; then
    echo -e "${YELLOW}⚠ fuu-run-admin 目录不存在，跳过前端编译${NC}"
else
    cd "fuu-run-admin"

    # 检查是否有 node_modules，没有则安装依赖
    if [ ! -d "node_modules" ]; then
        echo "   正在安装前端依赖..."
        npm install
    fi

    # 编译生产环境
    npm run build

    if [ $? -ne 0 ]; then
        echo ""
        echo -e "${RED}[错误] 前端编译失败！${NC}"
        echo "请查看上面的报错信息。"
        exit 1
    fi

    echo -e "${GREEN}✓ 前端编译成功${NC}"
    cd "$SCRIPT_DIR"
fi
echo ""

# 复制 .env 到 deploy/（确保 deploy/ 目录有配置）
if [ -n "$ENV_FILE" ] && [ "$ENV_FILE" = ".env" ]; then
    cp .env deploy/.env
fi

# 重建并启动服务
echo -e "${BLUE}[5/6] 重新构建并启动 Docker 服务...${NC}"
echo "   （这会重新构建前后端镜像，并启动所有服务）"
echo ""

cd deploy
$COMPOSE_CMD down
$COMPOSE_CMD up -d --build

if [ $? -ne 0 ]; then
    echo ""
    echo -e "${RED}[错误] Docker 服务启动失败！${NC}"
    echo "请检查 deploy/docker-compose.yml 配置是否正确。"
    exit 1
fi

echo -e "${GREEN}✓ Docker 服务已启动${NC}"
echo ""

# 等待服务启动并检查健康状态
echo -e "${BLUE}[6/6] 等待服务就绪...${NC}"
echo ""

MAX_WAIT=60
WAITED=0
echo -n "   检查 MySQL 健康状态"
while [ $WAITED -lt $MAX_WAIT ]; do
    if $COMPOSE_CMD ps mysql | grep -q "healthy"; then
        echo -e " ${GREEN}✓${NC}"
        break
    fi
    echo -n "."
    sleep 2
    WAITED=$((WAITED + 2))
done

if [ $WAITED -ge $MAX_WAIT ]; then
    echo -e " ${YELLOW}⚠ 超时，但可能仍在启动中${NC}"
fi

WAITED=0
echo -n "   检查后端服务状态"
while [ $WAITED -lt $MAX_WAIT ]; do
    LOG_OUTPUT=$($COMPOSE_CMD logs --tail 5 backend 2>&1)
    if echo "$LOG_OUTPUT" | grep -q "启动成功"; then
        echo -e " ${GREEN}✓${NC}"
        break
    fi
    echo -n "."
    sleep 2
    WAITED=$((WAITED + 2))
done

if [ $WAITED -ge $MAX_WAIT ]; then
    echo -e " ${YELLOW}⚠ 超时，但可能仍在启动中${NC}"
fi

cd "$SCRIPT_DIR"

echo ""
echo "=========================================="
echo -e "  ${GREEN}✅ 构建完成！${NC}"
echo "=========================================="
echo ""
echo -e "服务地址："
echo -e "  ${BLUE}管理后台${NC}: http://localhost:8000"
echo -e "  ${BLUE}后端 API${NC}: http://localhost:8081"
echo -e "  ${BLUE}WebSocket${NC}: ws://localhost:4400/ws"
echo ""
echo -e "常用命令："
echo -e "  查看日志: ${YELLOW}$COMPOSE_CMD logs -f backend${NC}"
echo -e "  停止服务: ${YELLOW}$COMPOSE_CMD down${NC}"
echo -e "  重启服务: ${YELLOW}$COMPOSE_CMD restart${NC}"
echo ""
