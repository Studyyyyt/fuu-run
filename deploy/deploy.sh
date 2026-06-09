#!/bin/bash

# ============================================
# 福U跑腿 - 服务器部署启动脚本（新手版）
# 用法: ./deploy.sh
# 作用: 检查环境并启动所有 Docker 服务
# ============================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo ""
echo "=========================================="
echo -e "  ${BLUE}福U跑腿 - 服务器部署脚本${NC}"
echo "=========================================="
echo ""

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR" || exit 1

# 检查 Docker
echo -e "${BLUE}[1/4] 检查 Docker 环境...${NC}"
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker 未运行！${NC}"
    exit 1
fi
if docker compose version > /dev/null 2>&1; then
    COMPOSE_CMD="docker compose"
else
    COMPOSE_CMD="docker-compose"
fi
echo -e "${GREEN}✓ Docker 环境正常${NC}"

# 检查 .env
echo ""
echo -e "${BLUE}[2/4] 检查配置文件...${NC}"
if [ ! -f ".env" ]; then
    if [ -f ".env.example" ]; then
        echo -e "${YELLOW}⚠ .env 文件不存在，正在从模板创建...${NC}"
        cp .env.example .env
        echo -e "${RED}[错误] .env 文件刚创建，请编辑填入实际配置后再运行。${NC}"
        echo "   必填项：MYSQL_PASSWORD、JWT_SECRET_KEY、WX_APPID、WX_SECRET"
        exit 1
    else
        echo -e "${RED}[错误] 找不到 .env 或 .env.example 文件！${NC}"
        exit 1
    fi
fi

# 检查编译产物
echo ""
echo -e "${BLUE}[3/4] 检查编译产物...${NC}"
if [ ! -f "app/app.jar" ]; then
    echo -e "${RED}[错误] app/app.jar 不存在！${NC}"
    echo "   请先运行打包脚本，将编译产物复制到 deploy/app/ 目录。"
    exit 1
fi
if [ ! -d "app/dist" ]; then
    echo -e "${RED}[错误] app/dist 目录不存在！${NC}"
    echo "   请先运行打包脚本，将编译产物复制到 deploy/app/ 目录。"
    exit 1
fi
echo -e "${GREEN}✓ 编译产物已就绪${NC}"

# 启动服务
echo ""
echo -e "${BLUE}[4/4] 启动 Docker 服务...${NC}"
$COMPOSE_CMD down 2> /dev/null || true
$COMPOSE_CMD up -d --build

echo ""
echo "=========================================="
echo -e "  ${GREEN}✅ 部署完成！${NC}"
echo "=========================================="
echo ""
echo -e "服务地址："
echo -e "  ${BLUE}管理后台${NC}: http://$(hostname -I | awk '{print $1}'):8000"
echo -e "  ${BLUE}后端 API${NC}: http://$(hostname -I | awk '{print $1}'):8081"
echo -e "  ${BLUE}WebSocket${NC}: ws://$(hostname -I | awk '{print $1}'):4400/ws"
echo ""
echo -e "查看日志: ${YELLOW}$COMPOSE_CMD logs -f backend${NC}"
echo -e "停止服务: ${YELLOW}$COMPOSE_CMD down${NC}"
echo ""
