#!/bin/bash

# ============================================
# 福U跑腿 - 交互式环境配置脚本
# 用法: ./scripts/setup-env.sh
# 作用: 引导新手逐项填写必要参数，自动生成 deploy/.env
# ============================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 路径配置
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
ENV_FILE="${PROJECT_DIR}/deploy/.env"
ENV_EXAMPLE="${PROJECT_DIR}/deploy/.env.example"

# 通用提示函数（输出到 stderr，避免被命令替换捕获）
info() { echo -e "${BLUE}[信息]${NC} $1" >&2; }
success() { echo -e "${GREEN}[成功]${NC} $1" >&2; }
warn() { echo -e "${YELLOW}[警告]${NC} $1" >&2; }
error() { echo -e "${RED}[错误]${NC} $1" >&2; }

# 生成随机 MySQL 密码（24 位，不含 /+）
generate_mysql_password() {
    openssl rand -base64 18 2>/dev/null | tr -d '/+' | cut -c1-24
}

# 生成 JWT 密钥（32 字节 base64）
generate_jwt_key() {
    openssl rand -base64 32 2>/dev/null
}

# 读取用户输入（必填），结果输出到 stdout
prompt_required() {
    local prompt="$1"
    local value=""
    while [ -z "$value" ]; do
        echo -en "${BLUE}?${NC} ${prompt}: " >&2
        read -r value
        if [ -z "$value" ]; then
            error "此项为必填项，不能为空"
        fi
    done
    echo "$value"
}

# 读取用户输入（选填），结果输出到 stdout
prompt_optional() {
    local prompt="$1"
    local default="${2:-}"
    echo -en "${BLUE}?${NC} ${prompt}（可选，直接回车跳过）: " >&2
    read -r value
    if [ -z "$value" ]; then
        echo "$default"
    else
        echo "$value"
    fi
}

# 读取用户输入并显示默认值，结果输出到 stdout
prompt_with_default() {
    local prompt="$1"
    local default="$2"
    echo -en "${BLUE}?${NC} ${prompt} [默认: ${YELLOW}${default}${NC}]: " >&2
    read -r value
    if [ -z "$value" ]; then
        echo "$default"
    else
        echo "$value"
    fi
}

# 确认提示，返回 y/n，结果输出到 stdout
confirm() {
    local prompt="$1"
    local default="${2:-n}"
    local value=""
    while true; do
        if [ "$default" = "y" ]; then
            echo -en "${BLUE}?${NC} ${prompt} [Y/n]: " >&2
        else
            echo -en "${BLUE}?${NC} ${prompt} [y/N]: " >&2
        fi
        read -r value
        value=$(echo "$value" | tr '[:upper:]' '[:lower:]')
        if [ -z "$value" ]; then
            value="$default"
        fi
        if [ "$value" = "y" ] || [ "$value" = "n" ]; then
            echo "$value"
            return
        fi
        error "请输入 y 或 n"
    done
}

# 校验 HTTPS 域名
check_https_url() {
    local url="$1"
    local field="$2"
    if [[ ! "$url" =~ ^https:// ]]; then
        error "${field} 必须以 https:// 开头"
        return 1
    fi
    if [[ "$url" =~ your-domain\.com ]] || [[ "$url" =~ example\.com ]]; then
        error "${field} 不能是示例域名，请填写真实域名"
        return 1
    fi
    return 0
}

# 检查 .env 是否存在
check_existing_env() {
    if [ -f "$ENV_FILE" ]; then
        warn "检测到已存在 ${ENV_FILE}"
        local choice
        choice=$(confirm "是否覆盖并重新配置？" "n")
        if [ "$choice" = "n" ]; then
            info "已取消，保留现有配置"
            exit 0
        fi
    fi
}

# 收集用户输入
collect_inputs() {
    echo "" >&2
    echo "==========================================" >&2
    echo -e "  ${BLUE}福U跑腿 - 环境配置向导${NC}" >&2
    echo "==========================================" >&2
    echo "" >&2
    info "请按提示填写配置，带 * 号为必填"
    echo "" >&2

    # 数据库配置
    echo -e "${YELLOW}--- 数据库配置 ---${NC}" >&2
    local auto_mysql
    auto_mysql=$(confirm "是否自动生成强密码作为 MySQL root 密码？" "y")
    if [ "$auto_mysql" = "y" ]; then
        MYSQL_PASSWORD=$(generate_mysql_password)
        success "已生成 MySQL 密码"
    else
        MYSQL_PASSWORD=$(prompt_required "请输入 MySQL root 密码（建议 16 位以上）")
    fi

    # JWT 配置
    echo "" >&2
    echo -e "${YELLOW}--- JWT 安全配置 ---${NC}" >&2
    local auto_jwt
    auto_jwt=$(confirm "是否自动生成 JWT 签名密钥？" "y")
    if [ "$auto_jwt" = "y" ]; then
        JWT_SECRET_KEY=$(generate_jwt_key)
        success "已生成 JWT 密钥"
    else
        JWT_SECRET_KEY=$(prompt_required "请输入 JWT 签名密钥（建议 32 字节以上）")
    fi

    # Redis 配置
    echo "" >&2
    echo -e "${YELLOW}--- Redis 配置（可选）---${NC}" >&2
    REDIS_PASSWORD=$(prompt_optional "请输入 Redis 密码，无密码直接回车")

    # 微信小程序配置
    echo "" >&2
    echo -e "${YELLOW}--- 微信小程序配置 ---${NC}" >&2
    WX_APPID=$(prompt_required "请输入微信小程序 AppID（以 wx 开头）")
    WX_SECRET=$(prompt_required "请输入微信小程序 AppSecret")
    WX_TOKEN=$(prompt_optional "请输入微信服务器消息 Token（不启用直接回车）")
    WX_AES_KEY=$(prompt_optional "请输入微信服务器消息 EncodingAESKey（不启用直接回车）")

    # 微信支付配置
    echo "" >&2
    echo -e "${YELLOW}--- 微信支付配置 ---${NC}" >&2
    WX_PAY_APPID=$(prompt_with_default "微信支付 AppID（通常与小程序 AppID 一致）" "$WX_APPID")
    WX_PAY_MCHID=$(prompt_required "请输入微信支付商户号")
    WX_PAY_APIV3KEY=$(prompt_required "请输入微信支付 APIv3 密钥")
    WX_PAY_PUBLIC_KEY_ID=$(prompt_optional "微信支付公钥 ID（新商户需要，老商户直接回车）")

    # 支付回调地址（必须 HTTPS）
    while true; do
        WX_PAY_RETURN_URL=$(prompt_required "请输入微信支付回调地址（必须是公网 HTTPS）")
        if check_https_url "$WX_PAY_RETURN_URL" "支付回调地址"; then
            break
        fi
    done

    while true; do
        WX_PAY_REFUND_URL=$(prompt_required "请输入微信退款回调地址（必须是公网 HTTPS）")
        if check_https_url "$WX_PAY_REFUND_URL" "退款回调地址"; then
            break
        fi
    done

    # 高德地图
    echo "" >&2
    echo -e "${YELLOW}--- 第三方服务 ---${NC}" >&2
    AMAP_KEY=$(prompt_required "请输入高德地图 Web 服务 Key")

    # 邮箱配置
    echo "" >&2
    echo -e "${YELLOW}--- 邮箱配置（可选，用于工单通知）---${NC}" >&2
    EMAIL_HOST=$(prompt_optional "请输入邮箱 SMTP 服务器")
    EMAIL_USER=$(prompt_optional "请输入邮箱账号")
    EMAIL_PASS=$(prompt_optional "请输入邮箱密码/授权码")
}

# 写入 .env 文件
write_env() {
    echo "" >&2
    info "正在写入 ${ENV_FILE} ..."

    cat > "$ENV_FILE" <<EOF
# ============================================
# 福U跑腿 - 环境变量配置文件
# 生成时间：$(date '+%Y-%m-%d %H:%M:%S')
# 安全提示：本文件包含敏感信息，切勿提交到 Git！
# ============================================

# 数据库密码（必填）
MYSQL_PASSWORD=${MYSQL_PASSWORD}

# JWT 密钥（必填）
JWT_SECRET_KEY=${JWT_SECRET_KEY}

# Redis 密码（可选，不设置则留空）
REDIS_PASSWORD=${REDIS_PASSWORD}

# 微信小程序配置（必填）
WX_APPID=${WX_APPID}
WX_SECRET=${WX_SECRET}
WX_TOKEN=${WX_TOKEN}
WX_AES_KEY=${WX_AES_KEY}

# 微信支付配置（如需支付功能，必填）
WX_PAY_APPID=${WX_PAY_APPID}
WX_PAY_MCHID=${WX_PAY_MCHID}
WX_PAY_APIV3KEY=${WX_PAY_APIV3KEY}
WX_PAY_PUBLIC_KEY_ID=${WX_PAY_PUBLIC_KEY_ID}
WX_PAY_RETURN_URL=${WX_PAY_RETURN_URL}
WX_PAY_REFUND_URL=${WX_PAY_REFUND_URL}

# 高德地图 Key（必填）
AMAP_KEY=${AMAP_KEY}

# 邮箱配置（可选）
EMAIL_HOST=${EMAIL_HOST}
EMAIL_USER=${EMAIL_USER}
EMAIL_PASS=${EMAIL_PASS}
EOF

    chmod 600 "$ENV_FILE"
    success "配置已保存到 ${ENV_FILE}"
}

# 显示配置摘要（敏感信息部分隐藏）
show_summary() {
    echo "" >&2
    echo "==========================================" >&2
    echo -e "  ${GREEN}配置摘要${NC}" >&2
    echo "==========================================" >&2
    echo "" >&2
    echo -e "MySQL 密码:        ${MYSQL_PASSWORD:0:6}****" >&2
    echo -e "JWT 密钥:          ${JWT_SECRET_KEY:0:6}****" >&2
    echo -e "Redis 密码:        $(if [ -z "$REDIS_PASSWORD" ]; then echo "未设置"; else echo "${REDIS_PASSWORD:0:6}****"; fi)" >&2
    echo -e "微信小程序 AppID:  ${WX_APPID}" >&2
    echo -e "微信支付商户号:    ${WX_PAY_MCHID}" >&2
    echo -e "支付回调地址:      ${WX_PAY_RETURN_URL}" >&2
    echo -e "退款回调地址:      ${WX_PAY_REFUND_URL}" >&2
    echo -e "高德地图 Key:      ${AMAP_KEY:0:8}****" >&2
    echo "" >&2
    info "如需修改，请重新运行 ./scripts/setup-env.sh"
    echo "" >&2
    echo -e "下一步可以执行：" >&2
    echo -e "  ${GREEN}./build-all.sh${NC}     本地编译并启动所有服务" >&2
    echo -e "  ${GREEN}./build-jiaofu.sh${NC}  生成离线交付包" >&2
    echo "" >&2
}

# 主流程
main() {
    # 检查是否在项目根目录下执行
    if [ ! -f "${PROJECT_DIR}/deploy/.env.example" ]; then
        error "未找到 deploy/.env.example，请确保在项目根目录下运行本脚本"
        exit 1
    fi

    check_existing_env
    collect_inputs
    write_env
    show_summary
}

main "$@"
