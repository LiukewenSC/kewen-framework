#!/usr/bin/env bash
# 停止由 sample-run.sh 启动的示例进程。
# 只按 sample/run/<sample>.pid 中记录的 PID 停止进程，不扫描端口、不误杀其它进程。
#
# 用法：
#   ./scripts/sample-stop.sh --sample auth-rbac
#   ./scripts/sample-stop.sh --all
#   ./scripts/sample-stop.sh

set -euo pipefail

# shellcheck source=lib/common.sh
. "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/lib/common.sh"

SAMPLE=""
ALL=0

usage() {
    cat <<EOF
用法: sample-stop.sh [--sample <name> | --all]

选项:
  --sample <name>  只停止指定示例（可选值：$(sample_names_joined)）
  --all            停止全部 8 个示例中当前记录的进程
  -h, --help       显示本帮助

不传 --sample / --all 时等同于 --all。
EOF
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --sample) SAMPLE="$2"; shift 2 ;;
        --all) ALL=1; shift ;;
        -h|--help) usage; exit 0 ;;
        *) echo "未知参数: $1（使用 --help 查看用法）" >&2; exit 2 ;;
    esac
done

if [[ -n "$SAMPLE" ]]; then
    require_sample "$SAMPLE"
    stop_pid_file "$SAMPLE" || true
    log "示例 $SAMPLE 已停止"
    exit 0
fi

if (( ALL )) || [[ -z "$SAMPLE" ]]; then
    for name in "${SAMPLE_NAMES[@]}"; do
        stop_pid_file "$name" || true
    done
    log "全部示例进程已停止"
fi
