#!/usr/bin/env bash
# Point-in-time recovery: replays the changes made after a full backup, from the copied binary logs.
# Run db/backup/restore.sh with the same backup file first.
#
# 1. See every change made after the backup (changes nothing):
#      bash db/backup/restore-binlogs.sh backups/full/streamflix_2026-12-07_0300.sql.gz
# 2. Replay the changes up to, but not including, the mistake (file and position from step 1):
#      bash db/backup/restore-binlogs.sh backups/full/streamflix_2026-12-07_0300.sql.gz binlog.000003 631
#    Or replay every copied change, when there was no mistake (for example a lost disk):
#      bash db/backup/restore-binlogs.sh backups/full/streamflix_2026-12-07_0300.sql.gz all

# Stop at the first command that fails.
set -e

backup_file="$1"
stop_file="$2"
stop_position="$3"

if [ ! -f "$backup_file" ]
then
    echo "Give the full backup file, for example:"
    echo "  bash db/backup/restore-binlogs.sh backups/full/streamflix_2026-12-07_0300.sql.gz"
    exit 1
fi

# Turn the file path into a full path before changing folder.
backup_file="$(cd "$(dirname "$backup_file")" && pwd)/$(basename "$backup_file")"

# Go to the folder with compose.yaml, so "docker compose" finds the database.
cd "$(dirname "$0")/../.."

# The top of the backup says which binary log folder belongs to it, and the file and position it was taken at.
binlog_folder=$(gunzip -c "$backup_file" | head -n 30 | grep "Binary logs for this backup" | sed "s/.*: //")
start_file=$(gunzip -c "$backup_file" | head -n 30 | grep "CHANGE REPLICATION SOURCE" | sed "s/.*SOURCE_LOG_FILE='\([^']*\)'.*/\1/")
start_position=$(gunzip -c "$backup_file" | head -n 30 | grep "CHANGE REPLICATION SOURCE" | sed "s/.*SOURCE_LOG_POS=\([0-9]*\).*/\1/")

if [ ! -d "$binlog_folder" ]
then
    echo "Binary log folder not found: $binlog_folder"
    exit 1
fi

echo "Backup taken at $start_file position $start_position. Binary logs in $binlog_folder"

tools_image="percona/percona-server:8.4"
export MSYS_NO_PATHCONV=1
binlog_mount="$(pwd)/$binlog_folder:/binlogs:ro"

# Only the binary logs from the backups file onwards are needed, up to the stop file.
binlogs=""
for binlog in $(ls "$binlog_folder" | sort)
do
    if [ "$binlog" \< "$start_file" ]
    then
        continue
    fi
    if [ -n "$stop_file" ] && [ "$stop_file" != "all" ] && [ "$binlog" \> "$stop_file" ]
    then
        continue
    fi
    binlogs="$binlogs $binlog"
done

# Step 1: list the changes. Each line is: file, position, time (UTC), and the change.
if [ -z "$stop_file" ]
then
    for binlog in $binlogs
    do
        start_option=""
        if [ "$binlog" = "$start_file" ]
        then
            start_option="--start-position=$start_position"
        fi

        docker run --rm -v "$binlog_mount" "$tools_image" \
            mysqlbinlog $start_option --verbose --base64-output=DECODE-ROWS "/binlogs/$binlog" \
        | awk -v file="$binlog" '
            /^# at / { position = $3 }
            /^#[0-9][0-9][0-9][0-9][0-9][0-9] / {
                time = "20" substr($1, 2, 2) "-" substr($1, 4, 2) "-" substr($1, 6, 2) " " $2
            }
            /^BEGIN/ { transaction_start = position }
            /^### (INSERT|UPDATE|DELETE)/ {
                change = $0
                sub(/^### /, "", change)
                line = file "  " transaction_start "  " time "  " change
                if (line != shown) { print line; shown = line }
            }
            /^(DROP|TRUNCATE|ALTER|RENAME) / {
                print file "  " position "  " time "  " $0
            }'
    done
    echo
    echo "To replay up to a mistake, give its file and position:"
    echo "  bash db/backup/restore-binlogs.sh <backup file> <file> <position>"
    exit 0
fi

# Step 2: replay. --start-position counts in the first file, --stop-position in the last one.
# --stop-position stops just before the change at that position, so the mistake is not replayed.
stop_option=""
if [ "$stop_file" != "all" ]
then
    if [ -z "$stop_position" ]
    then
        echo "Give the position as well, for example: binlog.000003 631"
        exit 1
    fi
    stop_option="--stop-position=$stop_position"
fi

binlog_paths=""
for binlog in $binlogs
do
    binlog_paths="$binlog_paths /binlogs/$binlog"
done

echo "Replaying:$binlogs"
read -r -p "Type yes to continue: " answer
if [ "$answer" != "yes" ]
then
    echo "Stopped. Nothing was changed."
    exit 1
fi

docker run --rm -v "$binlog_mount" "$tools_image" \
    mysqlbinlog --start-position="$start_position" $stop_option $binlog_paths \
| docker compose exec -T -e MYSQL_PWD=streamflix-root-local db mysql --user=root

echo "Changes replayed."
