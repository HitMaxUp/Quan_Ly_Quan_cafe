# Socket Protocol

## 1. Muc tieu

Socket protocol dinh nghia cach JavaFX client noi chuyen voi backend server qua TCP socket. Khong dung REST API. Khong dung web frontend. Moi request/response la DTO co cau truc ro rang.

## 2. Transport

- Protocol: TCP socket.
- Client: JavaFX native app on host.
- Server: Dockerized Java backend.
- Default exposed port: `9000`.
- Database port chi server/container su dung; client khong dung.

## 3. Message Format

Khuyen nghi dung JSON line-delimited cho MVP:

- Moi message la mot JSON object tren mot dong.
- Ket thuc message bang newline `\n`.
- Encoding: UTF-8.
- Mot request nhan mot response.

Ly do:

- De debug trong demo.
- De doc log de hon ObjectInputStream binary.
- Van dap ung DTO Request/Response.
- Khong yeu cau REST.

Neu assignment yeu cau ObjectInputStream/ObjectOutputStream, co the thay JSON line bang serialized DTO, nhung command envelope van giu nguyen.

## 4. Request Envelope

```text
{
  "requestId": "REQ-20260608-0001",
  "type": "LOGIN",
  "authToken": null,
  "payload": {
    "...": "..."
  }
}
```

Fields:

| Field | Required | Note |
|---|---|---|
| `requestId` | Yes | Client-generated id for tracing |
| `type` | Yes | Command name |
| `authToken` | No | Session token returned after login |
| `payload` | Yes | DTO body |

## 5. Response Envelope

```text
{
  "requestId": "REQ-20260608-0001",
  "success": true,
  "code": "OK",
  "message": "Success",
  "data": {
    "...": "..."
  }
}
```

Fields:

| Field | Required | Note |
|---|---|---|
| `requestId` | Yes | Echo request id |
| `success` | Yes | true/false |
| `code` | Yes | Machine-readable result |
| `message` | Yes | User-safe message |
| `data` | No | DTO data |

## 6. Authentication Model

Sau login thanh cong, server tra ve:

- `authToken`: random session token for current app run.
- `user`: id, username, role.
- `permissions`: list of permission strings.

Session token strategy cho MVP:

- Server tao token random bang secure random, toi thieu 256-bit entropy, encode Base64/URL-safe.
- Server luu session token in-memory voi `userId`, `role`, `permissions`, `createdAt`, `expiresAt`.
- Token khong luu DB de giu scope don gian.
- Token het han sau mot ca lam viec demo, de xuat 8-12 gio.
- Khi server restart, user login lai.
- Client chi giu token trong memory, khong ghi ra file.
- Moi authenticated request gui `authToken`; server resolve token truoc permission check.

## 7. Command List

### Auth

| Type | Permission | Payload |
|---|---|---|
| `LOGIN` | Public | username, password |
| `LOGOUT` | Authenticated | authToken |
| `GET_CURRENT_USER` | Authenticated | none |

### Dashboard

| Type | Permission | Payload |
|---|---|---|
| `DASHBOARD_SUMMARY` | `DASHBOARD_VIEW` | date |

### POS / Orders

| Type | Permission | Payload |
|---|---|---|
| `TABLE_LIST` | `TABLE_VIEW` | optional status |
| `MENU_LIST_FOR_POS` | `ORDER_CREATE` | category/search |
| `ORDER_CREATE` | `ORDER_CREATE` | tableId, items |
| `ORDER_GET_OPEN_BY_TABLE` | `ORDER_VIEW` | tableId |
| `ORDER_ADD_ITEM` | `ORDER_UPDATE` | orderId, menuItemId, quantity, note |
| `ORDER_UPDATE_ITEM` | `ORDER_UPDATE` | orderItemId, quantity, note |
| `ORDER_CANCEL` | `ORDER_CANCEL` | orderId, reason |
| `ORDER_CHECKOUT` | `ORDER_CHECKOUT` | orderId, paymentMethod, discountAmount |

### Management

| Type | Permission | Payload |
|---|---|---|
| `MENU_LIST` | `MENU_VIEW` | filters |
| `MENU_CREATE` | `MENU_MANAGE` | menu item fields |
| `MENU_UPDATE` | `MENU_MANAGE` | menu item fields |
| `MENU_DISABLE` | `MENU_MANAGE` | menuItemId |
| `TABLE_CREATE` | `TABLE_MANAGE` | table fields |
| `TABLE_UPDATE` | `TABLE_MANAGE` | table fields |
| `INVENTORY_LIST` | `INVENTORY_VIEW` | filters |
| `INVENTORY_ADJUST` | `INVENTORY_MANAGE` | ingredientId, quantityChange, reason |
| `EMPLOYEE_LIST` | `EMPLOYEE_MANAGE` | filters |
| `EMPLOYEE_CREATE` | `EMPLOYEE_MANAGE` | user + employee fields |
| `EMPLOYEE_UPDATE` | `EMPLOYEE_MANAGE` | user + employee fields |
| `EMPLOYEE_LOCK` | `EMPLOYEE_MANAGE` | userId |

### Reports / CSV

| Type | Permission | Payload |
|---|---|---|
| `REPORT_REVENUE` | `REPORT_VIEW` | date range |
| `CSV_EXPORT` | module-specific | target, filters |
| `CSV_IMPORT` | module-specific | target, csv text/base64 |

## 8. Example Messages

### Login Request

```text
{
  "requestId": "REQ-1",
  "type": "LOGIN",
  "authToken": null,
  "payload": {
    "username": "staff",
    "password": "secret"
  }
}
```

### Login Success Response

```text
{
  "requestId": "REQ-1",
  "success": true,
  "code": "OK",
  "message": "Login successful",
  "data": {
    "authToken": "session-token",
    "user": {
      "id": 3,
      "username": "staff",
      "role": "STAFF"
    },
    "permissions": ["ORDER_CREATE", "ORDER_CHECKOUT", "TABLE_VIEW"]
  }
}
```

### Permission Denied Response

```text
{
  "requestId": "REQ-2",
  "success": false,
  "code": "AUTH_PERMISSION_DENIED",
  "message": "Ban khong co quyen thuc hien thao tac nay.",
  "data": null
}
```

### Dashboard Summary Request

```text
{
  "requestId": "REQ-10",
  "type": "DASHBOARD_SUMMARY",
  "authToken": "session-token",
  "payload": {
    "date": "2026-06-08"
  }
}
```

### Dashboard Summary Response

```text
{
  "requestId": "REQ-10",
  "success": true,
  "code": "OK",
  "message": "Dashboard loaded",
  "data": {
    "revenueToday": 1240000,
    "paidOrderCount": 38,
    "openOrderCount": 4,
    "occupiedTableCount": 6,
    "lowStockItems": [
      { "ingredientId": 2, "name": "Milk", "quantity": 2, "unit": "L" }
    ],
    "topItems": [
      { "menuItemId": 1, "name": "Latte", "quantitySold": 20 }
    ]
  }
}
```

### Create Order Request

```text
{
  "requestId": "REQ-20",
  "type": "ORDER_CREATE",
  "authToken": "session-token",
  "payload": {
    "tableId": 3,
    "items": [
      { "menuItemId": 1, "quantity": 2, "note": "less ice" },
      { "menuItemId": 5, "quantity": 1, "note": "" }
    ]
  }
}
```

### Checkout Request

```text
{
  "requestId": "REQ-30",
  "type": "ORDER_CHECKOUT",
  "authToken": "session-token",
  "payload": {
    "orderId": 102,
    "paymentMethod": "CASH",
    "discountAmount": 0
  }
}
```

### CSV Export Request

```text
{
  "requestId": "REQ-40",
  "type": "CSV_EXPORT",
  "authToken": "session-token",
  "payload": {
    "target": "REPORT_REVENUE",
    "fromDate": "2026-06-08",
    "toDate": "2026-06-08"
  }
}
```

## 9. Required Technical Flows

### Login With BCrypt

1. Client sends `LOGIN`.
2. Server validates username/password presence.
3. Server loads user by username.
4. Server verifies raw password against `users.password_hash` using BCrypt.
5. Server creates session token.
6. Server returns role and permissions.
7. Server writes audit log for success/failure.

### Role-Based Permission Check

1. Client hides disabled UI when permission missing.
2. Server remains source of truth.
3. Server resolves session token to user.
4. Server checks command permission.
5. If denied, server returns `AUTH_PERMISSION_DENIED`.

### Create Order Transaction

Command: `ORDER_CREATE`

Server actions:

- Check permission.
- Validate table and items.
- Start transaction.
- Insert order and order items.
- Update table status.
- Audit log.
- Commit.

### Checkout/Payment Transaction

Command: `ORDER_CHECKOUT`

Server actions:

- Check permission.
- Start transaction.
- Load order and items.
- Calculate total.
- Validate payment method.
- Deduct inventory.
- Insert inventory logs.
- Mark order paid.
- Update table available.
- Audit log.
- Commit.

### CSV Import/Export

- CSV import payload can be raw text for small demo files.
- Server validates headers and rows.
- Server writes audit log.
- CSV export returns text data in response.
- Client writes exported file natively.

## 10. Connection Lifecycle

Simple MVP option:

1. Client opens socket.
2. Client sends one request.
3. Server sends one response.
4. Socket closes.

This is easiest to implement and demo. Persistent connection can be future scope.

## 11. Error Handling

| Code | Meaning |
|---|---|
| `OK` | Success |
| `VALIDATION_ERROR` | Invalid payload |
| `AUTH_INVALID_CREDENTIALS` | Wrong login |
| `AUTH_SESSION_EXPIRED` | Missing/invalid auth token |
| `AUTH_PERMISSION_DENIED` | Role not allowed |
| `ORDER_TABLE_OCCUPIED` | Table already has open order |
| `ORDER_EMPTY` | Cannot checkout empty order |
| `INVENTORY_NOT_ENOUGH` | Not enough stock |
| `CSV_INVALID_FORMAT` | Bad CSV |
| `SERVER_ERROR` | Unexpected error |

Standard error response:

```text
{
  "requestId": "REQ-99",
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Du lieu khong hop le.",
  "data": {
    "fieldErrors": {
      "quantity": "Quantity must be greater than 0"
    }
  }
}
```

Server logs technical details with `requestId`; response message must remain safe for user display.

## 12. Highlands-Style Protocol Update

`ORDER_CREATE` payload co the gui:

```text
{
  "orderType": "TAKEAWAY",
  "tableId": null,
  "items": [
    { "menuItemId": 1001, "quantity": 2 }
  ]
}
```

Response order tra them:

- `orderType`
- `pickupNumber`
- `tableId`
- `paymentStatus`

POS client goi tiep `PAYMENT_PROCESS` ngay sau `ORDER_CREATE` de hoan thanh luong ban tai quay. `TABLE_SERVICE` van co the dung `ORDER_FIND_OPEN_BY_TABLE` de nap cac mon da goi cua ban.

## 13. Nguon Chinh Thuc

- Java `Socket`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/Socket.html
- Java `ServerSocket`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/ServerSocket.html
