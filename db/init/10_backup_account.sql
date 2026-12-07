-- Backup account: used only by db/backup/backup.sh and db/backup/backup-binlogs.sh.
CREATE USER IF NOT EXISTS 'backup_account'@'localhost' IDENTIFIED BY 'streamflix-backup-local';

-- Read the tables and the definitions of views and triggers, so the backup contains all of them.
GRANT SELECT, SHOW VIEW, TRIGGER ON streamflix.* TO 'backup_account'@'localhost';

-- Read the code of the stored procedures, so they are in the backup too.
GRANT SHOW_ROUTINE ON *.* TO 'backup_account'@'localhost';

-- See which binary log file is in use, so the backup can note where it was taken.
GRANT REPLICATION CLIENT ON *.* TO 'backup_account'@'localhost';

GRANT RELOAD ON *.* TO 'backup_account'@'localhost';
