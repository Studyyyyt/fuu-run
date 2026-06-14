#!/bin/bash

# ============================================
# 福U跑腿 - Docker 环境清理脚本
# 用法: ./clean-docker.sh
# 作用: 停止并删除福U跑腿相关的所有容器、镜像、卷、网络
# ============================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo ""
echo "=========================================="
echo -e "  ${BLUE}福U跑腿 - Docker 环境清理${NC}"
echo "=========================================="
echo ""

# 检查 Docker
echo -e "${BLUE}检查 Docker 环境...${NC}"
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker 未运行！${NC}"
    exit 1
fi

# 停止并删除福U跑腿相关容器
echo ""
echo -e "${BLUE}清理福U跑腿容器...${NC}"
CONTAINERS=$(docker ps -aq --filter "name=fuu-" 2>/dev/null || true)
if [ -n "$CONTAINERS" ]; then
    echo "   发现以下容器："
    docker ps -a --filter "name=fuu-" --format "     {{.Names}} ({{.Status}})"
    docker stop $CONTAINERS >/dev/null 2>&1 || true
    docker rm $CONTAINERS >/dev/null 2>&1 || true
    echo -e "   ${GREEN}✓ 容器已清理${NC}"
else
    echo -e "   ${GREEN}✓ 未发现福U跑腿容器${NC}"
fi

# 删除福U跑腿相关镜像
echo ""
echo -e "${BLUE}清理福U跑腿镜像...${NC}"
IMAGES=$(docker images -q --filter "reference=*fuu*" 2>/dev/null || true)
if [ -n "$IMAGES" ]; then
    docker rmi $IMAGES >/dev/null 2>&1 || true
    echo -e "   ${GREEN}✓ 镜像已清理${NC}"
else
    echo -e "   ${GREEN}✓ 未发现福U跑腿镜像${NC}"
fi

# 删除相关卷
echo ""
echo -e "${BLUE}清理相关卷...${NC}"
VOLUMES=$(docker volume ls -q --filter "name=fuu" 2>/dev/null || true)
if [ -n "$VOLUMES" ]; then
    docker volume rm $VOLUMES >/dev/null 2>&1 || true
    echo -e "   ${GREEN}✓ 卷已清理${NC}"
else
    echo -e "   ${GREEN}✓ 未发现相关卷${NC}"
fi

# 删除相关网络
echo ""
echo -e "${BLUE}清理相关网络...${NC}"
NETWORKS=$(docker network ls -q --filter "name=fuu" 2>/dev/null || true)
if [ -n "$NETWORKS" ]; then
    docker network rm $NETWORKS >/dev/null 2>&1 || true
    echo -e "   ${GREEN}✓ 网络已清理${NC}"
else
    echo -e "   ${GREEN}✓ 未发现相关网络${NC}"
fi

echo ""
echo "=========================================="
echo -e "  ${GREEN}✅ 清理完成！${NC}"
echo "=========================================="
echo ""
echo -e "现在可以开始完整部署流程："
echo -e "  1. ${YELLOW}./scripts/setup-env.sh${NC}  ← 交互式配置环境变量"
echo -e "  2. ${YELLOW}./build-all.sh${NC}          ← 编译并启动（开发测试）"
echo -e "  3. ${YELLOW}./build-jiaofu.sh${NC}       ← 打包离线交付包"
echo -e "  4. ${YELLOW}cd deploy && ./deploy.sh${NC} ← 服务器上启动"
echo ""
