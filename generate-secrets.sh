#!/bin/bash
# ============================================
# Fuu-Run 安全密钥生成脚本
# 用于生成 MySQL 密码、JWT 密钥等敏感配置
# 使用方法：bash generate-secrets.sh
# ============================================

set -e

echo "========================================"
echo "Fuu-Run 安全密钥生成工具"
echo "========================================"
echo ""

# 生成 MySQL 密码（24字符随机字符串）
MYSQL_PWD=$(openssl rand -base64 18 | tr -d '/+' | cut -c1-24)
echo "MySQL 密码（建议）："
echo "  MYSQL_PASSWORD=${MYSQL_PWD}"
echo ""

# 生成 JWT 密钥（32字节 base64）
JWT_KEY=$(openssl rand -base64 32)
echo "JWT 密钥（必填）："
echo "  JWT_SECRET_KEY=${JWT_KEY}"
echo ""

# 生成 .env 文件
echo "是否自动生成 .env 文件？ (y/n)"
read -r answer
if [[ "$answer" =~ ^[Yy]$ ]]; then
    cat > .env <<EOF
# Fuu-Run 生产环境配置
# 生成时间：$(date '+%Y-%m-%d %H:%M:%S')

MYSQL_PASSWORD=${MYSQL_PWD}
JWT_SECRET_KEY=${JWT_KEY}
REDIS_PASSWORD=

WX_APPID=
WX_SECRET=
WX_PAY_APPID=
WX_PAY_MCHID=
WX_PAY_APIV3KEY=
WX_PAY_RETURN_URL=http://your-domain.com/notify/payNotify
WX_PAY_REFUND_URL=http://your-domain.com/notify/refundNotify

AMAP_KEY=
EMAIL_HOST=
EMAIL_USER=
EMAIL_PASS=
EOF
    echo ""
    echo ".env 文件已生成！请编辑填入微信、支付宝、高德等配置。"
    echo "  文件路径：$(pwd)/.env"
fi

echo ""
echo "========================================"
echo "重要提醒："
echo "1. .env 文件包含敏感信息，请勿提交到 Git！"
echo "2. 已将 .env 添加到 .gitignore（如未添加请手动添加）"
echo "3. 生产环境务必修改所有默认密码和密钥"
echo "========================================"
