#!/usr/bin/env bash
# kewen-framework 示例脚本公共库：配置读取、MySQL 客户端、SQL 执行、示例清单、端口检查、
# 后台启动、HTTP 健康检查与 PID 停止。由 db-init.sh / sample-run.sh / sample-stop.sh 等 source。

set -o pipefail

SCRIPTS_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ROOT_DIR="$(cd "$SCRIPTS_DIR/.." && pwd)"
SAMPLE_DIR="$ROOT_DIR/sample"
RUN_DIR="$SAMPLE_DIR/run"
LOG_DIR="$SAMPLE_DIR/logs"
CONFIG_FILE="${KEWEN_SAMPLE_CONFIG:-$SAMPLE_DIR/config.properties}"
CONFIG_DEV_FILE="${KEWEN_SAMPLE_CONFIG_DEV:-$SAMPLE_DIR/config-dev.properties}"

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-root}"
MYSQL_EXE="${MYSQL_EXE:-mysql}"
JAVA_BIN="${JAVA_BIN:-java}"
HEALTH_TIMEOUT="${HEALTH_TIMEOUT:-180}"

SAMPLE_NAMES=(auth-core auth-rbac auth-rbac-security dict basic login storage tenant)
SQL_SAMPLE_NAMES=(auth-core auth-rbac auth-rbac-security dict basic login storage)
declare -A SAMPLE_DB=(
    [auth-core]="kf_sample_auth_core"
    [auth-rbac]="kf_sample_auth_rbac"
    [auth-rbac-security]="kf_sample_auth_rbac_security"
    [dict]="kf_sample_dict"
    [basic]="kf_sample_basic"
    [login]="kf_sample_login"
    [storage]="kf_sample_storage"
    [tenant]="kf_sample_tenant"
)
declare -A SAMPLE_PORT=(
    [auth-core]="8082"
    [auth-rbac]="8081"
    [auth-rbac-security]="8083"
    [dict]="8084"
    [basic]="8080"
    [login]="8080"
    [storage]="8080"
    [tenant]="8080"
)
declare -A SAMPLE_JAR=(
    [auth-core]="sample/auth-core-boot-sample/target/auth-core-boot-sample-0.3.0-exec.jar"
    [auth-rbac]="sample/auth-rbac-boot-sample/target/auth-rbac-boot-sample-0.3.0-exec.jar"
    [auth-rbac-security]="sample/auth-rbac-security-boot-sample/target/auth-rbac-security-boot-sample-0.3.0-exec.jar"
    [dict]="sample/dict-boot-sample/target/dict-boot-sample-0.3.1-exec.jar"
    [basic]="sample/basic-boot-sample/target/basic-boot-sample-0.3.0-exec.jar"
    [login]="sample/login-boot-sample/target/login-boot-sample-0.3.0-exec.jar"
    [storage]="sample/storage-boot-sample/target/storage-boot-sample-0.3.0-exec.jar"
    [tenant]="sample/tenant-boot-sample/target/tenant-boot-sample-0.3.0-exec.jar"
)

MYSQL_BIN=""
MYSQL_DEFAULTS_FILE=""

log() {
    printf '[kewen-sample] %s\n' "$*"
}

warn() {
    printf '[kewen-sample] WARN: %s\n' "$*" >&2
}

die() {
    printf '[kewen-sample] ERROR: %s\n' "$*" >&2
    exit 1
}

sample_valid() {
    local name="$1" candidate
    for candidate in "${SAMPLE_NAMES[@]}"; do
        [[ "$candidate" == "$name" ]] && return 0
    done
    return 1
}

sample_names_joined() {
    local IFS=' '
    printf '%s' "${SAMPLE_NAMES[*]}"
}

sql_sample_names_joined() {
    local IFS=' '
    printf '%s' "${SQL_SAMPLE_NAMES[*]}"
}

require_sample() {
    local name="$1"
    if [[ -z "$name" ]]; then
        die "缺少 --sample <name>，可选值：$(sample_names_joined)"
    fi
    if ! sample_valid "$name"; then
        die "未知示例 '$name'，可选值：$(sample_names_joined)"
    fi
}

sample_sql_files() {
    case "$1" in
        auth-core)
            printf '%s\n' \
                "sample/auth-core-boot-sample/sql/schema.sql" \
                "sample/auth-core-boot-sample/sql/sample.sql"
            ;;
        auth-rbac)
            printf '%s\n' \
                "relation/dict/dict.sql" \
                "relation/auth-rbac/auth-rbac.sql" \
                "sample/auth-rbac-boot-sample/sql/schema.sql" \
                "sample/auth-rbac-boot-sample/sql/sample.sql"
            ;;
        auth-rbac-security)
            printf '%s\n' \
                "relation/dict/dict.sql" \
                "relation/auth-rbac/auth-rbac.sql" \
                "relation/login-security/spring-session-mysql.sql" \
                "sample/auth-rbac-security-boot-sample/sql/schema.sql" \
                "sample/auth-rbac-security-boot-sample/sql/sample.sql"
            ;;
        dict)
            printf '%s\n' "relation/dict/dict.sql"
            ;;
        basic|storage)
            printf '%s\n' "relation/basic-support/basic-support.sql"
            ;;
        login)
            printf '%s\n' "relation/login-security/spring-session-mysql.sql"
            ;;
        tenant)
            # tenant 只需要空库，不执行任何 SQL
            ;;
        *)
            return 1
            ;;
    esac
}

sample_health_url() {
    local name="$1" port="${2:-}"
    [[ -n "$port" ]] || port="${SAMPLE_PORT[$name]}"
    case "$name" in
        auth-core) printf 'http://localhost:%s/coredemo/' "$port" ;;
        auth-rbac) printf 'http://localhost:%s/meetingRoom/page?page=1&size=10' "$port" ;;
        auth-rbac-security|login) printf 'http://localhost:%s/login.html' "$port" ;;
        dict) printf 'http://localhost:%s/dict-demo/definitions' "$port" ;;
        basic) printf 'http://localhost:%s/filter/hello' "$port" ;;
        storage) printf 'http://localhost:%s/storage/getFileById?id=1' "$port" ;;
        tenant) printf 'http://localhost:%s/hello' "$port" ;;
        *) return 1 ;;
    esac
}

# Convert a Windows path to a Git Bash/MSYS path; no-op elsewhere.
to_shell_path() {
    local path="$1"
    if command -v cygpath >/dev/null 2>&1; then
        cygpath -u "$path"
    else
        printf '%s' "$path"
    fi
}

# Convert a Git Bash/MSYS path to a Windows path for java/mysql and option files.
to_win_path() {
    local path="$1"
    if command -v cygpath >/dev/null 2>&1; then
        cygpath -w "$path"
    else
        printf '%s' "$path"
    fi
}

resolve_jar_path() {
    local p="$1"
    case "$p" in
        "") printf '' ;;
        /*|[A-Za-z]:[\\/]*) printf '%s' "$p" ;;
        *) printf '%s/%s' "$ROOT_DIR" "$p" ;;
    esac
}

load_config_file() {
    local file="$1"
    if [[ ! -f "$file" ]]; then
        return 0
    fi
    local line key value sample_key
    while IFS= read -r line || [[ -n "$line" ]]; do
        line="${line%$'\r'}"
        [[ "$line" =~ ^[[:space:]]*$ ]] && continue
        [[ "$line" =~ ^[[:space:]]*[#!] ]] && continue
        [[ "$line" == *=* ]] || continue
        key="${line%%=*}"
        value="${line#*=}"
        key="$(printf '%s' "$key" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')"
        value="$(printf '%s' "$value" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')"
        if [[ "$value" == \"*\" && "$value" == *\" ]]; then
            value="${value:1:${#value}-2}"
        elif [[ "$value" == \'*\' && "$value" == *\' ]]; then
            value="${value:1:${#value}-2}"
        fi
        case "$key" in
            db.host) DB_HOST="$value" ;;
            db.port) DB_PORT="$value" ;;
            db.user) DB_USER="$value" ;;
            db.password) DB_PASSWORD="$value" ;;
            mysql.exe) MYSQL_EXE="$value" ;;
            java.bin) JAVA_BIN="$value" ;;
            health.timeout) HEALTH_TIMEOUT="$value" ;;
            sample.*.db)
                sample_key="${key#sample.}"; sample_key="${sample_key%.db}"
                if sample_valid "$sample_key"; then SAMPLE_DB["$sample_key"]="$value"; else warn "unknown config key: $key"; fi
                ;;
            sample.*.port)
                sample_key="${key#sample.}"; sample_key="${sample_key%.port}"
                if sample_valid "$sample_key"; then SAMPLE_PORT["$sample_key"]="$value"; else warn "unknown config key: $key"; fi
                ;;
            sample.*.jar)
                sample_key="${key#sample.}"; sample_key="${sample_key%.jar}"
                if sample_valid "$sample_key"; then SAMPLE_JAR["$sample_key"]="$value"; else warn "unknown config key: $key"; fi
                ;;
            sample.*.health-url)
                # 预留扩展键：当前实现以内置健康检查路径为准，未识别具体示例时告警
                warn "unknown config key: $key"
                ;;
            *) warn "unknown config key: $key" ;;
        esac
    done < "$file"
    log "loaded config: $file"
}

load_config() {
    if [[ ! -f "$CONFIG_FILE" ]]; then
        warn "config file not found: $CONFIG_FILE; using defaults"
    fi
    load_config_file "$CONFIG_FILE"
    if [[ -f "$CONFIG_DEV_FILE" ]]; then
        load_config_file "$CONFIG_DEV_FILE"
    fi
}

resolve_mysql() {
    local candidate
    if [[ "$MYSQL_EXE" == *"/"* || "$MYSQL_EXE" == *"\\"* ]]; then
        candidate="$(to_shell_path "$MYSQL_EXE")"
        [[ -x "$candidate" ]] && { printf '%s' "$candidate"; return 0; }
    elif command -v "$MYSQL_EXE" >/dev/null 2>&1; then
        command -v "$MYSQL_EXE"
        return 0
    fi
    if [[ "$MYSQL_EXE" != "mysql" ]] && command -v mysql >/dev/null 2>&1; then
        command -v mysql
        return 0
    fi
    for candidate in \
        "/c/Java/Middleware/mysql/bin/mysql.exe" \
        "/c/Java/DB/mysql/bin/mysql.exe" \
        "/c/Program Files/MySQL/MySQL Server 8.4/bin/mysql.exe" \
        "/c/Program Files/MySQL/MySQL Server 8.0/bin/mysql.exe" \
        "/c/xampp/mysql/bin/mysql.exe" \
        /c/Program\ Files/MySQL/*/bin/mysql.exe; do
        [[ -x "$candidate" ]] && { printf '%s' "$candidate"; return 0; }
    done
    return 0
}

require_mysql() {
    MYSQL_BIN="$(resolve_mysql)"
    [[ -n "$MYSQL_BIN" ]] || die "未找到 mysql 客户端（mysql.exe=$MYSQL_EXE）；请修改 sample/config.properties 或传 --mysql-exe <path>"
}

init_mysql_defaults() {
    MYSQL_DEFAULTS_FILE="$(mktemp "${TMPDIR:-/tmp}/kewen-mysql.XXXXXX")"
    {
        printf '[client]\n'
        printf 'host=%s\n' "$DB_HOST"
        printf 'port=%s\n' "$DB_PORT"
        printf 'user=%s\n' "$DB_USER"
        printf 'password=%s\n' "$DB_PASSWORD"
        printf 'default-character-set=utf8mb4\n'
    } > "$MYSQL_DEFAULTS_FILE"
    chmod 600 "$MYSQL_DEFAULTS_FILE" 2>/dev/null || true
}

cleanup_mysql_defaults() {
    if [[ -n "$MYSQL_DEFAULTS_FILE" && -f "$MYSQL_DEFAULTS_FILE" ]]; then
        rm -f "$MYSQL_DEFAULTS_FILE"
    fi
}

mysql_exec() {
    local defaults_win
    defaults_win="$(to_win_path "$MYSQL_DEFAULTS_FILE")"
    "$MYSQL_BIN" --defaults-extra-file="$defaults_win" "$@" | tr -d '\r'
}

database_exists() {
    local database="$1"
    local count
    count="$(mysql_exec -N -B -e \
        "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='${database//\'/\'\'}';")"
    [[ "$count" == "1" ]]
}

create_database() {
    local database="$1"
    mysql_exec -e "CREATE DATABASE IF NOT EXISTS \`$database\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
}

drop_database() {
    local database="$1"
    log "dropping database $database"
    mysql_exec -e "DROP DATABASE IF EXISTS \`$database\`;"
}

run_sql_file() {
    local database="$1"
    local file="$2"
    [[ -f "$file" ]] || die "SQL file not found: $file"
    log "running $(printf '%s' "$file" | sed "s#^$ROOT_DIR/##") -> $database"
    mysql_exec "$database" < "$file"
}

port_in_use() {
    local port="$1"
    if command -v netstat >/dev/null 2>&1; then
        netstat -ano 2>/dev/null | grep -qE "[:.]${port}[[:space:]].*LISTEN"
    else
        (exec 3<>"/dev/tcp/127.0.0.1/$port") 2>/dev/null
    fi
}

require_port_free() {
    local name="$1" port="$2"
    if port_in_use "$port"; then
        die "$name 端口 $port 已被占用；先执行 sample-stop 或释放端口"
    fi
}

wait_http() {
    local name="$1"
    local url="$2"
    local timeout_seconds="${3:-120}"
    local log_file="${4:-}"
    local elapsed=0
    log "waiting for $name: $url"
    while (( elapsed < timeout_seconds )); do
        if curl -fsS --max-time 2 "$url" >/dev/null 2>&1; then
            log "$name is ready"
            return 0
        fi
        sleep 1
        elapsed=$((elapsed + 1))
    done
    if [[ -n "$log_file" && -f "$log_file" ]]; then
        warn "$name startup timed out; last log lines:"
        tail -n 40 "$log_file" >&2 || true
    fi
    return 1
}

start_java() {
    local name="$1"
    local jar="$2"
    local workdir="$3"
    shift 3
    [[ -f "$jar" ]] || die "$name jar not found: $jar"
    mkdir -p "$RUN_DIR" "$LOG_DIR"
    local log_file="$LOG_DIR/$name.log"
    local pid_file="$RUN_DIR/$name.pid"
    local jar_win
    jar_win="$(to_win_path "$jar")"
    log "starting $name: $jar"
    (
        cd "$workdir" || exit 1
        exec "$JAVA_BIN" -jar "$jar_win" "$@"
    ) > "$log_file" 2>&1 &
    local pid=$!
    local winpid=""
    winpid="$(ps -p "$pid" -o winpid= 2>/dev/null | tr -d ' ' || true)"
    printf '%s %s %s\n' "$pid" "${winpid:-0}" "$jar_win" > "$pid_file"
    log "$name PID=$pid${winpid:+ (winpid=$winpid)} log=$log_file"
}

stop_pid_file() {
    local name="$1"
    local pid_file="$RUN_DIR/$name.pid"
    [[ -f "$pid_file" ]] || { log "$name is not running (no pid file)"; return 0; }
    local pid winpid jar
    read -r pid winpid jar < "$pid_file" || true
    if [[ -z "${pid:-}" ]] || ! kill -0 "$pid" 2>/dev/null; then
        warn "$name process is gone; removing pid file"
        rm -f "$pid_file"
        return 0
    fi
    local args
    args="$(ps -p "$pid" -o args= 2>/dev/null || true)"
    if [[ -n "$args" && "$args" != *"$jar"* ]]; then
        warn "$name PID was reused by another process; skip: $args"
        rm -f "$pid_file"
        return 0
    fi
    log "stopping $name (PID=$pid)"
    kill "$pid" 2>/dev/null || true
    local waited=0
    while kill -0 "$pid" 2>/dev/null && (( waited < 10 )); do
        sleep 1
        waited=$((waited + 1))
    done
    if kill -0 "$pid" 2>/dev/null; then
        if [[ -n "$winpid" && "$winpid" != "0" ]] && command -v taskkill >/dev/null 2>&1; then
            taskkill //PID "$winpid" //F >/dev/null 2>&1 || true
        else
            kill -9 "$pid" 2>/dev/null || true
        fi
    fi
    rm -f "$pid_file"
}
