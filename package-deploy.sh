#!/bin/bash

# ============================================
# 福U跑腿 - 打包部署脚本
# 用法: ./package-deploy.sh
# 作用: 将编译产物复制到 deploy/ 目录，生成可部署的包
# ============================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR" || exit 1

echo ""
echo "=========================================="
echo -e "  ${BLUE}福U跑腿 - 打包部署脚本${NC}"
echo "=========================================="
echo ""

# 检查编译产物
echo -e "${BLUE}[1/3] 检查编译产物...${NC}"

if [ ! -f "fuu-run/fuu-admin/target/fuu-admin.jar" ]; then
    echo -e "${RED}[错误] 后端 JAR 不存在！${NC}"
    echo "   请先运行 ./build-all.sh 或手动编译后端。"
    exit 1
fi

if [ ! -d "fuu-run-admin/dist" ]; then
    echo -e "${RED}[错误] 前端 dist 不存在！${NC}"
    echo "   请先运行 cd fuu-run-admin && npm run build"
    exit 1
fi

echo -e "${GREEN}✓ 编译产物已就绪${NC}"

# 复制编译产物到 deploy/
echo ""
echo -e "${BLUE}[2/3] 复制编译产物到 deploy/ 目录...${NC}"

mkdir -p deploy/app

# 复制后端 JAR
cp fuu-run/fuu-admin/target/fuu-admin.jar deploy/app/app.jar
echo "   ✓ 后端 JAR 已复制"

# 复制前端 dist
rm -rf deploy/app/dist
cp -r fuu-run-admin/dist deploy/app/dist
echo "   ✓ 前端 dist 已复制"

# 复制 .env 文件（如果存在）
if [ -f ".env" ]; then
    cp .env deploy/.env
    echo "   ✓ .env 已复制"
else
    echo -e "   ${YELLOW}⚠ .env 不存在，deploy/.env.example 供参考${NC}"
fi

# 复制证书目录（如果存在）
if [ -d "cert" ] && [ "$(ls -A cert 2>/dev/null)" ]; then
    rm -rf deploy/cert
    cp -r cert deploy/cert
    echo "   ✓ 证书目录已复制"
else
    echo -e "   ${YELLOW}⚠ cert/ 目录为空或不存在，如需微信支付请手动放入证书${NC}"
fi

# 复制数据库初始化脚本（如果存在）
if [ -f "init.sql" ]; then
    cp init.sql deploy/init.sql
    echo "   ✓ init.sql 已复制"
fi

echo -e "${GREEN}✓ 所有文件已复制到 deploy/ 目录${NC}"

# 生成部署包
echo ""
echo -e "${BLUE}[3/3] 生成部署压缩包...${NC}"

echo ""
echo "=========================================="
echo -e "  ${GREEN}✅ 打包完成！${NC}"
echo "=========================================="
echo ""
echo -e "部署目录结构："
echo "  deploy/"
echo "    ├── docker-compose.yml    # Docker 编排"
echo "    ├── Dockerfile.backend    # 后端镜像"
echo "    ├── Dockerfile.frontend   # 前端镜像"
echo "    ├── nginx.conf            # Nginx 配置"
echo "    ├── deploy.sh             # 服务器启动脚本"
echo "    ├── .env.example          # 环境变量模板"
echo "    ├── .env                  # 环境变量（已复制）"
echo "    ├── app/"
echo "    │   ├── app.jar           # 后端 JAR"
echo "    │   └── dist/             # 前端构建产物"
echo "    ├── cert/                 # 微信支付证书"
echo "    ├── data/                 # 数据持久化目录"
echo "    └── init.sql              # 数据库初始化"
echo ""
echo -e "下一步操作："
echo ""
echo -e "  1. ${YELLOW}编辑 deploy/.env${NC}，填入实际配置值"
echo -e "  2. ${YELLOW}把 deploy/ 目录上传到服务器${NC}"
echo -e "     方式 A: 直接复制文件夹到服务器"
echo -e "     方式 B: tar czvf fuu-deploy.tar.gz deploy/，然后上传解压"
echo -e "  3. 在服务器上进入 deploy/ 目录，运行 ${YELLOW}./deploy.sh${NC}"
echo ""
echo -e "常用命令："
echo -e "  压缩: ${YELLOW}tar czvf fuu-deploy.tar.gz deploy/${NC}"
echo -e "  解压: ${YELLOW}tar xzvf fuu-deploy.tar.gz${NC}"
echo ""
