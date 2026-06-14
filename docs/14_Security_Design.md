# Security Design

## 1. Muc tieu

Bao mat cua BrewMaster o muc phu hop do an dai hoc nhung khong qua loa: password khong plain text, server kiem tra permission, du lieu nhay cam cua nhan vien duoc ma hoa AES, log khong ro ri secret.

## 2. Security Boundaries

- Client khong duoc tin tuong tuyet doi.
- Client chi an/disable UI theo permission de tang UX.
- Server la source of truth cho authentication, authorization va business validation.
- Database chi nhan ket noi tu backend server trong Docker network.
- JavaFX client chi noi TCP den backend server.

## 3. Authentication

Login flow:

1. Client gui username/password qua socket.
2. Server validate input.
3. Server tim user theo username.
4. Server kiem tra account status.
5. Server verify password bang BCrypt.
6. Server tao session token.
7. Server tra role va permissions.
8. Server ghi audit log.

Password rules:

- Khong luu plain text.
- Khong encrypt password de decrypt lai.
- Chi luu BCrypt hash.
- Work factor chon vua du cho demo, can benchmark khi implement.
- Loi login khong tiet lo username co ton tai hay khong.

## 4. Authorization

Permission check hai lop:

- Client: an/disable navigation/action theo permissions.
- Server: bat buoc check permission truoc moi command quan trong.

Role mapping:

| Role | Example permissions |
|---|---|
| ADMIN | all permissions |
| MANAGER | dashboard, POS, table/menu/inventory/report management |
| STAFF | POS order, checkout, table view, limited dashboard |

Permission examples:

- `ORDER_CREATE`
- `ORDER_UPDATE`
- `ORDER_CHECKOUT`
- `ORDER_CANCEL`
- `MENU_MANAGE`
- `TABLE_MANAGE`
- `INVENTORY_MANAGE`
- `EMPLOYEE_MANAGE`
- `REPORT_VIEW`
- `CSV_IMPORT`
- `CSV_EXPORT`

## 5. Session Design

MVP approach:

- Server returns random `authToken` after login.
- Token stored in memory on server with user id, role, permissions and expiry.
- Client sends token in every authenticated request.
- Logout removes token.
- Server restart invalidates all sessions.

Token storage:

- Client keeps token in memory, not in a file.
- Do not log token.

## 6. AES Encryption For Employee Phone/Email

Employee phone/email are sensitive enough for basic encryption.

Design:

- Server encrypts before insert/update employee.
- Server decrypts only when user has `EMPLOYEE_MANAGE` or allowed view permission.
- Algorithm recommendation: `AES/GCM/NoPadding`.
- Each encrypted field uses a unique IV/nonce.
- Store ciphertext together with IV and tag in encoded format, for example Base64 of `iv:ciphertext`.
- AES key comes from environment variable `AES_SECRET`.
- AES key is never committed to repo.

Do not:

- Use AES for password storage.
- Reuse GCM IV with same key.
- Log decrypted phone/email.

## 7. Socket Security Scope

For university local demo:

- Plain TCP is acceptable if running locally.
- Do not expose backend port publicly.
- Use localhost or private network.

Future improvement:

- TLS socket if deployed beyond local demo.
- Token expiry refresh.
- Rate limit login attempts.

## 8. Database Security

- PostgreSQL credentials stored in `.env`, not hard-coded.
- Backend server uses `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- Client has no database credentials.
- Use prepared statements in DAO.
- Do not concatenate raw user input into SQL.
- Avoid hard delete for business history.

## 9. Logging And Audit

Logback technical logs:

- Request id.
- Command type.
- User id if authenticated.
- Error class/message.
- Timing.

Audit logs:

- Login success/failure.
- Permission denied.
- Create/update menu.
- Create order.
- Checkout.
- Inventory adjustment.
- CSV import/export.

Never log:

- Raw password.
- BCrypt input.
- AES key.
- Auth token.
- Full decrypted phone/email.

## 10. Failure Handling

| Failure | Response |
|---|---|
| Wrong password | `AUTH_INVALID_CREDENTIALS` |
| Locked account | `AUTH_ACCOUNT_LOCKED` |
| Missing token | `AUTH_SESSION_EXPIRED` |
| Permission denied | `AUTH_PERMISSION_DENIED` |
| AES decrypt failure | Log server-side, return safe error |
| Unexpected server error | `SERVER_ERROR`, no stack trace to client |

## 11. Security Acceptance Criteria

- Password hash in database is BCrypt, not raw password.
- Staff cannot call admin command even if they craft request manually.
- Employee phone/email stored encrypted in database.
- Checkout and inventory updates are transaction protected.
- Logs contain request id but no secrets.

## 12. Highlands-Style Security Update

- Staff duoc cap `MENU_VIEW` de xem menu tren POS, khong duoc cap `MENU_MANAGE`.
- POS an hoac chan cac muc sidebar ma session khong co permission.
- Server tiep tuc kiem tra permission cho moi command; client UI chi la lop ho tro trai nghiem.
- Ma nhan nuoc khong phai token bao mat, chi dung de giao do uong cho khach.

## 13. Nguon Chinh Thuc

- OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- Java `Cipher` AES/GCM documentation: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/javax/crypto/Cipher.html
- JDBC `Connection`: https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Connection.html
