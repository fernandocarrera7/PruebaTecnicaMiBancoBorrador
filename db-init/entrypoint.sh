#!/usr/bin/env bash
set -euo pipefail

echo "[dbinit] Esperando SQL Server..."
# Espera a que el motor responda por nombre de servicio
until /opt/mssql-tools18/bin/sqlcmd -S sqlserver -U sa -P 'Systemas.00' -C -Q "SELECT 1" >/dev/null 2>&1; do
  sleep 2
done
echo "[dbinit] SQL Server OK"

# Normaliza CRLF -> LF para que GO funcione bien en linux
tr -d '\r' < /init/quotes_init.sql > /tmp/quotes.sql

echo "[dbinit] Ejecutando /tmp/quotes.sql"
/opt/mssql-tools18/bin/sqlcmd -S sqlserver -U sa -P 'Systemas.00' -C -i /tmp/quotes.sql

echo "[dbinit] Validando DB y tabla"
/opt/mssql-tools18/bin/sqlcmd -S sqlserver -U sa -P 'Systemas.00' -C -Q "IF DB_ID('quotesdb') IS NULL BEGIN PRINT 'DB_NOT_READY'; THROW 50001, 'DB_NOT_READY', 1; END"
/opt/mssql-tools18/bin/sqlcmd -S sqlserver -U sa -P 'Systemas.00' -C -d quotesdb -Q "IF OBJECT_ID('dbo.quotes','U') IS NULL BEGIN PRINT 'TABLE_NOT_READY'; THROW 50002, 'TABLE_NOT_READY', 1; END"

echo "[dbinit] quotesdb + dbo.quotes listos."