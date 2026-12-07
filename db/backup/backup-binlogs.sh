#!/usr/bin/env bash
# Copies the binary logs out of the database container. Planned to run every hour.
# The binary log records every change to the database, so together with the last full backup
# it can bring the database back to any moment, at most one hour ago.
# Run it from anywhere: bash db/backup/backup-binlogs.sh

# Stop at the first command that fails.
set -e

# Go to the folder with compose.yaml, so "docker compose" finds the database.
cd "$(dirname "$0")/../.."

# A new database server starts again at binlog.000001, so each server gets its own folder.
server_id=$(docker compose exec -T -e MYSQL_PWD=streamflix-backup-local db \
    mysql --user=backup_account --skip-column-names --execute="SELECT @@server_uuid" | tr -d '\r')
binlog_folder="backups/binlogs/$server_id"
mkdir -p "$binlog_folder"

# Close the current binary log and start a new one, so the closed one is complete and can be copied.
docker compose exec -T -e MYSQL_PWD=streamflix-backup-local db \
    mysql --user=backup_account --execute="FLUSH BINARY LOGS"

# List all binary logs. The last one is still being written, so it is not copied.
binlogs=$(docker compose exec -T -e MYSQL_PWD=streamflix-backup-local db \
    mysql --user=backup_account --skip-column-names --execute="SHOW BINARY LOGS" | cut -f 1 | tr -d '\r')
current_binlog=$(echo "$binlogs" | tail -n 1)

for binlog in $binlogs
do
    if [ "$binlog" = "$current_binlog" ]
    then
        continue
    fi

    # Copied in an earlier run already.
    if [ -f "$binlog_folder/$binlog" ]
    then
        continue
    fi

    # MSYS_NO_PATHCONV stops Git Bash on Windows from changing the path inside the container.
    MSYS_NO_PATHCONV=1 docker compose cp "db:/var/lib/mysql/$binlog" "$binlog_folder/$binlog"
    echo "Copied $binlog"
done

# Keep 30 days of binary logs, the same as the full backups.
find "backups/binlogs" -name "binlog.*" -mtime +30 -delete
