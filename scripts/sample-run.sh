#!/usr/bin/env bash
# 初始化并启动单个示例（支持全部 7 个示例）。
# 每次先调用 db-init（幂等，不清库、不重复种子）；--reset --yes 才会删库重建。
# tenant 只创建空库，不执行任何 SQL。
#
# 用法：
#   ./scripts/sample-run.sh --sample auth-rbac
#   ./scripts/sample-run.sh --sample auth-rbac-security --reset --yes --detach
#   ./scripts/sample-run.sh --sample login --init-only
#   ./scripts/sample-run.sh --sample tenant --detach

set -euo pipefail

# shellcheck source=lib/common.sh
. "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/lib/common.sh"

SAMPLE=""
RESET=0
ASSUME_YES=0
INIT_ONLY=0
DETACH=0
PROFILES=""

usage() {
    cat <<EOF
用法: sample-run.sh --sample <name> [选项]

示例: $(sample_names_joined)
（tenant 只创建空库，不执行 SQL）

选项:
  --sample <name>          要启动的示例（必填）
  --reset                  启动前删除并重建该示例数据库（需要确认）
  --yes                    跳过 --reset 的交互确认
  --init-only              只执行数据库初始化，不要求 jar 已构建，不启动进程
  --detach                 启动成功后立即返回，进程留在后台（用 sample-stop 停止）
  --profile <name>         Spring profile（可重复或逗号分隔，透传为 spring.profiles.active）
  --db-host <host>         MySQL 主机，默认 127.0.0.1
  --db-port <port>         MySQL 端口，默认 3306
  --db-user <user>         MySQL 用户，默认 root
  --db-password <password> MySQL 密码，默认 root
  --mysql-exe <path>       mysql 客户端路径
  -h, --help               显示本帮助

配置：sample/config.properties；可选本地覆盖 sample/config-dev.properties。
EOF
}

load_config

while [[ $# -gt 0 ]]; do
    case "$1" in
        --sample) SAMPLE="$2"; shift 2 ;;
        --reset) RESET=1; shift ;;
        --yes) ASSUME_YES=1; shift ;;
        --init-only) INIT_ONLY=1; shift ;;
        --detach) DETACH=1; shift ;;
        --profile) PROFILES="${PROFILES:+$PROFILES,}$2"; shift 2 ;;
        --db-host) DB_HOST="$2"; shift 2 ;;
        --db-port) DB_PORT="$2"; shift 2 ;;
        --db-user) DB_USER="$2"; shift 2 ;;
        --db-password) DB_PASSWORD="$2"; shift 2 ;;
        --mysql-exe) MYSQL_EXE="$2"; shift 2 ;;
        -h|--help) usage; exit 0 ;;
        *) echo "未知参数: $1（使用 --help 查看用法）" >&2; exit 2 ;;
    esac
done

require_sample "$SAMPLE"
require_mysql

DB_NAME="${SAMPLE_DB[$SAMPLE]}"
[[ -n "$DB_NAME" ]] || die "示例 $SAMPLE 未配置数据库名"

PORT="${SAMPLE_PORT[$SAMPLE]}"
JAR_PATH="$(resolve_jar_path "${SAMPLE_JAR[$SAMPLE]}")"

DB_INIT_ARGS=(
    --sample "$SAMPLE"
    --db-host "$DB_HOST"
    --db-port "$DB_PORT"
    --db-user "$DB_USER"
    --db-password "$DB_PASSWORD"
    --mysql-exe "$MYSQL_EXE"
)
(( RESET )) && DB_INIT_ARGS+=(--reset)
(( ASSUME_YES )) && DB_INIT_ARGS+=(--yes)

if (( ! INIT_ONLY )); then
    command -v curl >/dev/null 2>&1 || die "curl is required for health checks"
    command -v "$JAVA_BIN" >/dev/null 2>&1 || die "java is required; set java.bin in config or install JDK 21"
    [[ -f "$JAR_PATH" ]] || die "示例 jar 不存在: $JAR_PATH；先在仓库根执行 mvn -q -DskipTests package"
    require_port_free "$SAMPLE" "$PORT"
fi

bash "$SCRIPTS_DIR/db-init.sh" "${DB_INIT_ARGS[@]}"

if (( INIT_ONLY )); then
    log "--init-only：示例 $SAMPLE 数据库已初始化（$DB_NAME），退出"
    exit 0
fi

mkdir -p "$RUN_DIR" "$LOG_DIR"
MYSQL_URL="jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false"

START_ARGS=(
    --server.port="$PORT"
    --spring.datasource.url="$MYSQL_URL"
    --spring.datasource.username="$DB_USER"
    --spring.datasource.password="$DB_PASSWORD"
    --spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
)
if [[ -n "$PROFILES" ]]; then
    START_ARGS+=(--spring.profiles.active="$PROFILES")
fi
start_java "$SAMPLE" "$JAR_PATH" "$ROOT_DIR" "${START_ARGS[@]}"

LOG_FILE="$LOG_DIR/$SAMPLE.log"
HEALTH_URL="$(sample_health_url "$SAMPLE" "$PORT")"
if ! wait_http "$SAMPLE" "$HEALTH_URL" "$HEALTH_TIMEOUT" "$LOG_FILE"; then
    stop_pid_file "$SAMPLE" || true
    die "示例 $SAMPLE 健康检查失败（${HEALTH_TIMEOUT}s），日志：$LOG_FILE"
fi

cat <<EOF

示例 $SAMPLE 已启动：
  端口       ${PORT}
  数据库     ${DB_HOST}:${DB_PORT}/${DB_NAME}
  日志       ${LOG_FILE}
  停止       ./scripts/sample-stop.sh --sample $SAMPLE

EOF

if (( DETACH )); then
    log "--detach：进程已留在后台（PID 文件 sample/run/$SAMPLE.pid），使用 sample-stop.sh --sample $SAMPLE 停止"
    exit 0
fi

stop_sample() {
    stop_pid_file "$SAMPLE" || true
}
trap 'stop_sample; exit 130' INT TERM

while true; do
    pid_file="$RUN_DIR/$SAMPLE.pid"
    if [[ -f "$pid_file" ]]; then
        read -r pid _ < "$pid_file" || true
        if [[ -n "${pid:-}" ]] && ! kill -0 "$pid" 2>/dev/null; then
            warn "$SAMPLE 已退出，停止监控"
            stop_sample
            exit 1
        fi
    else
        break
    fi
    sleep 2
done
