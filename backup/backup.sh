#!/bin/sh
set -eu
umask 077
STAMP="$(date +%Y%m%d_%H%M%S)"
TARGET="/backups/zelo_${STAMP}.dump"
TMP="${TARGET}.tmp"
trap 'rm -f "$TMP"' EXIT HUP INT TERM
export PGPASSWORD="${POSTGRES_PASSWORD:?POSTGRES_PASSWORD não configurada}"
pg_dump -h database -U "${POSTGRES_USER:?POSTGRES_USER não configurada}" \
  -d "${POSTGRES_DB:?POSTGRES_DB não configurada}" -Fc -f "${TMP}"
pg_restore --list "${TMP}" >/dev/null
mv "${TMP}" "${TARGET}"
find /backups -type f -name 'zelo_*.dump' -mtime "+${BACKUP_RETENTION_DAYS:-7}" -delete
echo "Backup concluído e validado: ${TARGET}"
