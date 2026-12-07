#!/usr/bin/env bash
# Puts a full backup back into the database. Everything now in the streamflix database is replaced.
# Use: bash db/backup/restore.sh backups/full/streamflix_2026-12-07_0300.sql.gz
# For point-in-time recovery, follow the steps in docs/backup-and-recovery.md after this script.

# Stop at the first command that fails.
set -e

backup_file="$1"

if [ -z "$backup_file" ]
then
    echo "Give the backup file to restore, for example:"
    echo "  bash db/backup/restore.sh backups/full/streamflix_2026-12-07_0300.sql.gz"
    exit 1
fi

if [ ! -f "$backup_file" ]
then
    echo "Backup file not found: $backup_file"
    exit 1
fi

# Turn the file path into a full path before changing folder.
backup_file="$(cd "$(dirname "$backup_file")" && pwd)/$(basename "$backup_file")"

# Go to the folder with compose.yaml, so "docker compose" finds the database.
cd "$(dirname "$0")/../.."

echo "This replaces everything in the streamflix database with: $backup_file"
read -r -p "Type yes to continue: " answer
if [ "$answer" != "yes" ]
then
    echo "Stopped. Nothing was changed."
    exit 1
fi

docker compose exec -T -e MYSQL_PWD=streamflix-root-local db \
    mysql --user=root --execute="DROP DATABASE IF EXISTS streamflix"

gunzip -c "$backup_file" | docker compose exec -T -e MYSQL_PWD=streamflix-root-local db \
    mysql --user=root

echo "Restored. The binary log position of this backup (for point-in-time recovery):"
gunzip -c "$backup_file" | head -n 30 | grep -e "Binary logs for this backup" -e "CHANGE REPLICATION SOURCE"
