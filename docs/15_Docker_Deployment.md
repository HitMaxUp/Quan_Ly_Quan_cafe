# Docker Deployment

## 1. Muc tieu

Docker chi dung cho backend server va PostgreSQL. JavaFX client chay native tren host machine de dung tinh chat desktop app va tranh over-engineering.

## 2. Runtime Topology

```mermaid
flowchart LR
    Host["Host Machine"] --> Client["JavaFX Client<br/>Native"]
    Client -->|"TCP localhost:9000"| Server["brewmaster-server<br/>Docker"]
    Server -->|"JDBC internal network"| DB["brewmaster-db<br/>PostgreSQL Docker"]
    Server --> Logs["./logs mounted to /app/logs"]
```

## 3. Target Compose Direction

Giai doan nay chi document kien truc, khong sua `docker-compose.yml`. Khi implement, root `docker-compose.yml` can gom:

- `brewmaster-db`
  - image: `postgres:16-alpine`
  - port: `5432:5432`
  - volume: `postgres_data`
  - init script: `./database/init.sql`
  - seed script: `./database/seed.sql`
- `brewmaster-server`
  - build from `docker/server.Dockerfile`
  - port: `9000:9000`
  - env DB connection to `brewmaster-db`
  - env `AES_SECRET`
  - logs mounted to `./logs:/app/logs`

Required support files for later implementation:

- `docker-compose.yml` at project root.
- `docker/server.Dockerfile`.
- `.env.example`.
- `database/init.sql`.
- `database/seed.sql`.
- host `logs/` mount or named log volume.

## 4. Environment Variables

Required `.env` values:

```text
POSTGRES_DB=brewmaster
POSTGRES_USER=brewmaster
POSTGRES_PASSWORD=change_me
SERVER_PORT=9000
AES_SECRET=change_me_32_byte_secret
```

Rules:

- `.env` khong nen commit neu co secret that.
- Demo secret co the dung local-only.
- Client chi can biet host/port server, khong biet DB credentials.

## 5. Container Responsibilities

### `brewmaster-db`

- Run PostgreSQL.
- Persist data in Docker volume.
- Execute init SQL only on first database initialization.
- Expose 5432 for local debugging; client app still must not use it.

### `brewmaster-server`

- Run Java backend socket server.
- Listen on `SERVER_PORT`.
- Connect to PostgreSQL through Docker network hostname `brewmaster-db`.
- Write logs to `/app/logs`.
- Perform all business logic and database access.

### JavaFX Client

- Run on host via Maven/Java.
- Connect to `localhost:9000`.
- No Docker container required.

## 6. Startup Order

```mermaid
sequenceDiagram
    participant Compose as Docker Compose
    participant DB as brewmaster-db
    participant Server as brewmaster-server
    participant Client as JavaFX Client

    Compose->>DB: start PostgreSQL
    DB-->>Compose: healthcheck healthy
    Compose->>Server: start backend
    Server->>DB: JDBC connect
    Client->>Server: TCP connect localhost:9000
```

## 7. Deployment Commands For Later

These are documentation-only commands, not executed in this task.

```text
docker compose up --build
docker compose down
docker compose logs -f brewmaster-server
docker compose logs -f brewmaster-db
```

Client later:

```text
mvn -pl client-app javafx:run
```

Exact Maven command may change after `pom.xml` is implemented.

## 8. Networking

- Server container and DB container communicate through Docker Compose network.
- Server uses `jdbc:postgresql://brewmaster-db:5432/${POSTGRES_DB}`.
- Host JavaFX client connects to published server port `localhost:9000`.
- Do not publish internal admin/debug ports unless needed for demo.

## 9. Volumes

| Volume/Mount | Purpose |
|---|---|
| `postgres_data` | Persistent PostgreSQL data |
| `./database/init.sql` | Initial database schema setup |
| `./database/seed.sql` | Demo data setup |
| `./logs:/app/logs` | Server logs visible on host |

PostgreSQL init note:

- Khi implement compose, mount `database/init.sql` vao `/docker-entrypoint-initdb.d/01_init.sql`.
- Mount `database/seed.sql` vao `/docker-entrypoint-initdb.d/02_seed.sql`.
- Official Postgres image chi chay cac init scripts khi data directory moi/rong. Neu muon chay lai seed tu dau, can reset volume demo co chu y.

## 10. Health Checks

Database:

- Use `pg_isready` to gate server startup.

Server:

- For pure TCP server MVP, healthcheck can be future scope.
- Simple future option: server accepts `PING` command and returns `PONG`.

## 11. Docker Boundaries

Always:

- Dockerize backend server and PostgreSQL.
- Keep JavaFX client native.
- Use environment variables for DB and AES secret.
- Mount logs for demo/debug.

Never:

- Put JavaFX client in Docker.
- Add Kubernetes.
- Add Redis.
- Add REST reverse proxy.
- Let client connect to DB container.

## 12. Seed Data Update

`database/seed.sql` can tao bo demo gon cho MVP:

- Tai khoan `admin`, `manager`, `staff`.
- Khoang 15-20 ban ghi chinh cho users, employees, menu, tables, ingredients, orders va logs.
- Mot so order `PAID` de dashboard/doanh thu co du lieu.
- Mot so order `OPEN/UNPAID` de test don dang mo.
- Payment history dung `PAID`, khong dung trang thai cu `COMPLETED`.

## 13. Nguon Chinh Thuc

- Docker Compose overview: https://docs.docker.com/compose/
- Docker Compose services/env/volumes reference: https://docs.docker.com/reference/compose-file/services/
- PostgreSQL official image reference: https://hub.docker.com/_/postgres
