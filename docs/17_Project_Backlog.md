# Project Backlog

## 1. Purpose

Backlog nay chia BrewMaster Cafe Management System thanh milestones, epics va implementation-ready tasks. Moi task duoc viet nhu mot issue co the giao cho developer/agent lam rieng, nhung van giu thu tu phu thuoc de tranh lam sai kien truc.

Constraint lap lai:

- Khong co JavaFX client nao ket noi database truc tiep.
- Client chi giao tiep voi server qua TCP Socket.
- Server xu ly business logic, authorization, transaction va database.
- Server dung ExecutorService ThreadPool.
- Persistence dung JDBC DAO + Service Layer.
- PostgreSQL va backend server chay trong Docker.
- JavaFX client chay native tren host.

## 2. Dependency Map

```mermaid
flowchart TD
    M01["1 Project skeleton"] --> M02["2 Shared DTO/request/response"]
    M02 --> M03["3 Database schema and seed data"]
    M03 --> M04["4 Docker backend environment"]
    M04 --> M05["5 Server socket foundation"]
    M05 --> M06["6 Authentication and authorization"]
    M03 --> M07["7 DAO layer"]
    M06 --> M08["8 Service layer"]
    M07 --> M08
    M02 --> M09["9 JavaFX app shell and navigation"]
    M09 --> M10["10 Login UI"]
    M10 --> M11["11 Dashboard UI"]
    M10 --> M12["12 POS order screen"]
    M08 --> M12
    M08 --> M13["13 Menu management CRUD"]
    M08 --> M14["14 Table management CRUD"]
    M08 --> M15["15 Inventory management CRUD"]
    M08 --> M16["16 Employee management CRUD"]
    M13 --> M17["17 CSV import/export"]
    M15 --> M17
    M05 --> M18["18 Logging and error handling"]
    M12 --> M19["19 Final code review"]
    M17 --> M19
    M19 --> M20["20 README/report/slide"]
```

## 3. Issue Labels

- `type:afk`: co the lam khong can hoi them neu docs da approved.
- `type:hitl`: can review/approval cua nguoi dung hoac team truoc khi merge.
- `area:client`
- `area:server`
- `area:shared`
- `area:database`
- `area:docker`
- `area:docs`
- `risk:high`

---

## Milestone 1: Project Skeleton

### Epic 1.1: Maven multi-module foundation

#### Task M01-T01: Create parent Maven project

Type: `type:afk`

Goal:

- Tao parent Maven project cho Java 21 va khai bao cac modules chinh.

Files to create/change:

- `pom.xml`
- `.gitignore`
- `client-app/pom.xml`
- `server-app/pom.xml`
- `shared/pom.xml`

Acceptance criteria:

- Parent `pom.xml` khai bao modules `shared`, `server-app`, `client-app`.
- Maven compiler target/source la Java 21.
- `mvn clean compile` chay duoc voi skeleton rong.
- Chua them Spring Boot, REST framework, Redis hay web frontend dependency.

Dependencies:

- None.

#### Task M01-T02: Add baseline source/resource directories

Type: `type:afk`

Goal:

- Tao cau truc thu muc Maven chuan de cac milestone sau co noi dat code/test/resource.

Files to create/change:

- `shared/src/main/java/com/brewmaster/shared/.gitkeep`
- `shared/src/test/java/com/brewmaster/shared/.gitkeep`
- `server-app/src/main/java/com/brewmaster/server/.gitkeep`
- `server-app/src/main/resources/.gitkeep`
- `server-app/src/test/java/com/brewmaster/server/.gitkeep`
- `client-app/src/main/java/com/brewmaster/client/.gitkeep`
- `client-app/src/main/resources/.gitkeep`
- `client-app/src/test/java/com/brewmaster/client/.gitkeep`

Acceptance criteria:

- Tat ca module co `src/main` va `src/test` hop le.
- Build Maven khong fail vi thieu thu muc/resource.
- Chua co implementation Java business logic.

Dependencies:

- M01-T01.

---

## Milestone 2: Shared DTO/request/response Module

### Epic 2.1: Protocol contracts

#### Task M02-T01: Define protocol envelopes and command constants

Type: `type:afk`

Goal:

- Tao contract chung cho TCP socket request/response theo `docs/12_Socket_Protocol.md`.

Files to create/change:

- `shared/src/main/java/com/brewmaster/shared/protocol/RequestEnvelope.java`
- `shared/src/main/java/com/brewmaster/shared/protocol/ResponseEnvelope.java`
- `shared/src/main/java/com/brewmaster/shared/protocol/CommandType.java`
- `shared/src/main/java/com/brewmaster/shared/protocol/ErrorCode.java`

Acceptance criteria:

- Envelope co `requestId`, `type`, `authToken`, `payload`/`data`, `success`, `code`, `message`.
- Command list bao gom login, dashboard, order, menu, table, inventory, employee, report, CSV.
- Error code bao gom validation, auth, permission, order, inventory, CSV va server error.
- `shared` compile doc lap, khong phu thuoc client/server.

Dependencies:

- M01-T01.

#### Task M02-T02: Define role, permission and status enums

Type: `type:afk`

Goal:

- Tao enum chung cho authorization va trang thai domain.

Files to create/change:

- `shared/src/main/java/com/brewmaster/shared/enums/Role.java`
- `shared/src/main/java/com/brewmaster/shared/enums/Permission.java`
- `shared/src/main/java/com/brewmaster/shared/enums/OrderStatus.java`
- `shared/src/main/java/com/brewmaster/shared/enums/TableStatus.java`
- `shared/src/main/java/com/brewmaster/shared/enums/PaymentMethod.java`
- `shared/src/main/java/com/brewmaster/shared/enums/InventoryMovementType.java`

Acceptance criteria:

- Role co `ADMIN`, `MANAGER`, `STAFF`.
- Permission phu hop matrix trong `docs/03_User_Roles_And_Permissions.md`.
- Status enum khop schema trong `docs/09_ERD.md`.
- Khong duplicate string role/status trong client/server sau nay.

Dependencies:

- M02-T01.

#### Task M02-T03: Define core request/response DTOs

Type: `type:afk`

Goal:

- Tao DTO cho cac flow MVP: login, dashboard, POS order, CRUD management, CSV.

Files to create/change:

- `shared/src/main/java/com/brewmaster/shared/dto/request/LoginRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/CreateOrderRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/CheckoutRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/CsvImportRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/CsvExportRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/LoginResponse.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/DashboardSummaryResponse.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/OrderResponse.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/CsvExportResponse.java`

Acceptance criteria:

- DTO fields match protocol docs.
- DTOs are serializable by chosen protocol format.
- No DTO contains raw database connection or UI object.
- `mvn -pl shared test` passes.

Dependencies:

- M02-T02.

---

## Milestone 3: Database Schema And Seed Data

### Epic 3.1: PostgreSQL schema

#### Task M03-T01: Implement required tables in init SQL

Type: `type:afk`

Goal:

- Cap nhat database init script theo `docs/10_Database_Schema.md`.

Files to create/change:

- `database/init.sql`

Acceptance criteria:

- Co cac bang bat buoc: `users`, `employees`, `menu_items`, `cafe_tables`, `orders`, `order_items`, `ingredients`, `inventory_logs`, `audit_logs`.
- Co bang ho tro `menu_item_ingredients` neu implement inventory deduction theo recipe.
- Primary keys, foreign keys, unique constraints va not-null constraints duoc khai bao.
- `orders` ho tro one open order per table bang partial unique index hoac logic tuong duong.

Dependencies:

- M02-T02.

#### Task M03-T02: Add seed data for demo accounts and cafe catalog

Type: `type:afk`

Goal:

- Seed du lieu du de demo login, POS, dashboard, inventory va reports.

Files to create/change:

- `database/init.sql`

Acceptance criteria:

- Co users demo cho `admin`, `manager`, `staff` voi BCrypt hash.
- Co employees lien ket voi users demo.
- Co it nhat 8 cafe tables.
- Co it nhat 12 menu items va 6 ingredients.
- Co recipe rows trong `menu_item_ingredients` cho cac mon demo chinh.

Dependencies:

- M03-T01.

#### Task M03-T03: Add schema verification notes

Type: `type:afk`

Goal:

- Ghi lai cach verify schema bang Docker/PostgreSQL cho team.

Files to create/change:

- `docs/18_Schema_Verification.md`

Acceptance criteria:

- Co lenh khoi dong DB bang Docker Compose.
- Co lenh/huong dan liet ke tables.
- Co checklist seed data can thay.

Dependencies:

- M03-T02.

---

## Milestone 4: Docker Backend Environment

### Epic 4.1: Backend and database containers

#### Task M04-T01: Validate Docker Compose services

Type: `type:afk`

Goal:

- Dam bao `brewmaster-db` va `brewmaster-server` dung kien truc Docker backend only.

Files to create/change:

- `docker-compose.yml`
- `.env.example`

Acceptance criteria:

- DB service dung PostgreSQL Docker image.
- Server service phu thuoc DB healthcheck.
- Server expose TCP port `9000`.
- JavaFX client khong duoc dockerize.

Dependencies:

- M03-T01.

#### Task M04-T02: Prepare backend Dockerfile

Type: `type:afk`

Goal:

- Tao Dockerfile build/run server Java sau khi server module co main class.

Files to create/change:

- `docker/server.Dockerfile`
- `server-app/pom.xml`

Acceptance criteria:

- Dockerfile build duoc server artifact tu Maven.
- Runtime image co Java 21.
- Container doc env `SERVER_PORT`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `AES_SECRET`.
- Khong copy client JavaFX vao server image.

Dependencies:

- M01-T01.
- M04-T01.

#### Task M04-T03: Add logs volume convention

Type: `type:afk`

Goal:

- Chuan hoa thu muc logs de Logback ghi ra host.

Files to create/change:

- `docker-compose.yml`
- `logs/.gitkeep`
- `.gitignore`

Acceptance criteria:

- `./logs:/app/logs` duoc mount cho server.
- `.gitignore` bo qua log runtime nhung giu duoc thu muc.
- Tai lieu Docker trong `docs/15_Docker_Deployment.md` van dung.

Dependencies:

- M04-T01.

---

## Milestone 5: Server Socket Foundation

### Epic 5.1: TCP server and dispatcher

#### Task M05-T01: Add server bootstrap and config loader

Type: `type:afk`

Goal:

- Tao entry point server doc env config va san sang start TCP server.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/ServerMain.java`
- `server-app/src/main/java/com/brewmaster/server/config/ServerConfig.java`
- `server-app/src/main/java/com/brewmaster/server/config/DatabaseConfig.java`

Acceptance criteria:

- Server doc `SERVER_PORT`, DB config va AES secret tu env.
- Config validate missing required env with safe error.
- Chua ket noi JavaFX hoac REST.

Dependencies:

- M04-T02.

#### Task M05-T02: Implement TCP accept loop with ThreadPool

Type: `type:afk`

Goal:

- Tao TCP server foundation dung `ServerSocket` va `ExecutorService`.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/TcpServer.java`
- `server-app/src/main/java/com/brewmaster/server/socket/ClientHandler.java`

Acceptance criteria:

- Server listen tren configured port.
- Moi accepted socket duoc submit vao ExecutorService.
- Socket timeout/close duoc xu ly sach.
- Server shutdown graceful khi process stop.

Dependencies:

- M05-T01.

#### Task M05-T03: Add request dispatcher and PING command

Type: `type:afk`

Goal:

- Tao dispatcher command dau tien de verify protocol end-to-end.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `shared/src/main/java/com/brewmaster/shared/protocol/CommandType.java`

Acceptance criteria:

- `PING` request tra `PONG` response.
- Unknown command tra structured error.
- Response include `requestId`.

Dependencies:

- M02-T01.
- M05-T02.

---

## Milestone 6: Authentication And Authorization

### Epic 6.1: Login and permissions

#### Task M06-T01: Implement password hashing service

Type: `type:afk`

Goal:

- Tao service verify BCrypt password va helper hash cho seed/admin reset sau nay.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/security/PasswordHasher.java`
- `server-app/src/test/java/com/brewmaster/server/security/PasswordHasherTest.java`
- `server-app/pom.xml`

Acceptance criteria:

- Verify dung raw password voi BCrypt hash.
- Password raw khong duoc log.
- Unit test pass.

Dependencies:

- M01-T01.
- M03-T02.

#### Task M06-T02: Implement session registry

Type: `type:afk`

Goal:

- Quan ly in-memory auth token cho socket requests sau login.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/SessionRegistry.java`
- `server-app/src/main/java/com/brewmaster/server/model/UserSession.java`

Acceptance criteria:

- Tao token cho login success.
- Resolve token thanh user session.
- Logout/remove token hoat dong.
- Token khong duoc log.

Dependencies:

- M02-T02.

#### Task M06-T03: Implement AuthService and PermissionService

Type: `type:afk`

Goal:

- Hoan thanh login BCrypt va role-based permission check tren server.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/AuthService.java`
- `server-app/src/main/java/com/brewmaster/server/service/PermissionService.java`
- `server-app/src/main/java/com/brewmaster/server/dao/UserDao.java`
- `server-app/src/test/java/com/brewmaster/server/service/AuthServiceTest.java`

Acceptance criteria:

- Login dung tra token, role, permissions.
- Login sai tra `AUTH_INVALID_CREDENTIALS`.
- Locked/inactive user khong login duoc.
- Staff bi deny command admin-side.

Dependencies:

- M06-T01.
- M06-T02.
- M07-T01.

---

## Milestone 7: DAO Layer

### Epic 7.1: JDBC persistence foundation

#### Task M07-T01: Add database connection and transaction manager

Type: `type:afk`

Goal:

- Tao JDBC connection provider va transaction manager dung cho service layer.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/config/DatabaseConfig.java`
- `server-app/src/main/java/com/brewmaster/server/transaction/TransactionManager.java`
- `server-app/src/test/java/com/brewmaster/server/transaction/TransactionManagerTest.java`

Acceptance criteria:

- Tao connection den PostgreSQL tu env config.
- Transaction helper commit khi success va rollback khi exception.
- Connection duoc close dung cach.

Dependencies:

- M03-T01.
- M04-T01.

#### Task M07-T02: Implement user and employee DAOs

Type: `type:afk`

Goal:

- Cung cap persistence cho auth va employee management.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/dao/UserDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/EmployeeDao.java`
- `server-app/src/main/java/com/brewmaster/server/model/User.java`
- `server-app/src/main/java/com/brewmaster/server/model/Employee.java`

Acceptance criteria:

- `findByUsername`, `findById`, create/update user hoat dong.
- Employee CRUD methods map dung encrypted phone/email fields.
- DAO khong chua permission logic.

Dependencies:

- M07-T01.

#### Task M07-T03: Implement menu, table and inventory DAOs

Type: `type:afk`

Goal:

- Tao DAO cho cac resource quan ly va POS read.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/dao/MenuItemDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/CafeTableDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/IngredientDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/InventoryLogDao.java`
- `server-app/src/main/java/com/brewmaster/server/model/MenuItem.java`
- `server-app/src/main/java/com/brewmaster/server/model/CafeTable.java`
- `server-app/src/main/java/com/brewmaster/server/model/Ingredient.java`
- `server-app/src/main/java/com/brewmaster/server/model/InventoryLog.java`

Acceptance criteria:

- CRUD/read/filter methods cho menu, table, inventory hoat dong.
- Low-stock query duoc support.
- Inventory update nhan connection tu transaction.

Dependencies:

- M07-T01.

#### Task M07-T04: Implement order and audit DAOs

Type: `type:afk`

Goal:

- Tao persistence cho order transaction, checkout va audit trail.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/dao/OrderDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/OrderItemDao.java`
- `server-app/src/main/java/com/brewmaster/server/dao/AuditLogDao.java`
- `server-app/src/main/java/com/brewmaster/server/model/Order.java`
- `server-app/src/main/java/com/brewmaster/server/model/OrderItem.java`
- `server-app/src/main/java/com/brewmaster/server/model/AuditLog.java`

Acceptance criteria:

- Tao order/open order query/order item insert hoat dong.
- Checkout update status/payment fields duoc support.
- Audit log insert khong throw lam hong response neu audit fail duoc handle ro.

Dependencies:

- M07-T01.
- M07-T03.

---

## Milestone 8: Service Layer

### Epic 8.1: Business logic services

#### Task M08-T01: Implement menu, table and inventory services

Type: `type:afk`

Goal:

- Dua validate, permission check va business rules len service layer.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/MenuService.java`
- `server-app/src/main/java/com/brewmaster/server/service/TableService.java`
- `server-app/src/main/java/com/brewmaster/server/service/InventoryService.java`

Acceptance criteria:

- Service validate required fields, price, quantity, status.
- Service call PermissionService truoc action manage.
- DAO chi duoc goi tu service, khong tu socket directly.

Dependencies:

- M06-T03.
- M07-T03.

#### Task M08-T02: Implement order create service transaction

Type: `type:afk`

Goal:

- Tao flow order create transaction dung docs.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/OrderService.java`
- `server-app/src/main/java/com/brewmaster/server/service/AuditService.java`

Acceptance criteria:

- Khong tao order cho table dang occupied/open.
- Insert order + items + update table trong mot transaction.
- Rollback neu bat ky buoc nao fail.

Dependencies:

- M08-T01.
- M07-T04.

#### Task M08-T03: Implement checkout/payment transaction

Type: `type:afk`

Goal:

- Hoan thanh checkout, inventory deduction va payment update.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/OrderService.java`
- `server-app/src/main/java/com/brewmaster/server/service/InventoryService.java`
- `server-app/src/main/java/com/brewmaster/server/service/AuditService.java`

Acceptance criteria:

- Checkout order OPEN thanh PAID.
- Payment method hop le moi duoc chap nhan.
- Inventory deduction theo recipe va ghi `inventory_logs`.
- Insufficient inventory rollback toan bo transaction.

Dependencies:

- M08-T02.

#### Task M08-T04: Implement dashboard and report services

Type: `type:afk`

Goal:

- Tao read services cho dashboard va reports.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/DashboardService.java`
- `server-app/src/main/java/com/brewmaster/server/service/ReportService.java`
- `server-app/src/main/java/com/brewmaster/server/dao/ReportDao.java`

Acceptance criteria:

- Dashboard summary co revenue, order count, occupied table count, low-stock, top items.
- Reports support date range.
- Staff permission limited duoc xu ly tai service.

Dependencies:

- M08-T03.

---

## Milestone 9: JavaFX App Shell And Navigation

### Epic 9.1: Desktop shell

#### Task M09-T01: Create JavaFX application entry and theme resources

Type: `type:afk`

Goal:

- Tao JavaFX app native co shell co the hien thi views sau nay.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/App.java`
- `client-app/src/main/resources/styles/light.css`
- `client-app/src/main/resources/styles/dark.css`
- `client-app/pom.xml`

Acceptance criteria:

- JavaFX app launch duoc native host.
- Light/dark stylesheet co token mau co ban.
- Chua ket noi database.

Dependencies:

- M01-T01.
- M02-T02.

#### Task M09-T02: Add router, sidebar and session model

Type: `type:afk`

Goal:

- Tao navigation shell co sidebar theo permission.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/SidebarController.java`
- `client-app/src/main/java/com/brewmaster/client/session/ClientSession.java`
- `client-app/src/main/java/com/brewmaster/client/theme/ThemeManager.java`

Acceptance criteria:

- Sidebar render menu theo role/permission tu ClientSession.
- Router co route placeholder cho Dashboard, POS, Menu, Tables, Inventory, Employees, Reports.
- Staff khong thay Employee management route.

Dependencies:

- M09-T01.

#### Task M09-T03: Add socket client and background request executor

Type: `type:afk`

Goal:

- Client co network utility de gui request socket ma khong freeze UI.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/network/SocketClient.java`
- `client-app/src/main/java/com/brewmaster/client/network/RequestExecutor.java`
- `client-app/src/main/java/com/brewmaster/client/config/ClientConfig.java`

Acceptance criteria:

- SocketClient connect den host/port config.
- RequestExecutor chay socket request ngoai JavaFX Application Thread.
- UI update path co co che quay lai JavaFX thread.

Dependencies:

- M05-T03.
- M09-T01.

---

## Milestone 10: Login UI

### Epic 10.1: End-to-end login

#### Task M10-T01: Build login screen and view model

Type: `type:afk`

Goal:

- Tao UI login theo POS product style.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/login/LoginController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/login/LoginViewModel.java`
- `client-app/src/main/resources/styles/light.css`
- `client-app/src/main/resources/styles/dark.css`

Acceptance criteria:

- Co username/password inputs va login button.
- Validate empty inputs client-side.
- Error message hien than thien.

Dependencies:

- M09-T02.

#### Task M10-T02: Wire login UI to AuthService through socket

Type: `type:afk`

Goal:

- Hoan thanh login tu JavaFX client den Docker server.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/login/LoginController.java`
- `client-app/src/main/java/com/brewmaster/client/session/ClientSession.java`
- `client-app/src/main/java/com/brewmaster/client/network/SocketClient.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`

Acceptance criteria:

- Login success luu token/user/permissions vao ClientSession.
- Login failure hien message khong crash UI.
- Sau login dieu huong vao app shell.
- Staff/Admin sidebar khac nhau theo permission.

Dependencies:

- M06-T03.
- M09-T03.
- M10-T01.

---

## Milestone 11: Dashboard UI

### Epic 11.1: Management overview

#### Task M11-T01: Add dashboard summary command

Type: `type:afk`

Goal:

- Expose dashboard summary qua socket.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `server-app/src/main/java/com/brewmaster/server/service/DashboardService.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/DashboardSummaryResponse.java`

Acceptance criteria:

- Authenticated user co permission nhan duoc dashboard summary.
- Response co revenue, order count, occupied tables, low-stock, top items.
- Permission denied response dung format.

Dependencies:

- M08-T04.
- M10-T02.

#### Task M11-T02: Build dashboard screen

Type: `type:afk`

Goal:

- Tao dashboard UI doc du lieu tu server.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/dashboard/DashboardController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/dashboard/DashboardViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`

Acceptance criteria:

- KPI cards hien revenue, orders, table status.
- Low-stock alert hien ro.
- Dashboard refresh duoc sau checkout.

Dependencies:

- M11-T01.

---

## Milestone 12: POS Order Screen

### Epic 12.1: Core cafe POS flow

#### Task M12-T01: Build POS table and menu loading flow

Type: `type:afk`

Goal:

- POS screen load tables va menu tu server.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/pos/PosController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/pos/PosViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/ui/pos/TableGridController.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`

Acceptance criteria:

- Hien table grid voi status.
- Hien menu item grid va category/search.
- Out-of-stock item disable/hien badge.

Dependencies:

- M08-T01.
- M10-T02.

#### Task M12-T02: Implement POS cart and create order

Type: `type:afk`

Goal:

- Cho Staff chon ban, them mon vao cart va tao order.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/pos/OrderCartController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/pos/PosViewModel.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`

Acceptance criteria:

- Cart tang/giam quantity va note.
- Khong tao order rong.
- Create order thanh cong update table occupied.
- Table occupied bi chan neu tao order moi.

Dependencies:

- M08-T02.
- M12-T01.

#### Task M12-T03: Implement checkout from POS

Type: `type:afk`

Goal:

- Hoan thanh flow payment, inventory deduction va receipt summary.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/pos/OrderCartController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/pos/PosController.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`

Acceptance criteria:

- Checkout button goi `ORDER_CHECKOUT`.
- Payment method cash/card/transfer duoc chon.
- Success response clear cart va table ve available.
- Inventory not enough hien error va khong dong order.

Dependencies:

- M08-T03.
- M12-T02.

---

## Milestone 13: Menu Management CRUD

### Epic 13.1: Admin/manager menu operations

#### Task M13-T01: Add menu management commands

Type: `type:afk`

Goal:

- Server ho tro CRUD/search/filter menu item cho Admin/Manager.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `server-app/src/main/java/com/brewmaster/server/service/MenuService.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/MenuItemRequest.java`

Acceptance criteria:

- List/create/update/disable menu item qua socket.
- Staff bi deny management commands.
- Validate price >= 0 va required name/category.

Dependencies:

- M08-T01.

#### Task M13-T02: Build menu management UI

Type: `type:afk`

Goal:

- Tao screen CRUD menu item.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/menu/MenuController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/menu/MenuViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`

Acceptance criteria:

- Admin/Manager thay Menu screen.
- Co table/list, search, category/status filter.
- Create/update/disable refresh list.
- Staff khong thay route hoac bi denied neu call.

Dependencies:

- M13-T01.
- M09-T02.

---

## Milestone 14: Table Management CRUD

### Epic 14.1: Cafe table operations

#### Task M14-T01: Add table management commands

Type: `type:afk`

Goal:

- Server ho tro CRUD/update status cho cafe tables.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `server-app/src/main/java/com/brewmaster/server/service/TableService.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/TableRequest.java`

Acceptance criteria:

- List/create/update table qua socket.
- Validate table code unique va seat count > 0.
- Khong cho xoa hard table co order history.

Dependencies:

- M08-T01.

#### Task M14-T02: Build table management UI

Type: `type:afk`

Goal:

- Tao screen quan ly table grid va status.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/tables/TableController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/tables/TableViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`

Acceptance criteria:

- Hien table grid voi status.
- Admin/Manager add/update table duoc.
- Filter theo status hoat dong.
- POS table grid thay doi sau update.

Dependencies:

- M14-T01.
- M12-T01.

---

## Milestone 15: Inventory Management CRUD

### Epic 15.1: Stock control

#### Task M15-T01: Add inventory management commands

Type: `type:afk`

Goal:

- Server ho tro inventory list, low-stock va stock adjustment.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `server-app/src/main/java/com/brewmaster/server/service/InventoryService.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/InventoryAdjustRequest.java`

Acceptance criteria:

- List inventory va filter low-stock.
- Adjust stock tao inventory log.
- Staff view-only hoac denied manage action.

Dependencies:

- M08-T01.
- M08-T03.

#### Task M15-T02: Build inventory UI

Type: `type:afk`

Goal:

- Tao screen inventory co warning sap het hang.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/inventory/InventoryController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/inventory/InventoryViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`

Acceptance criteria:

- Hien quantity, unit, low-stock threshold.
- Low-stock row co visual warning.
- Admin/Manager adjust stock duoc.
- Dashboard low-stock dong bo voi inventory.

Dependencies:

- M15-T01.
- M11-T02.

---

## Milestone 16: Employee Management CRUD

### Epic 16.1: Staff accounts and encrypted profile data

#### Task M16-T01: Add AES encryption service

Type: `type:afk`

Goal:

- Ho tro encrypt/decrypt phone/email bang AES-GCM.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/security/AesEncryptionService.java`
- `server-app/src/test/java/com/brewmaster/server/security/AesEncryptionServiceTest.java`

Acceptance criteria:

- Encrypt/decrypt round trip pass.
- Moi encryption co IV rieng.
- AES key doc tu env, khong hard-code.

Dependencies:

- M05-T01.

#### Task M16-T02: Add employee management service and commands

Type: `type:afk`

Goal:

- Server ho tro CRUD employee/user, role assignment va lock account.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/EmployeeService.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/EmployeeRequest.java`

Acceptance criteria:

- Admin create/update employee account duoc.
- Phone/email ma hoa truoc khi luu DB.
- Staff va Manager bi deny neu khong co permission.

Dependencies:

- M06-T03.
- M07-T02.
- M16-T01.

#### Task M16-T03: Build employee management UI

Type: `type:afk`

Goal:

- Tao Admin screen quan ly employee/user.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/employees/EmployeeController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/employees/EmployeeViewModel.java`
- `client-app/src/main/java/com/brewmaster/client/navigation/Router.java`

Acceptance criteria:

- Admin thay employee list, role, status.
- Create/update/lock account hoat dong.
- Staff khong thay route.

Dependencies:

- M16-T02.
- M09-T02.

---

## Milestone 17: CSV Import/Export

### Epic 17.1: File exchange

#### Task M17-T01: Implement CSV export service

Type: `type:afk`

Goal:

- Export menu, inventory va reports thanh CSV text.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/CsvService.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/CsvExportResponse.java`

Acceptance criteria:

- Export co stable headers.
- Permission check theo module.
- CSV response khong chua du lieu nhay cam neu user khong co quyen.

Dependencies:

- M13-T01.
- M15-T01.
- M08-T04.

#### Task M17-T02: Implement CSV import service

Type: `type:afk`

Goal:

- Import menu va inventory CSV voi validation row-level.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/service/CsvService.java`
- `shared/src/main/java/com/brewmaster/shared/dto/request/CsvImportRequest.java`
- `shared/src/main/java/com/brewmaster/shared/dto/response/CsvImportResponse.java`

Acceptance criteria:

- Valid CSV import duoc.
- Invalid CSV tra error summary theo row.
- Import inventory tao inventory log khi thay doi stock.
- Audit log duoc ghi.

Dependencies:

- M17-T01.

#### Task M17-T03: Add CSV buttons to UI screens

Type: `type:afk`

Goal:

- Ket noi import/export CSV vao Menu, Inventory va Reports UI.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/ui/menu/MenuController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/inventory/InventoryController.java`
- `client-app/src/main/java/com/brewmaster/client/ui/reports/ReportController.java`

Acceptance criteria:

- Export luu file tren host.
- Import doc file va gui content len server.
- Loi CSV hien than thien.

Dependencies:

- M17-T02.
- M13-T02.
- M15-T02.

---

## Milestone 18: Logging And Error Handling

### Epic 18.1: Operational quality

#### Task M18-T01: Configure Logback

Type: `type:afk`

Goal:

- Chuan hoa technical logging cho server.

Files to create/change:

- `server-app/src/main/resources/logback.xml`
- `server-app/src/main/java/com/brewmaster/server/logging/RequestLogger.java`

Acceptance criteria:

- Logs ghi console va `/app/logs`.
- Log co timestamp, thread, level, requestId, command.
- Khong log password, token, AES key.

Dependencies:

- M04-T03.
- M05-T03.

#### Task M18-T02: Add exception hierarchy and response mapping

Type: `type:afk`

Goal:

- Bien exception server thanh response an toan, nhat quan.

Files to create/change:

- `server-app/src/main/java/com/brewmaster/server/exception/BusinessException.java`
- `server-app/src/main/java/com/brewmaster/server/exception/ValidationException.java`
- `server-app/src/main/java/com/brewmaster/server/exception/PermissionDeniedException.java`
- `server-app/src/main/java/com/brewmaster/server/socket/ClientHandler.java`
- `server-app/src/main/java/com/brewmaster/server/socket/RequestDispatcher.java`

Acceptance criteria:

- Validation/business/permission errors tra code dung.
- Unexpected errors tra `SERVER_ERROR`.
- Client khong nhan stack trace.

Dependencies:

- M05-T03.
- M06-T03.

#### Task M18-T03: Add client-side error presentation utilities

Type: `type:afk`

Goal:

- UI hien loi network/server/validation nhat quan.

Files to create/change:

- `client-app/src/main/java/com/brewmaster/client/util/AlertUtils.java`
- `client-app/src/main/java/com/brewmaster/client/util/FxThreadUtils.java`
- Existing controllers using server requests.

Acceptance criteria:

- Network error hien dialog de hieu.
- Permission denied hien message than thien.
- Long-running error khong freeze UI.

Dependencies:

- M09-T03.
- M18-T02.

---

## Milestone 19: Final Code Review

### Epic 19.1: Quality gate before submission

#### Task M19-T01: Architecture compliance review

Type: `type:hitl`

Goal:

- Review code de dam bao implementation khong pha constraints da approved.

Files to create/change:

- `docs/19_Code_Review_Findings.md`
- All source modules as review targets.

Acceptance criteria:

- Xac nhan client khong co JDBC/PostgreSQL dependency.
- Xac nhan SQL chi nam trong DAO.
- Xac nhan business rules nam trong Service.
- Xac nhan server socket dung ExecutorService.

Dependencies:

- M12-T03.
- M13-T02.
- M14-T02.
- M15-T02.
- M16-T03.
- M17-T03.
- M18-T03.

#### Task M19-T02: Security and data consistency review

Type: `type:hitl`

Goal:

- Review cac diem high-risk: password, AES, transaction, permission, logging.

Files to create/change:

- `docs/19_Code_Review_Findings.md`
- Security, service, DAO, logging files.

Acceptance criteria:

- Password khong plain text.
- Phone/email encrypted at rest.
- Staff khong bypass permission bang crafted request.
- Create order/checkout rollback dung khi loi.
- Logs khong chua secret.

Dependencies:

- M19-T01.

#### Task M19-T03: Full demo dry run and bug triage

Type: `type:hitl`

Goal:

- Chay full demo theo `docs/08_Demo_Script.md` va ghi loi can sua.

Files to create/change:

- `docs/20_Demo_Dry_Run.md`
- Bugfix files discovered during dry run.

Acceptance criteria:

- Staff login -> POS -> create order -> checkout thanh cong.
- Dashboard va inventory cap nhat sau checkout.
- Admin login -> CRUD menu/table/inventory/employee chay.
- CSV export/import chay voi file demo.

Dependencies:

- M19-T02.

---

## Milestone 20: README/report/slide

### Epic 20.1: Submission package

#### Task M20-T01: Write project README

Type: `type:afk`

Goal:

- Tao README huong dan setup, run backend Docker va JavaFX client.

Files to create/change:

- `README.md`

Acceptance criteria:

- Co prerequisites: Java 21, Maven, Docker.
- Co command run Docker backend.
- Co command run JavaFX client.
- Co demo accounts va note local-only.
- Co architecture summary ngan.

Dependencies:

- M19-T03.

#### Task M20-T02: Prepare final technical report

Type: `type:afk`

Goal:

- Tong hop product, architecture, database, security, testing va screenshots cho nop bai.

Files to create/change:

- `reports/BrewMaster_Final_Report.md`
- `reports/assets/`

Acceptance criteria:

- Report noi ro dap ung assignment requirements.
- Co ERD, architecture diagram, package structure.
- Co screenshot cac man hinh chinh.
- Co phan limitation/future work.

Dependencies:

- M20-T01.

#### Task M20-T03: Prepare presentation slide deck outline

Type: `type:afk`

Goal:

- Tao outline slide cho buoi demo/thuyet trinh.

Files to create/change:

- `reports/BrewMaster_Presentation_Outline.md`

Acceptance criteria:

- Co flow thuyet trinh 7-10 phut.
- Co slide order: problem, product vision, architecture, database, demo flow, security, conclusion.
- Co speaker notes ngan cho tung slide.

Dependencies:

- M20-T02.

## 4. Parallelization Notes

Safe to parallelize after foundation:

- M13 Menu UI, M14 Table UI, M15 Inventory UI sau khi corresponding server commands ready.
- M18 logging/error utilities co the lam song song voi feature screens sau khi socket foundation co.
- M20 docs co the draft truoc, nhung final screenshots phu thuoc M19.

Must be sequential:

- M01 -> M02 -> M05 for protocol/socket.
- M03 -> M07 -> M08 for database/service.
- M06 before protected commands.
- M12 before final demo review.

Needs review:

- M19-T01, M19-T02, M19-T03 are `type:hitl` because can require human judgment and demo validation.

## 5. Definition Of Done

Mot task chi duoc xem la done khi:

- Acceptance criteria pass.
- Build/test lien quan pass.
- Khong pha constraints kien truc.
- Khong them cong nghe bi cam.
- Neu task co UI, thao tac manual duoc verify.
- Neu task co security/data flow, loi failure path duoc verify.
