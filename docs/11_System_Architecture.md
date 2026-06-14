# System Architecture

## 1. Muc tieu

Kien truc BrewMaster phai dap ung assignment Java Desktop va tao nen san pham POS cafe co luong nghiep vu that: login, chon ban, tao order, checkout, cap nhat inventory, dashboard/reports.

## 2. Architecture Constraints

- JavaFX client never connects directly to database.
- Client communicates only with server through TCP Socket.
- Server handles all business logic.
- Server uses ExecutorService ThreadPool.
- Server uses DAO + Service Layer.
- PostgreSQL runs in Docker.
- Backend server runs in Docker.
- JavaFX client runs natively on host machine.
- Khong dung Spring Boot, REST API, web frontend, Supabase, Redis, Kubernetes, microservices.

## 3. High-Level Architecture

```mermaid
flowchart LR
    Client["JavaFX Client<br/>Native host"] -->|"TCP Socket<br/>DTO Request/Response"| Server["BrewMaster Server<br/>Docker container"]
    Server --> Service["Service Layer<br/>Business rules"]
    Service --> DAO["JDBC DAO Layer"]
    DAO --> DB[("PostgreSQL<br/>Docker container")]
    Server --> Logs["Logback<br/>/app/logs"]
```

## 4. Runtime View

```mermaid
sequenceDiagram
    participant UI as JavaFX UI
    participant Net as SocketClient
    participant S as ServerSocket
    participant H as ClientHandler
    participant Auth as Service Layer
    participant DAO as DAO
    participant DB as PostgreSQL

    UI->>Net: send Request DTO
    Net->>S: TCP connect/send
    S->>H: accept socket, submit to ThreadPool
    H->>Auth: dispatch command
    Auth->>DAO: execute business query/update
    DAO->>DB: JDBC
    DB-->>DAO: result
    DAO-->>Auth: entity/data
    Auth-->>H: Response DTO
    H-->>Net: write response
    Net-->>UI: update JavaFX model
```

## 5. Logical Layers

### Client App

Responsibilities:

- Render JavaFX screens.
- Collect user input.
- Basic client-side validation for UX.
- Send DTO request to server.
- Display response, validation errors and business errors.
- Never import JDBC driver.
- Never read/write PostgreSQL.

Important rule:

- Network calls must not block JavaFX Application Thread. Long-running socket requests should run in background worker/task, then UI update returns to JavaFX thread.

### Shared Module

Responsibilities:

- Request DTOs.
- Response DTOs.
- Enums: roles, permissions, order status, table status.
- Common validation constants.
- Error code definitions.

Shared module must not contain DAO or database connection logic.

### Server App

Responsibilities:

- Start TCP server.
- Accept socket clients.
- Submit each client/request to ExecutorService ThreadPool.
- Deserialize/parse request DTO.
- Dispatch command to service.
- Return response DTO.
- Log requests, errors and audit-worthy events.

### Service Layer

Responsibilities:

- Authentication and authorization.
- Role-based permission checks.
- Transaction orchestration.
- Order total calculation.
- Inventory deduction after payment.
- CSV import/export rules.
- AES encrypt/decrypt employee phone/email.
- Error mapping from technical exceptions to user-safe response messages.

### DAO Layer

Responsibilities:

- SQL queries and updates.
- Row mapping.
- JDBC transaction participation through provided connection.
- No UI logic.
- No socket logic.
- No business decision beyond persistence.

### Database

Responsibilities:

- Persist relational data.
- Enforce primary key, foreign key, unique, not-null and check constraints.
- Support transactions for create order and checkout/payment flows.

## 6. Threading Model

### Server

- Main thread starts `ServerSocket`.
- Accept loop waits for clients.
- Accepted socket is handed to ExecutorService.
- Handler validates request and calls service.
- Service opens transaction when needed.
- Handler closes socket/session cleanly.

ThreadPool notes:

- Use bounded fixed-size pool for university project predictability.
- Set socket read timeout to avoid stuck clients.
- Log request id, command and user id where available.

### Client

- JavaFX Application Thread handles UI rendering.
- Background worker handles socket request.
- UI update is scheduled back onto JavaFX thread.
- Do not perform blocking socket or file CSV import on UI thread.

## 7. Core Technical Flows

### Login With BCrypt

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    participant A as AuthService
    participant U as UserDao
    participant DB as PostgreSQL

    C->>S: LOGIN(username, password)
    S->>A: login
    A->>U: findByUsername
    U->>DB: SELECT user
    DB-->>U: user + password_hash
    U-->>A: user
    A->>A: BCrypt verify
    A->>A: build permissions
    A-->>S: LoginResponse
    S-->>C: success/failure
```

### Create Order Transaction

```mermaid
sequenceDiagram
    participant C as Client
    participant O as OrderService
    participant D as DAO
    participant DB as PostgreSQL

    C->>O: CreateOrderRequest
    O->>O: permission check
    O->>DB: begin transaction
    O->>D: check table availability
    O->>D: insert order OPEN
    O->>D: insert order items
    O->>D: update table OCCUPIED
    O->>D: insert audit log
    O->>DB: commit or rollback
```

### Checkout Transaction

```mermaid
sequenceDiagram
    participant C as Client
    participant O as OrderService
    participant I as InventoryService
    participant D as DAO
    participant DB as PostgreSQL

    C->>O: CheckoutRequest
    O->>O: permission check
    O->>DB: begin transaction
    O->>D: load order + items
    O->>O: calculate total
    O->>I: deduct ingredients
    I->>D: update ingredients
    I->>D: insert inventory logs
    O->>D: mark order PAID
    O->>D: update table AVAILABLE
    O->>D: insert audit log
    O->>DB: commit or rollback
```

### Dashboard Statistics Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant D as DashboardService
    participant DAO as DAO
    participant DB as PostgreSQL

    C->>D: DashboardSummaryRequest(date)
    D->>D: permission check
    D->>DAO: revenue/order/table/inventory queries
    DAO->>DB: SELECT aggregates
    DB-->>DAO: totals, counts, low-stock rows
    DAO-->>D: summary data
    D-->>C: DashboardSummaryResponse
```

Dashboard summary is read-only. It must not recalculate or mutate order/payment data. Source of truth is paid orders, table statuses, order item snapshots and ingredient quantities.

## 8. Error Handling

Response DTO should include:

- `success`
- `code`
- `message`
- `data`
- `requestId`

Error code groups:

- `AUTH_INVALID_CREDENTIALS`
- `AUTH_PERMISSION_DENIED`
- `VALIDATION_ERROR`
- `ORDER_TABLE_OCCUPIED`
- `ORDER_EMPTY`
- `INVENTORY_NOT_ENOUGH`
- `CSV_INVALID_FORMAT`
- `SERVER_ERROR`

Client shows friendly message. Server logs technical details.

## 9. Architecture Boundaries

Always:

- Put business rules in Service.
- Put SQL in DAO.
- Use DTO request/response across socket.
- Run server with ExecutorService.
- Use PostgreSQL transaction for create order and checkout.
- Hash passwords with BCrypt.
- Encrypt employee phone/email with AES before database write.

Never:

- Let JavaFX client connect to PostgreSQL.
- Put SQL in JavaFX controller.
- Put payment/inventory business rules in DAO.
- Log raw passwords or AES keys.
- Add REST API or Spring Boot.

Ask first:

- Adding new external dependencies.
- Adding tables beyond documented schema.
- Changing socket protocol format.
- Dockerizing JavaFX client.

## 10. Nguon Chinh Thuc

- Java `Socket`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/Socket.html
- Java `ServerSocket`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/ServerSocket.html
- Java `Executors`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Executors.html
- JavaFX `Platform.runLater`: https://openjfx.io/javadoc/17/javafx.graphics/javafx/application/Platform.html
- JavaFX `Task`: https://openjfx.io/javadoc/17/javafx.graphics/javafx/concurrent/Task.html
- JavaFX `Service`: https://openjfx.io/javadoc/18/javafx.graphics/javafx/concurrent/Service.html
- JDBC `Connection`: https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Connection.html
- PostgreSQL transactions: https://www.postgresql.org/docs/current/tutorial-transactions.html
