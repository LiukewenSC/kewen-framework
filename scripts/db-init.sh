#!/usr/bin/env bash
# 初始化单个示例的独立 MySQL 数据库。
# 默认幂等：库已存在时复用并重复执行可重复执行的 DDL 与 seed_state 守卫种子，不清库。
# --reset 会删除该示例数据库后重建重建（交互确认；--yes 跳过确认），不影响其它示例库。
#
# 用法：
#   ./scripts/db-init.sh --sample auth-rbac
#   ./scripts/db-init.sh --sample auth-core --reset --yes

set -euo pipefail

# shellcheck source=lib/common.sh
. "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/lib/common.sh"

SAMPLE=""
RESET=0
ASSUME_YES=0

usage() {
    cat <<EOF
用法: db-init.sh --sample <name> [选项]

示例: $(sample_names_joined)
（tenant 只创建空库，不建表、不执行 SQL）

选项:
  --sample <name>          要初始化的示例（必填）
  --reset                  删除该示例数据库后重建（需要确认）
  --yes                    跳过 --reset 的交互确认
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
init_mysql_defaults
trap cleanup_mysql_defaults EXIT

DB_NAME="${SAMPLE_DB[$SAMPLE]}"
[[ -n "$DB_NAME" ]] || die "示例 $SAMPLE 未配置数据库名"

if (( RESET )); then
    if (( ! ASSUME_YES )); then
        printf '将删除并重建数据库 `%s`（示例 %s），确认继续？[y/N] ' "$DB_NAME" "$SAMPLE"
        read -r answer || true
        [[ "${answer:-}" =~ ^[yY]$ ]] || die "已取消"
    fi
    drop_database "$DB_NAME"
fi

if database_exists "$DB_NAME"; then
    log "数据库已存在，执行幂等初始化: $DB_NAME"
else
    log "创建示例数据库: $DB_NAME"
fi
create_database "$DB_NAME"

mapfile -t SQL_FILES < <(sample_sql_files "$SAMPLE")
if (( ${#SQL_FILES[@]} > 0 )); then
    for rel in "${SQL_FILES[@]}"; do
        run_sql_file "$DB_NAME" "$ROOT_DIR/$rel"
    done
else
    log "示例 $SAMPLE 无建表与种子 SQL（仅空库）"
fi

log "初始化完成: 示例=$SAMPLE 数据库=$DB_NAME"
