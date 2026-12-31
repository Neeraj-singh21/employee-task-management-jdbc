<!-- Author: Neeraj Singh -->
# docker-compose.yml

Optional shortcut if you do not want to install MySQL 8 directly on your machine:

```bash
docker compose up -d
```

It spins up `mysql:8.0` on port `3306`, creates `task_manager_db` with `task_user` / `task_password_123`, and runs `sql/schema.sql` then `sql/seed.sql` automatically (`01-` and `02-` prefixes control execution order).

One gotcha: Docker's init scripts only run when the volume is empty. To wipe everything and start fresh after editing the schema, run `docker compose down -v` and then `docker compose up -d`. If you already run MySQL locally, you can ignore this file.
