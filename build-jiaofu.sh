#!/bin/bash

# ============================================
# 福U跑腿 - 一键生成交付目录脚本
# 用法: ./build-jiaofu.sh
# 作用: 编译前后端代码，构建 Docker 镜像，导出镜像，
#       最终生成 jiaofu/ 目录，包含在新机部署的所有必要文件。
# ============================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 项目根目录
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

# 目标架构：交付给 x86_64 服务器 / NAS
TARGET_PLATFORM="linux/amd64"
# 启用 BuildKit，使 docker build 支持 --platform 跨平台构建
export DOCKER_BUILDKIT=1

echo ""
echo "=========================================="
echo -e "  ${BLUE}福U跑腿 - 一键生成交付目录${NC}"
echo -e "  ${BLUE}目标平台: ${TARGET_PLATFORM}${NC}"
echo "=========================================="
echo ""

# 1. 检查 Docker 环境
echo -e "${BLUE}[1/7] 检查 Docker 环境...${NC}"
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker 未运行！${NC}"
    exit 1
fi
if ! docker compose version > /dev/null 2>&1 && ! docker-compose version > /dev/null 2>&1; then
    echo -e "${RED}[错误] Docker Compose 未安装！${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Docker 环境正常${NC}"

# 2. 检查 .env 配置
echo ""
echo -e "${BLUE}[2/7] 检查配置文件...${NC}"
if [ -f "deploy/.env" ]; then
    echo -e "${GREEN}✓ deploy/.env 已存在${NC}"
else
    echo -e "${YELLOW}⚠ deploy/.env 文件不存在。${NC}"
    if [ -f "deploy/.env.example" ]; then
        echo -e "${YELLOW}⚠ 请先运行交互式配置脚本生成 deploy/.env：${NC}"
        echo ""
        echo -e "   ${GREEN}./scripts/setup-env.sh${NC}"
        echo ""
        echo "   该脚本会引导你填写 MySQL 密码、JWT 密钥、微信小程序、微信支付等必填配置。"
        echo "   配置完成后再重新运行本脚本。"
        exit 1
    else
        echo -e "${RED}[错误] 未找到 deploy/.env.example 模板！${NC}"
        exit 1
    fi
fi

# 3. 编译后端
echo ""
echo -e "${BLUE}[3/7] 编译后端代码...${NC}"
echo "   （首次编译需要下载依赖，可能需要 5-10 分钟，请耐心等待）"
docker run --rm \
    -v "${SCRIPT_DIR}/fuu-run:/app" \
    -v "$HOME/.m2:/root/.m2" \
    -w /app \
    maven:3.8-eclipse-temurin-17 \
    mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo -e "${RED}[错误] 后端编译失败！${NC}"
    exit 1
fi
echo -e "${GREEN}✓ 后端编译成功${NC}"

# 4. 编译前端
echo ""
echo -e "${BLUE}[4/7] 编译管理后台前端...${NC}"
cd "fuu-run-admin"
if [ ! -d "node_modules" ]; then
    echo "   正在安装前端依赖..."
    npm install
fi
npm run build
if [ $? -ne 0 ]; then
    echo -e "${RED}[错误] 前端编译失败！${NC}"
    exit 1
fi
echo -e "${GREEN}✓ 前端编译成功${NC}"
cd "$SCRIPT_DIR"

# 5. 准备编译产物
echo ""
echo -e "${BLUE}[5/7] 准备编译产物...${NC}"
mkdir -p deploy/app
cp "${SCRIPT_DIR}/fuu-run/fuu-admin/target/fuu-admin.jar" "${SCRIPT_DIR}/deploy/app/app.jar"
rm -rf deploy/app/dist
mkdir -p deploy/app/dist
cp -r "${SCRIPT_DIR}/fuu-run-admin/dist/"* "${SCRIPT_DIR}/deploy/app/dist/"
echo -e "${GREEN}✓ 编译产物已就绪${NC}"

# 6. 构建 Docker 镜像
echo ""
echo -e "${BLUE}[6/7] 构建 Docker 镜像（${TARGET_PLATFORM}）...${NC}"
# 预拉目标平台基础镜像，避免构建时因访问 Docker Hub 超时失败
# 先删除引用旧镜像的容器，再删除本地同名镜像，确保拉取到正确的目标架构
echo "   预拉基础镜像..."
docker rm -f $(docker ps -aq --filter ancestor=eclipse-temurin:17-jre --filter ancestor=nginx:alpine) >/dev/null 2>&1 || true
docker rmi eclipse-temurin:17-jre nginx:alpine >/dev/null 2>&1 || true
docker pull --platform "${TARGET_PLATFORM}" eclipse-temurin:17-jre
docker pull --platform "${TARGET_PLATFORM}" nginx:alpine
echo "   构建业务镜像..."
docker build --platform "${TARGET_PLATFORM}" -t deploy-backend:latest -f deploy/Dockerfile.backend .
docker build --platform "${TARGET_PLATFORM}" -t deploy-frontend:latest -f deploy/Dockerfile.frontend .
echo -e "${GREEN}✓ Docker 镜像构建完成${NC}"

# 7. 导出镜像并生成 jiaofu 目录
echo ""
echo -e "${BLUE}[7/7] 生成 jiaofu 交付目录...${NC}"

# 导出镜像
docker save deploy-backend:latest -o fuu-backend.tar
docker save deploy-frontend:latest -o fuu-frontend.tar

# 导出基础依赖镜像（避免目标机器无法访问 Docker Hub）
echo ""
echo -e "${BLUE}正在导出 MySQL / Redis 基础镜像（${TARGET_PLATFORM}）...${NC}"
# 删除可能引用旧镜像的容器，再删除本地同名镜像，确保按目标架构重新拉取
docker rm -f $(docker ps -aq --filter ancestor=mysql:8.0 --filter ancestor=redis:7-alpine) >/dev/null 2>&1 || true
docker rmi mysql:8.0 redis:7-alpine >/dev/null 2>&1 || true
docker pull --platform "${TARGET_PLATFORM}" mysql:8.0
docker pull --platform "${TARGET_PLATFORM}" redis:7-alpine
# 官方镜像为 multi-arch index，使用 --platform 仅导出目标架构，避免缺少其他平台 manifest
docker save --platform "${TARGET_PLATFORM}" mysql:8.0 -o fuu-mysql.tar
docker save --platform "${TARGET_PLATFORM}" redis:7-alpine -o fuu-redis.tar

# 校验导出镜像的架构，确保与目标平台一致
# 部分镜像为 OCI index，image inspect 无法直接取到 Architecture，因此通过启动容器 uname 校验
echo ""
echo -e "${BLUE}校验导出镜像架构...${NC}"
check_arch() {
    local image=$1
    local arch
    arch=$(docker run --rm --platform "${TARGET_PLATFORM}" --entrypoint uname "${image}" -m)
    echo "  ${image} => ${arch}"
    if [[ "${arch}" != "x86_64" ]]; then
        echo -e "${RED}[错误] ${image} 架构不是 x86_64，请检查 Docker 多平台构建配置！${NC}"
        exit 1
    fi
}
check_arch deploy-backend:latest
check_arch deploy-frontend:latest
check_arch mysql:8.0
check_arch redis:7-alpine
echo -e "${GREEN}✓ 镜像架构校验通过${NC}"

# 创建 jiaofu 目录
JIAOFU_DIR="${SCRIPT_DIR}/jiaofu"
rm -rf "$JIAOFU_DIR"
mkdir -p "${JIAOFU_DIR}/cert"

# 复制镜像
cp "${SCRIPT_DIR}/fuu-backend.tar" "${JIAOFU_DIR}/"
cp "${SCRIPT_DIR}/fuu-frontend.tar" "${JIAOFU_DIR}/"
cp "${SCRIPT_DIR}/fuu-mysql.tar" "${JIAOFU_DIR}/"
cp "${SCRIPT_DIR}/fuu-redis.tar" "${JIAOFU_DIR}/"

# 复制部署文件
cp "${SCRIPT_DIR}/deploy/docker-compose.package.yml" "${JIAOFU_DIR}/docker-compose.yml"
cp "${SCRIPT_DIR}/deploy/.env.example" "${JIAOFU_DIR}/"
cp "${SCRIPT_DIR}/deploy/init.sql" "${JIAOFU_DIR}/"

# 复制证书
if [ -d "${SCRIPT_DIR}/deploy/cert" ] && [ "$(ls -A "${SCRIPT_DIR}/deploy/cert")" ]; then
    cp -R "${SCRIPT_DIR}/deploy/cert/"* "${JIAOFU_DIR}/cert/"
    echo -e "${GREEN}✓ 已复制微信支付证书${NC}"
else
    echo -e "${YELLOW}⚠ 未找到证书文件，请手动放到 jiaofu/cert/ 目录${NC}"
fi

# 生成 start.sh
cat > "${JIAOFU_DIR}/start.sh" << 'EOF'
#!/bin/bash

# ============================================
# 福U跑腿 - 一键启动脚本
# 用法: ./start.sh
# 作用: 加载镜像并启动所有 Docker 服务
# ============================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

# 检查 Docker
if ! docker info > /dev/null 2>&1; then
    echo "[错误] Docker 未运行，请先启动 Docker。"
    exit 1
fi

# 检查 .env
if [ ! -f ".env" ]; then
    if [ -f ".env.example" ]; then
        cp .env.example .env
        echo "[提示] 已根据模板创建 .env 文件，请先编辑填写实际配置后再运行。"
        echo "       必填项：MYSQL_PASSWORD、JWT_SECRET_KEY、WX_APPID、WX_SECRET 等"
        exit 1
    else
        echo "[错误] 找不到 .env 或 .env.example 文件。"
        exit 1
    fi
fi

# 加载镜像
echo ""
echo "正在加载 Docker 镜像..."
docker load -i fuu-mysql.tar
docker load -i fuu-redis.tar
docker load -i fuu-backend.tar
docker load -i fuu-frontend.tar

# 启动服务
echo ""
echo "正在启动服务..."
docker compose down 2> /dev/null || true
docker compose up -d

echo ""
echo "=========================================="
echo "  ✅ 服务启动完成"
echo "=========================================="
echo ""
echo "访问地址："
echo "  管理后台: http://本机IP:8000"
echo "  后端 API: http://本机IP:8081"
echo "  WebSocket: ws://本机IP:4400/ws"
echo ""
echo "常用命令："
echo "  查看日志: docker compose logs -f backend"
echo "  停止服务: docker compose down"
echo ""
EOF
chmod +x "${JIAOFU_DIR}/start.sh"

# 生成部署说明
cat > "${JIAOFU_DIR}/部署说明.txt" << EOF
福U跑腿 - 部署说明
========================================

一、目录说明
  - fuu-backend.tar / fuu-frontend.tar : Docker 镜像文件
  - fuu-mysql.tar / fuu-redis.tar      : 基础依赖镜像文件
  - docker-compose.yml                  : Docker 编排文件
  - .env.example                        : 环境配置模板
  - cert/                               : 微信支付证书目录
  - init.sql                            : 数据库初始化脚本
  - start.sh                            : 一键启动脚本

二、部署步骤
  1. 将 jiaofu/ 目录复制到 NAS/服务器上
  2. 进入 jiaofu/ 目录，复制 .env.example 为 .env
     cp .env.example .env
  3. 编辑 .env 文件，填写实际配置：
     - MYSQL_PASSWORD    : MySQL root 密码
     - JWT_SECRET_KEY    : JWT 签名密钥（建议 openssl rand -base64 32 生成）
     - WX_APPID / WX_SECRET : 微信小程序 AppID 和 Secret
     - WX_PAY_APPID / WX_PAY_MCHID / WX_PAY_APIV3KEY : 微信支付配置
     - WX_PAY_RETURN_URL / WX_PAY_REFUND_URL : 微信支付回调地址（必须是公网 HTTPS）
     - AMAP_KEY          : 高德地图 Key
  4. 确保证书文件已放到 cert/ 目录：
     - apiclient_key.pem
     - apiclient_cert.pem
     - wxpay_public_key.pem（如使用公钥模式）
  5. 运行启动脚本
     ./start.sh

三、首次部署
  首次启动时会自动执行 init.sql 初始化数据库，请确保 .env 中密码正确。

四、注意事项
  - 微信支付回调地址必须是微信服务器能访问到的公网 HTTPS 地址
  - 小程序后台需要配置服务器域名和 socket 域名
  - 如需迁移旧数据，请替换 data/mysql/ 目录
  - 本交付包已包含 mysql:8.0 和 redis:7-alpine 镜像，无需目标机器联网拉取

生成时间: $(date '+%Y-%m-%d %H:%M:%S')
EOF

# 清理临时镜像文件
rm -f "${SCRIPT_DIR}/fuu-backend.tar" "${SCRIPT_DIR}/fuu-frontend.tar" "${SCRIPT_DIR}/fuu-mysql.tar" "${SCRIPT_DIR}/fuu-redis.tar"

echo ""
echo "=========================================="
echo -e "  ${GREEN}✅ 交付目录生成完成${NC}"
echo "=========================================="
echo ""
echo -e "输出目录: ${YELLOW}${JIAOFU_DIR}${NC}"
echo -e "目录大小: $(du -sh "${JIAOFU_DIR}" | awk '{print $1}')"
echo ""
echo "你可以直接把 jiaofu/ 目录复制或压缩后发给用户。"
echo ""
