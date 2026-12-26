#!/usr/bin/env bash
set -euo pipefail
LOG_FILE="${1:-./application.log}"
if [[ ! -f "$LOG_FILE" ]]; then echo "Usage: $0 path/to/application.log"; exit 2; fi
echo "=== Severity summary ==="
grep -Eo '\b(INFO|WARN|ERROR|DEBUG)\b' "$LOG_FILE" | sort | uniq -c || true
echo
echo "=== Recent errors ==="
grep -i 'ERROR' "$LOG_FILE" | tail -n 20 || true
echo
echo "=== Common error patterns ==="
grep -i 'ERROR' "$LOG_FILE" | sed -E 's/[0-9]{4}-[0-9]{2}-[0-9]{2}[^ ]*//g' | sort | uniq -c | sort -nr | head -10 || true
