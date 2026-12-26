#!/usr/bin/env bash
set -euo pipefail
API="${1:-http://localhost:8080}"
OUT="${2:-merchantops-daily-report.json}"
curl -fsS "$API/api/reports/daily" -o "$OUT"
echo "Daily report saved to: $OUT"
