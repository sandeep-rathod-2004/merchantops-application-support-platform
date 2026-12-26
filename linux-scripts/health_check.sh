#!/usr/bin/env bash
set -euo pipefail
URL="${1:-http://localhost:8080/api/health}"
HTTP_CODE="$(curl -sS -o /tmp/merchantops-health.json -w '%{http_code}' "$URL" || true)"
if [[ "$HTTP_CODE" == "200" ]]; then
  echo "[OK] MerchantOps API healthy"
  cat /tmp/merchantops-health.json
  exit 0
fi
echo "[CRITICAL] MerchantOps API health check failed (HTTP ${HTTP_CODE:-no response})"
exit 1
