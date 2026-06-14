# Package Structure

## 1. Muc tieu

Du an dung Maven multi-module de tach client, server va shared contracts. Cau truc phai ro rang de dap ung assignment va tranh viec viet tat ca logic vao mot file.

## 2. Maven Modules

```text
Brewmaster/
  pom.xml
  shared/
    pom.xml
    src/main/java/com/brewmaster/shared/...
  client-app/
    pom.xml
    src/main/java/com/brewmaster/client/...
    src/main/resources/...
  server-app/
    pom.xml
    src/main/java/com/brewmaster/server/...
    src/main/resources/...
  database/
    init.sql
  docker/
    server.Dockerfile
  docs/
```

## 3. Dependency Direction

```mermaid
flowchart TD
    Shared["shared"] --> Client["client-app"]
    Shared --> Server["server-app"]
    Server --> Database["PostgreSQL via JDBC"]
    Client -->|"TCP Socket only"| Server
```

Rules:

- `client-app` depends on `shared`.
- `server-app` depends on `shared`.
- `shared` depends on no app module.
- `client-app` must not depend on PostgreSQL JDBC.
- `client-app` must not import server DAO/service packages.
- `server-app` must not import JavaFX.

## 4. Shared Package

```text
com.brewmaster.shared
  dto/
    request/
      LoginRequest
      CreateOrderRequest
      CheckoutRequest
      CsvImportRequest
      CsvExportRequest
    response/
      ApiResponse
      LoginResponse
      DashboardSummaryResponse
      OrderResponse
      CsvExportResponse
  enums/
    Role
    Permission
    OrderStatus
    TableStatus
    PaymentMethod
    InventoryMovementType
  protocol/
    RequestEnvelope
    ResponseEnvelope
    CommandType
    ErrorCode
  util/
    MoneyUtils
```

Shared contains contracts, not business implementation.

## 5. Client Package

```text
com.brewmaster.client
  App
  config/
    ClientConfig
  navigation/
    Router
    SidebarController
  network/
    SocketClient
    RequestExecutor
  session/
    ClientSession
  ui/
    login/
      LoginController
      LoginViewModel
    dashboard/
      DashboardController
      DashboardViewModel
    pos/
      PosController
      PosViewModel
      TableGridController
      OrderCartController
    menu/
      MenuController
      MenuViewModel
    tables/
      TableController
      TableViewModel
    inventory/
      InventoryController
      InventoryViewModel
    employees/
      EmployeeController
      EmployeeViewModel
    reports/
      ReportController
      ReportViewModel
  theme/
    ThemeManager
  util/
    AlertUtils
    FxThreadUtils
```

Client responsibilities:

- UI rendering.
- Request DTO creation.
- Calling `SocketClient`.
- Showing errors.
- JavaFX threading discipline.

Client must not:

- Open JDBC connection.
- Run SQL.
- Calculate trusted totals for checkout. It may show preview totals, but server recalculates.

## 6. Server Package

```text
com.brewmaster.server
  ServerMain
  config/
    ServerConfig
    DatabaseConfig
  socket/
    TcpServer
    ClientHandler
    RequestDispatcher
    SessionRegistry
  service/
    AuthService
    PermissionService
    DashboardService
    OrderService
    MenuService
    TableService
    InventoryService
    EmployeeService
    ReportService
    CsvService
    AuditService
  dao/
    UserDao
    EmployeeDao
    MenuItemDao
    CafeTableDao
    OrderDao
    OrderItemDao
    IngredientDao
    InventoryLogDao
    AuditLogDao
  model/
    User
    Employee
    MenuItem
    CafeTable
    Order
    OrderItem
    Ingredient
    InventoryLog
    AuditLog
  security/
    PasswordHasher
    AesEncryptionService
  transaction/
    TransactionManager
  logging/
    RequestLogger
  exception/
    BusinessException
    ValidationException
    PermissionDeniedException
```

## 7. Layering Rules

Allowed:

- Socket -> Service
- Service -> DAO
- DAO -> JDBC
- Service -> Security/Csv/Audit helpers

Not allowed:

- Socket -> DAO directly.
- DAO -> Service.
- DAO -> Socket.
- Client -> DAO.
- Client -> Database.
- Shared -> Server/Client.

## 8. Resource Structure

```text
client-app/src/main/resources/
  styles/
    light.css
    dark.css
  images/
  fxml/ or views/

server-app/src/main/resources/
  logback.xml
```

If using programmatic JavaFX layout instead of FXML, `fxml/` can be omitted.

## 9. Test Structure For Later Implementation

```text
shared/src/test/java/...
server-app/src/test/java/com/brewmaster/server/service/...
server-app/src/test/java/com/brewmaster/server/dao/...
client-app/src/test/java/com/brewmaster/client/viewmodel/...
```

Test priority:

- Service tests for order/checkout/inventory.
- DAO integration tests if PostgreSQL test database is available.
- Protocol serialization/deserialization tests.
- Permission tests.

## 10. Nguon Chinh Thuc

- Maven multi-module reactor: https://maven.apache.org/guides/mini/guide-multiple-modules.html
- JavaFX threading via Platform: https://openjfx.io/javadoc/17/javafx.graphics/javafx/application/Platform.html
