#!/bin/bash

# ============================================
# 福U跑腿 - 快速密钥生成工具
# 用法: ./generate-secrets.sh
# 作用: 快速生成 MySQL 密码、JWT 密钥等随机安全字符串
#       仅供参考或手动复制；推荐使用 ./scripts/setup-env.sh 完成完整配置
# ============================================

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo ""
echo "========================================"
echo -e "  ${BLUE}福U跑腿 - 快速密钥生成工具${NC}"
echo "========================================"
echo ""

# 生成 MySQL 密码（24 位随机字符串，不含 /+）
MYSQL_PWD=$(openssl rand -base64 18 2>/dev/null | tr -d '/+' | cut -c1-24)
echo -e "MySQL 密码建议值："
echo -e "  ${GREEN}MYSQL_PASSWORD=${MYSQL_PWD}${NC}"
echo ""

# 生成 JWT 密钥（32 字节 base64）
JWT_KEY=$(openssl rand -base64 32 2>/dev/null)
echo -e "JWT 密钥建议值："
echo -e "  ${GREEN}JWT_SECRET_KEY=${JWT_KEY}${NC}"
echo ""

echo -e "${YELLOW}提示：${NC}"
echo "  1. 上述值可直接复制到 deploy/.env 中使用"
echo "  2. 如需交互式完成全部配置（包括微信、高德等），请运行："
echo -e "     ${GREEN}./scripts/setup-env.sh${NC}"
echo "  3. 本工具生成的密钥不会自动写入任何文件"
echo ""
