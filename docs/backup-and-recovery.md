# Backup and recovery protocol

| | |
|---|---|
| Full backup | Every night at 03:00, `mysqldump` |
| Incremental backup | Every hour, copy of the MySQL binary logs |
| Max data loss (RPO) | 1 hour |
| Time to recover (RTO) | Under 1 hour (tested full restore: 5 seconds) |
| Kept | 30 days, outside the database server, plus an encrypted copy elsewhere |

## What the system needs

| Data | Tables | If lost |
|---|---|---|
| Money | `subscriptions`, `payments`, `invitations` | Payments and discounts cant be proved. Must not be lost. |
| Accounts | `accounts`, `account_tokens`, `profiles`, preferences | Customers cannot log in. Must not be lost. |
| Catalogue | `titles`, `seasons`, `episodes` and their lookups | Content managers enter it again. |
| Viewing | `watch_list_items`, `viewing_sessions` | Customers lose their place. Annoying, not serious. |

## Backup type and frequency

- **Full backup, every night at 03:00** (`db/backup/backup.sh`): `mysqldump` saves the whole database
  (tables, data, views, procedures and triggers) as one SQL file. The API keeps working while it runs.
  The database is small, so this takes only seconds. 03:00 is when the fewest people are watching.
- **Incremental backup, every hour** (`db/backup/backup-binlogs.sh`): MySQL writes every change to a log file,
  the binary log. Every hour the script copies that log out of the database. So if something goes wrong,
  at most one hour of changes is lost.

## Storage and retention

- **Where:** in the `backups/` folder on the computer, not inside the database itself. So if the database is
  lost, the backups are still there. The folder is not uploaded to Git. In a real setup, a copy would also be
  stored somewhere else every night, for example in the cloud.
- **Encrypted:** the backups contain emails, passwords (hashed) and payments, so the copy stored elsewhere is encrypted.
- **Kept for 30 days:** long enough to fix a mistake that is noticed late. Not longer, because people who delete
  their account should not stay in our backups for long (GDPR). The scripts delete backups older than 30 days.

## Backup account

The scripts log in as `backup_account` (`db/init/10_backup_account.sql`), not root.

| Right | Needed to |
|---|---|
| `SELECT`, `SHOW VIEW`, `TRIGGER` on `streamflix` | Read tables, views and triggers |
| `SHOW_ROUTINE` | Read stored procedures |
| `REPLICATION CLIENT` | See the current binary log |
| `RELOAD` | Briefly lock to record the log position, and close the log hourly |

It cannot change data and only logs in from inside the container (`@localhost`). Restores need root.

## Running the backups

Run in bash (Git Bash on Windows) from the `streamflix` folder. Schedule with `crontab -e` (or Windows Task Scheduler):

```text
0 3 * * *  cd /srv/streamflix && bash db/backup/backup.sh
0 * * * *  cd /srv/streamflix && bash db/backup/backup-binlogs.sh
```

An incomplete dump is deleted and reported as `Backup FAILED`.

## Recovery

### A. Database lost or damaged

1. `docker compose up -d db` (a new database; `db/init` recreates the accounts).
2. `bash db/backup/restore.sh backups/full/<newest>.sql.gz` and type `yes`.
3. `bash db/backup/restore-binlogs.sh backups/full/<newest>.sql.gz all` to replay later changes.
4. `docker compose up -d`, then check the app and an employee login.
5. `bash db/backup/backup.sh`: the new server needs its own first full backup.

### B. Undo a mistake

1. `docker compose stop api app`, then `bash db/backup/backup-binlogs.sh`.
2. Restore the last full backup from before the mistake with `restore.sh`.
3. `bash db/backup/restore-binlogs.sh <backup>` lists the changes since (times in UTC):
   ```text
   binlog.000002  237  2026-12-07 4:52:19  INSERT INTO `streamflix`.`genres`
   binlog.000003  237  2026-12-07 4:52:22  INSERT INTO `streamflix`.`genres`
   binlog.000003  550  2026-12-07 4:52:22  DELETE FROM `streamflix`.`payments`
   ```
4. `bash db/backup/restore-binlogs.sh <backup> binlog.000003 550` replays everything before the mistake.
5. Redo later changes by hand if needed, then `docker compose up -d`.

`mysqlbinlog` comes from the `percona/percona-server:8.4` image (not in the MySQL image)

## Testing

Monthly, restore on a separate test database and compare `accounts` and `payments` counts:

```bash
export COMPOSE_PROJECT_NAME=streamflix-restore-test STREAMFLIX_DB_PORT=4112
docker compose up -d --wait db
bash db/backup/restore.sh backups/full/<newest>.sql.gz
bash db/backup/restore-binlogs.sh backups/full/<newest>.sql.gz all
docker compose down -v
```

| Date | Test | Result |
|---|---|---|
| 2026-12-07 | Full backup of a fresh database as `backup_account` | Passed: 17 KB, all 46 procedures, 2 triggers and the views |
| 2026-12-07 | Volume deleted, new server, full restore | Passed in 5 seconds; API, employees and data work |
| 2026-12-07 | `DELETE FROM payments` after two new changes, recover to just before it | Passed: both changes and all 11 payments back |
| 2026-12-07 | Replay all binary logs | Passed: every change replayed |
| 2026-12-07 | `backup_account` runs `DELETE FROM payments` and reads `mysql.user` | Passed: both denied |
