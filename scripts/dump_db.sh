#!/usr/bin/env bash
set -euo pipefail

# Run from repo root.
# Requires Docker Compose and that postgres service is up.
# Uses sudo because you run docker compose via sudo on your machine.

mkdir -p db

sudo docker compose exec -T postgres bash -lc "PGPASSWORD=parking pg_dump -U parking -d parking --schema-only --no-owner --no-privileges" > db/dump.sql

echo "DB schema dumped to db/dump.sql"
