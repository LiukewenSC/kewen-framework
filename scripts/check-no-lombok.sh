#!/usr/bin/env bash
# 检查仓库中是否重新引入 Lombok 依赖、源码引用、模板输出或 README 提及
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

failed=0
report() {
    echo "[FAIL] $1" >&2
    echo "$2" >&2
    failed=1
}

pom_hits="$(find . -name pom.xml -not -path './.git/*' -not -path '*/target/*' -print0 \
    | xargs -0 -r awk '
        /<exclusion>/ { inExclusion=1 }
        /<\/exclusion>/ { inExclusion=0 }
        /org\.projectlombok|<artifactId>lombok<\/artifactId>/ {
            if (!inExclusion) { print FILENAME ":" FNR ":" $0 }
        }
    ' 2>/dev/null || true)"
if [ -n "$pom_hits" ]; then
    report "POM 中仍存在 Lombok 依赖" "$pom_hits"
fi

java_hits="$(grep -RInE --include='*.java' --exclude-dir=.git --exclude-dir=target --exclude-dir=openspec \
    'import[[:space:]]+lombok\.|@lombok\.' . 2>/dev/null || true)"
if [ -n "$java_hits" ]; then
    report "Java 源码仍引用 Lombok" "$java_hits"
fi

vm_hits="$(grep -RIniE --include='*.vm' --exclude-dir=.git --exclude-dir=target --exclude-dir=openspec \
    'lombok' . 2>/dev/null || true)"
if [ -n "$vm_hits" ]; then
    report "Velocity 模板仍引用 Lombok" "$vm_hits"
fi

readme_hits="$(grep -RIniE --include='README*.md' --exclude-dir=.git --exclude-dir=target --exclude-dir=openspec \
    'lombok' . 2>/dev/null || true)"
if [ -n "$readme_hits" ]; then
    report "README 仍提及 Lombok" "$readme_hits"
fi

if [ "$failed" -ne 0 ]; then
    echo "Lombok 残留检查失败" >&2
    exit 1
fi

echo "OK: no Lombok dependency, import, annotation, template output or README reference found."
