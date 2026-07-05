#!/usr/bin/env bash
set -euo pipefail

DB_NAME="${DB_NAME:-gym_membership}"
BACKUP_DIR="${BACKUP_DIR:-/backup}"
STAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_FILE="$BACKUP_DIR/${DB_NAME}_${STAMP}.dump"

pg_dump --format=custom --file="$BACKUP_FILE" "$DB_NAME"

gpg --symmetric --cipher-algo AES256 "$BACKUP_FILE"

# Restore example:
# createdb gym_membership_restore_test
# gpg --decrypt gym_membership_YYYYMMDD_HHMMSS.dump.gpg > /tmp/restore.dump
# pg_restore --dbname=gym_membership_restore_test /tmp/restore.dump
