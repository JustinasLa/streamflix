#!/usr/bin/env bash
# Full backup of the streamflix database. Planned to run every night at 03:00.
# Writes backups/full/streamflix_<date>_<time>.sql.gz and deletes full backups older than 30 days.
# Run it from anywhere: bash db/backup/backup.sh

# Stop at the first command that fails.
set -e

# Go to the folder with compose.yaml, so "docker compose" finds the database.
cd "$(dirname "$0")/../.."

backup_folder="backups/full"
mkdir -p "$backup_folder"

file="$backup_folder/streamflix_$(date +%Y-%m-%d_%H%M).sql"

# Every new database server has its own id. Its binary logs are kept in a folder with that id
# (see backup-binlogs.sh), so this line says which folder belongs to this backup.
server_id=$(docker compose exec -T -e MYSQL_PWD=streamflix-backup-local db \
    mysql --user=backup_account --skip-column-names --execute="SELECT @@server_uuid" | tr -d '\r')
echo "-- Binary logs for this backup: backups/binlogs/$server_id" > "$file"

# --single-transaction  reads everything as it was at one moment, without stopping the API
# --routines --triggers  also saves the stored procedures and triggers (views are always saved)
# --source-data=2       notes the binary log file and position at that moment, for point-in-time recovery
if ! docker compose exec -T -e MYSQL_PWD=streamflix-backup-local db \
    mysqldump --user=backup_account \
        --single-transaction --routines --triggers --source-data=2 \
        --no-tablespaces --set-gtid-purged=OFF \
        --databases streamflix >> "$file"
then
    rm -f "$file"
    echo "Backup FAILED: mysqldump stopped with an error. Nothing was saved."
    exit 1
fi

# mysqldump writes this line last. Without it the backup is not complete.
if ! tail -n 1 "$file" | grep -q "Dump completed"
then
    rm -f "$file"
    echo "Backup FAILED: the file is incomplete. Nothing was saved."
    exit 1
fi

gzip "$file"
echo "Backup saved: $file.gz"

# Keep 30 days of full backups.
find "$backup_folder" -name "streamflix_*.sql.gz" -mtime +30 -delete
