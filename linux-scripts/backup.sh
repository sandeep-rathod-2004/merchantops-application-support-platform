#!/usr/bin/env bash
set -euo pipefail
DB_DIR="${1:-../backend/data}"
BACKUP_DIR="${2:-./backups}"
mkdir -p "$BACKUP_DIR"
STAMP="$(date +%Y%m%d-%H%M%S)"
if [[ -d "$DB_DIR" ]]; then tar -czf "$BACKUP_DIR/merchantops-$STAMP.tar.gz" "$DB_DIR"; echo "Backup created."; else echo "Database directory not found: $DB_DIR"; exit 1; fi
