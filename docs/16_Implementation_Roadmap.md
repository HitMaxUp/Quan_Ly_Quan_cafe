# Implementation Roadmap

## 1. Muc tieu

Roadmap nay chia viec implementation thanh cac phase nho, co thu tu phu thuoc ro rang. Tai lieu nay khong phai code; day la plan de implement sau khi kien truc duoc approve.

## 2. Architecture Decisions

- Maven multi-module gom `shared`, `server-app`, `client-app`.
- DTO Request/Response nam trong `shared`.
- JavaFX client chi goi server qua TCP socket.
- Server Dockerized, PostgreSQL Dockerized.
- Server dung ExecutorService ThreadPool.
- Service layer xu ly business logic.
- DAO layer xu ly JDBC SQL.
- Checkout va create order dung transaction.
- Password dung BCrypt.
- Employee phone/email dung AES-GCM.
- Logback cho technical logs, `audit_logs` cho business audit.

## 3. Dependency Graph

```mermaid
flowchart TD
    A["Maven modules + shared DTO/enums"] --> B["Database schema + Docker env"]
    B --> C["DAO + TransactionManager"]
    C --> D["Services: Auth, Permission"]
    D --> E["Socket server + dispatcher"]
    E --> F["JavaFX login + session"]
    D --> G["Menu/Table/Inventory services"]
    G --> H["Order create + checkout transaction"]
    H --> I["Dashboard + Reports"]
    I --> J["CSV import/export"]
    J --> K["Polish + demo data"]
```

## 4. Phase 1 - Foundation

### Task 1: Maven Multi-Module Skeleton

Description: Create parent Maven project and modules `shared`, `server-app`, `client-app`.

Acceptance criteria:

- Parent build sees all modules.
- `server-app` and `client-app` depend on `shared`.
- No JavaFX dependency in `server-app`.
- No JDBC/PostgreSQL dependency in `client-app`.

Verification:

- `mvn clean compile`

Dependencies: None.

Estimated scope: Medium.

### Task 2: Shared Protocol Contracts

Description: Add request/response envelope, command enum, error code enum, role/permission enums and core DTO placeholders.

Acceptance criteria:

- Common DTOs compile.
- Client/server can reference same command names.
- Error code list matches `docs/12_Socket_Protocol.md`.

Verification:

- `mvn -pl shared test`

Dependencies: Task 1.

Estimated scope: Medium.

### Task 3: Database Schema Migration/Init

Description: Implement documented PostgreSQL schema in `database/init.sql` and demo data in `database/seed.sql`.

Acceptance criteria:

- Required tables exist.
- Foreign keys and unique constraints exist.
- Seed users/menu/tables/inventory enough for demo.
- Seed script is separated from schema script so demo data can be reset independently if needed.

Verification:

- `docker compose up brewmaster-db`
- Connect with psql or container exec and list tables.

Dependencies: Task 1 can be parallel, but schema should settle before DAO.

Estimated scope: Medium.

### Checkpoint 1

- Build modules compile.
- Database starts.
- Schema matches docs.

## 5. Phase 2 - Server Core

### Task 4: Server Config, JDBC Connection, TransactionManager

Description: Read env config, connect PostgreSQL and provide transaction helper.

Acceptance criteria:

- Server can open and close DB connection.
- Transaction helper supports commit/rollback.
- Connection errors are logged safely.

Verification:

- Server smoke test connects to DB.

Dependencies: Task 3.

Estimated scope: Medium.

### Task 5: DAO Foundation

Description: Implement DAOs for users, employees, menu items, tables, orders, order items, ingredients, inventory logs and audit logs.

Acceptance criteria:

- Each DAO has minimal CRUD/read methods needed by MVP.
- DAOs accept connection when part of transaction.
- No business permission logic in DAO.

Verification:

- DAO tests or manual server smoke queries.

Dependencies: Task 4.

Estimated scope: Medium to Large; split by module if needed.

### Task 6: Security Services

Description: Implement BCrypt password hashing/verification and AES-GCM employee phone/email encryption.

Acceptance criteria:

- Password verification works against seeded BCrypt hash.
- AES encrypt/decrypt round trip works.
- Raw phone/email is not logged.

Verification:

- Unit tests for password and AES service.

Dependencies: Task 2, Task 4.

Estimated scope: Small.

### Task 7: Auth And Permission Services

Description: Implement login, session registry and role-based permission check.

Acceptance criteria:

- Valid login returns session token and permissions.
- Invalid login returns safe error.
- Staff cannot pass admin permission check.

Verification:

- Unit tests for AuthService and PermissionService.

Dependencies: Task 5, Task 6.

Estimated scope: Medium.

### Checkpoint 2

- Server can authenticate users.
- Permission checks pass/fail correctly.
- Logs do not include secrets.

## 6. Phase 3 - TCP Server And Client Login

### Task 8: TCP Server And Dispatcher

Description: Implement ServerSocket accept loop, ExecutorService ThreadPool, request parser and dispatcher.

Acceptance criteria:

- Server listens on configured port.
- Each request is handled through ThreadPool.
- Unknown command returns structured error.

Verification:

- Manual socket request or simple integration test.

Dependencies: Task 2, Task 7.

Estimated scope: Medium.

### Task 9: JavaFX Client Shell And Socket Client

Description: Implement JavaFX app shell, SocketClient, RequestExecutor and login screen.

Acceptance criteria:

- Client sends LOGIN over TCP.
- UI does not freeze during request.
- Login success stores session and navigates to app shell.

Verification:

- Manual login with seeded users.

Dependencies: Task 8.

Estimated scope: Medium.

### Checkpoint 3

- End-to-end login works from JavaFX client to Docker server.
- Client has no database dependency.

## 7. Phase 4 - Core POS Slice

### Task 10: Table And Menu Read APIs

Description: Implement table list and menu list for POS.

Acceptance criteria:

- POS can load tables.
- POS can load active menu items.
- Menu filtering by category/search works.

Verification:

- Client POS screen displays real server data.

Dependencies: Task 9.

Estimated scope: Medium.

### Task 11: Create Order Transaction

Description: Implement order creation from selected table and cart items.

Acceptance criteria:

- Cannot create order for occupied table.
- Order and items persist in one transaction.
- Table becomes OCCUPIED.

Verification:

- Manual POS create order.
- Database state consistent after success/failure.

Dependencies: Task 10.

Estimated scope: Medium.

### Task 12: Checkout And Inventory Deduction

Description: Implement checkout transaction, payment fields and inventory deduction.

Acceptance criteria:

- Checkout marks order PAID.
- Table returns AVAILABLE.
- Ingredients deduct according to recipe.
- Inventory logs are inserted.
- Not enough stock rolls back checkout.

Verification:

- Manual checkout demo.
- Inventory low-stock visible after payment.

Dependencies: Task 11.

Estimated scope: Medium.

### Checkpoint 4

- Core flow works: Staff login -> select table -> create order -> checkout -> inventory updates.

## 8. Phase 5 - Management Screens

### Task 13: Menu Management

Description: CRUD/search/filter menu items with permission checks.

Acceptance criteria:

- Admin/Manager can create/update/disable menu items.
- Staff cannot call management commands.
- POS reflects active menu changes.

Verification:

- Manual role test.

Dependencies: Task 12.

Estimated scope: Medium.

### Task 14: Table Management

Description: CRUD/update table status.

Acceptance criteria:

- Admin/Manager can add/update table.
- Invalid status rejected.
- POS table grid reflects changes.

Verification:

- Manual table management test.

Dependencies: Task 10.

Estimated scope: Small to Medium.

### Task 15: Inventory Management

Description: Inventory list, low-stock filter, manual adjust stock.

Acceptance criteria:

- Low-stock warning works.
- Admin/Manager can adjust stock.
- Adjustment inserts inventory log.

Verification:

- Manual inventory test.

Dependencies: Task 12.

Estimated scope: Medium.

### Task 16: Employee Management

Description: CRUD user/employee, role assignment, lock account, AES phone/email.

Acceptance criteria:

- Admin can create employee account.
- Phone/email stored encrypted.
- Staff cannot access employee management.

Verification:

- Manual admin/staff permission test.

Dependencies: Task 7.

Estimated scope: Medium.

## 9. Phase 6 - Dashboard, Reports, CSV, Polish

### Task 17: Dashboard Summary

Description: Revenue, paid orders, occupied tables, top items and low-stock alerts.

Acceptance criteria:

- Dashboard changes after checkout.
- Staff sees limited dashboard if permission-limited.

Verification:

- Manual checkout then dashboard refresh.

Dependencies: Task 12.

Estimated scope: Medium.

### Task 18: Reports And CSV Export

Description: Date-range revenue/order/top item reports and CSV export.

Acceptance criteria:

- Admin/Manager can export CSV.
- Staff is denied if no permission.
- Exported CSV has stable headers.

Verification:

- Manual export file inspection.

Dependencies: Task 17.

Estimated scope: Medium.

### Task 19: CSV Import

Description: CSV import for menu and inventory.

Acceptance criteria:

- Valid CSV imports rows.
- Invalid CSV returns row-level error summary.
- Import writes audit log.

Verification:

- Manual import with valid/invalid files.

Dependencies: Task 13, Task 15.

Estimated scope: Medium.

### Task 20: Demo Polish And Seed Data

Description: Prepare demo accounts, sample menu, tables, ingredients and report data.

Acceptance criteria:

- Demo script in `docs/08_Demo_Script.md` can be followed end-to-end.
- UI labels and errors are polished.
- Server logs are readable.

Verification:

- Full dry-run demo.

Dependencies: All prior MVP tasks.

Estimated scope: Medium.

## 10. Risks And Mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Socket protocol parser becomes fragile | Medium | Keep JSON line format simple and centralize parser |
| JavaFX UI freezes during requests | High | Use background worker for socket calls |
| Checkout transaction partially updates data | High | Use JDBC transaction and rollback on failure |
| Inventory recipe scope grows too large | Medium | Use simple `menu_item_ingredients` mapping only |
| AES key handling leaks into code | High | Read from env only, never commit |
| Team overbuilds reports | Medium | Keep reports to date range, revenue, top items |

## 11. Open Questions Before Implementation

- JSON line protocol or Java ObjectInputStream/ObjectOutputStream? Recommendation: JSON line for easier debugging.
- Exact JavaFX layout approach: FXML or programmatic views? Recommendation: programmatic/ViewModel for speed unless team prefers Scene Builder.
- Do we seed demo password in docs or only in local seed? Recommendation: local seed only.

## 12. Nguon Chinh Thuc

- Maven multi-module guide: https://maven.apache.org/guides/mini/guide-multiple-modules.html
- Java Executors: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Executors.html
- JavaFX Platform: https://openjfx.io/javadoc/17/javafx.graphics/javafx/application/Platform.html
- Docker Compose: https://docs.docker.com/compose/
- PostgreSQL transactions: https://www.postgresql.org/docs/current/tutorial-transactions.html
