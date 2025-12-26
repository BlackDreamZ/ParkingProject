#!/usr/bin/env bash
set -euo pipefail

mkdir -p db

sudo docker compose exec -T postgres bash -lc "PGPASSWORD=parking pg_dump -U parking -d parking --schema-only --no-owner --no-privileges" > db/dump.sql

echo "DB schema dumped to db/dump.sql"
