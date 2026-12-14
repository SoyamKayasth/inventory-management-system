# Backup and isolated recovery

Target at most 24 hours of data loss and 4 hours to restore. Use an authorized database backup role and a restricted PostgreSQL password file. Never put passwords on the command line. Protect dumps like the database, encrypt at rest, restrict access and keep an encrypted offline copy. Retain daily and weekly generations according to business requirements. Monitor exit codes and test a restore regularly.

## Windows PowerShell

Add PostgreSQL bin to PATH. Define PGHOST, PGPORT and PGUSER for the backup connection and use a private backup directory. Schedule this script with Windows Task Scheduler daily at 22:00 under the backup account. Log success or failure without secrets.

```powershell
$file = Join-Path $env:IPMS_BACKUPS ("inventory-" + (Get-Date -Format yyyyMMdd-HHmmss) + ".dump")
pg_dump -Fc -f $file inventory_db
if ($LASTEXITCODE -ne 0) { throw "Backup failed" }
pg_restore -l $file
if ($LASTEXITCODE -ne 0) { throw "Archive unreadable" }
```

On an isolated recovery server set PGHOST, PGPORT and PGUSER to the recovery instance and use the protected archive path in $file.

```powershell
createdb ipms_drill
if ($LASTEXITCODE -ne 0) { throw "Choose a fresh target" }
pg_restore --exit-on-error --no-owner --no-privileges -d ipms_drill $file
if ($LASTEXITCODE -ne 0) { throw "Restore failed" }
```

## Linux

Schedule a private script with cron using `0 22 * * * /opt/ipms/backup.sh`. Configure PGHOST, PGPORT, PGUSER and IPMS_BACKUPS for the service account.

```sh
set -eu
umask 077
file="$IPMS_BACKUPS/inventory-$(date +%Y%m%d-%H%M%S).dump"
pg_dump -Fc -f "$file" inventory_db
pg_restore -l "$file" >/dev/null
```

Separately on the isolated server only, with file pointing to the copy, run `createdb ipms_drill && pg_restore --exit-on-error --no-owner --no-privileges -d ipms_drill "$file"`.

Check row counts, migration version, recent sales, balances and access. The query below must return zero rows. Record elapsed recovery time and archive age. Do not overwrite the live database. Switch applications to a recovered instance only after owner approval.

```sql
select i.product_id from inventory i left join stock_movements m using(product_id)
group by i.product_id,i.available_quantity
having i.available_quantity<>coalesce(sum(m.stock_after-m.stock_before),0);
```

See TEST_REPORT.md for the disposable test drill. Scheduling and off-machine recovery remain deployment responsibilities.
