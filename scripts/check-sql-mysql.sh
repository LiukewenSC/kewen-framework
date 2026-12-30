#!/usr/bin/env bash
# 在真实 MySQL 上校验 7 个带 SQL 资产的示例（tenant 只有空库，不在此列）：
# 1) 每个示例在临时库 kf_check_<sample>_<pid> 中执行两遍；第二遍后各表行数必须与第一遍完全一致。
# 2) 含种子的示例删除一条种子行后再执行第三遍；被删行不得复活，其它表行数不变。
# 3) 无论成功失败都删除临时库。
#
# 前置：本机 MySQL 可用（默认 127.0.0.1:3306 / root/root，读取 sample/config.properties）。

set -euo pipefail

# shellcheck source=lib/common.sh
. "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/lib/common.sh"

load_config
require_mysql
init_mysql_defaults

TMP_DBS=()
cleanup() {
    local db
    for db in "${TMP_DBS[@]:-}"; do
        [[ -n "$db" ]] && mysql_exec -e "DROP DATABASE IF EXISTS \`$db\`;" >/dev/null 2>&1 || true
    done
    cleanup_mysql_defaults
}
trap cleanup EXIT

table_counts() {
    local db="$1" table count
    local tables
    tables="$(mysql_exec -N -B -e \
        "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='$db' AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME;")"
    while IFS= read -r table; do
        [[ -n "$table" ]] || continue
        count="$(mysql_exec -N -B "$db" -e "SELECT COUNT(*) FROM \`$table\`;")"
        printf '%s=%s\n' "$table" "$count"
    done <<< "$tables"
}

run_manifest() {
    local sample="$1" db="$2" file
    local -a files
    mapfile -t files < <(sample_sql_files "$sample")
    for file in "${files[@]}"; do
        mysql_exec "$db" < "$ROOT_DIR/$file"
    done
}

seeded_delete_sql() {
    case "$1" in
        auth-core) printf '%s' "DELETE FROM \`demo_user_auth\` WHERE \`pk\` = 6;" ;;
        auth-rbac) printf '%s' "DELETE FROM \`sys_user\` WHERE \`id\` = 4;" ;;
        auth-rbac-security) printf '%s' "DELETE FROM \`sys_user\` WHERE \`id\` = 4;" ;;
        *) printf '' ;;
    esac
}

failures=0
for sample in "${SQL_SAMPLE_NAMES[@]}"; do
    suffix="$(printf '%s' "$sample" | tr '-' '_')"
    db="kf_check_${suffix}_$$"
    TMP_DBS+=("$db")
    log "校验示例 $sample -> 临时库 $db"
    mysql_exec -e "DROP DATABASE IF EXISTS \`$db\`; CREATE DATABASE \`$db\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

    run_manifest "$sample" "$db"
    first="$(table_counts "$db")"

    run_manifest "$sample" "$db"
    second="$(table_counts "$db")"
    if [[ "$first" != "$second" ]]; then
        echo "FAIL [$sample] 重复执行后表行数发生变化" >&2
        diff <(printf '%s\n' "$first") <(printf '%s\n' "$second") >&2 || true
        failures=$((failures + 1))
    else
        echo "PASS [$sample] 重复执行幂等（表数量不变）"
    fi

    delete_sql="$(seeded_delete_sql "$sample")"
    if [[ -n "$delete_sql" ]]; then
        mysql_exec "$db" -e "$delete_sql"
        after_delete="$(table_counts "$db")"
        run_manifest "$sample" "$db"
        after_rerun="$(table_counts "$db")"
        if [[ "$after_delete" != "$after_rerun" ]]; then
            echo "FAIL [$sample] 删除种子后重跑出现复活或行数变化" >&2
            diff <(printf '%s\n' "$after_delete") <(printf '%s\n' "$after_rerun") >&2 || true
            failures=$((failures + 1))
        else
            echo "PASS [$sample] 已删除种子重跑不复活"
        fi
    fi

    mysql_exec -e "DROP DATABASE IF EXISTS \`$db\`;"
    TMP_DBS=("${TMP_DBS[@]:0:${#TMP_DBS[@]}-1}")
done

if (( failures > 0 )); then
    echo "结论：$failures 项校验失败" >&2
    exit 1
fi
log "结论：${#SQL_SAMPLE_NAMES[@]} 个带 SQL 的示例校验全部通过"
