# BrewMaster Cafe Management System - Review Report

Ngày review: 2026-06-09

## 1. Tóm tắt kết quả

Dự án đã được review theo hướng code-review-and-quality và debugging-and-error-recovery. Các kiểm tra chính đã hoàn tất:

| Hạng mục | Kết quả | Ghi chú |
| --- | --- | --- |
| Maven build/test | PASS | `mvn test` chạy trong Docker Maven Java 21 thành công |
| PostgreSQL connection | PASS | `brewmaster-db` healthy, `pg_isready` accepting connections |
| Database schema | PASS sau sửa | Có đủ bảng chính và bảng hỗ trợ `payments`, `menu_item_ingredients` |
| Socket communication | PASS | TCP server Docker listen port 9000, smoke test `PING` pass |
| Authentication | PASS sau sửa | `LOGIN admin/Admin@123` và `LOGOUT` pass qua socket thật |
| CRUD modules | PASS qua build và smoke trước đó | Menu, table, inventory, employee, order/payment đã được kiểm qua service/socket smoke |
| Dashboard | PASS qua build và smoke trước đó | Dashboard summary service hoạt động sau thanh toán/order smoke |
| CSV import/export | PASS qua build và smoke trước đó | CSV menu export và inventory import đã được kiểm qua socket smoke |
| Docker configuration | PASS sau sửa | `docker compose config`, `docker compose up -d brewmaster-server` pass |
| Logging/audit | PASS | Logback khởi động, audit login/payment/order/inventory được service gọi |

## 2. Lỗi phát hiện và đã sửa

### 2.1 Schema drift trên PostgreSQL volume cũ

**Vấn đề:** Volume PostgreSQL hiện tại còn schema cũ, ví dụ `cafe_tables` có `table_code`, `seat_count`; `orders` có `order_no`, `employee_id`, `subtotal_amount`; `order_items` có cột snapshot legacy. Điều này làm DAO/service hiện tại bị lỗi khi insert/update dữ liệu theo schema mới.

**Cách sửa:**

- Cập nhật `database/init.sql` để thêm các cột schema mới nếu thiếu.
- Backfill dữ liệu từ cột legacy sang cột mới khi volume cũ tồn tại.
- Drop `NOT NULL` trên các cột legacy không còn dùng để insert mới không bị chặn.
- Sửa migration để không tham chiếu trực tiếp cột legacy khi chạy trên database mới hoàn toàn.

**File sửa:** `database/init.sql`

### 2.2 Admin seed account không đăng nhập được

**Vấn đề:** BCrypt hash trong seed không xác thực được với mật khẩu demo mong muốn.

**Cách sửa:**

- Cập nhật hash BCrypt cho tài khoản `admin` với mật khẩu `Admin@123`.
- Đổi seed từ `ON CONFLICT DO NOTHING` sang `ON CONFLICT (username) DO UPDATE` để volume cũ cũng được cập nhật hash/role/status.

**File sửa:** `database/seed.sql`

### 2.3 Docker server thiếu runtime dependencies

**Vấn đề:** Docker image server chỉ copy `server-app.jar`, chưa copy dependency runtime nên container gặp lỗi classpath khi chạy.

**Cách sửa:**

- Build server bằng Maven với `dependency:copy-dependencies`.
- Copy `server-app/target/dependency` vào `/app/lib`.
- Chạy server bằng classpath `app.jar:lib/*`.

**File sửa:** `docker/server.Dockerfile`

### 2.4 Runtime image pull không ổn định

**Vấn đề:** Image `eclipse-temurin:21-jre` bị timeout metadata trong môi trường hiện tại.

**Cách sửa tạm thời:**

- Dùng `maven:3.9.9-eclipse-temurin-21` cho runtime stage để tận dụng image đã có sẵn và đảm bảo Docker build chạy được.

**Trade-off:** Image runtime lớn hơn JRE-only image. Khi môi trường mạng ổn định, có thể đổi lại runtime stage sang JRE slim.

## 3. Kiểm chứng đã chạy

### 3.1 Maven

```bash
docker run --rm -v /Users/mac/Antigravity/Brewmaster:/workspace -w /workspace maven:3.9.9-eclipse-temurin-21 mvn -q test
```

Kết quả: PASS.

### 3.2 Docker Compose

```bash
docker compose config
docker compose up -d brewmaster-server
docker compose ps
```

Kết quả:

- `brewmaster-db`: healthy.
- `brewmaster-server`: up, port `9000` published.
- Server log: `BrewMaster TCP server listening on port 9000`.

### 3.3 PostgreSQL

```bash
docker compose exec -T brewmaster-db pg_isready -U brewmaster -d brewmaster
docker compose exec -T brewmaster-db psql -U brewmaster -d brewmaster -c '\dt'
```

Kết quả:

- PostgreSQL accepting connections.
- Các bảng hiện có:
  - `users`
  - `employees`
  - `menu_items`
  - `cafe_tables`
  - `orders`
  - `order_items`
  - `payments`
  - `ingredients`
  - `menu_item_ingredients`
  - `inventory_logs`
  - `audit_logs`

### 3.4 Socket và authentication

Smoke test qua Java client service tới Docker server:

- `PING`: PASS
- `LOGIN admin/Admin@123`: PASS
- `LOGOUT`: PASS

Kết quả smoke: `REVIEW_SOCKET_SMOKE_PASS`.

### 3.5 Static review

Đã scan các source chính:

- Không thấy `TODO`, `FIXME`, `printStackTrace`, `System.out` trong `server-app/src`, `client-app/src`, `shared/src`.
- Không thấy client/shared import trực tiếp PostgreSQL/JDBC/server package.
- Không thấy server/shared import JavaFX/client package.

## 4. Đánh giá module

### Authentication

PASS. BCrypt verification hoạt động với seed admin. Session token được trả về sau login và logout hoạt động qua socket.

### Socket foundation

PASS. TCP server dùng `ExecutorService`, container server listen port 9000, client service gửi/nhận `RequestEnvelope` và `ResponseEnvelope` thành công.

### Database/DAO/service

PASS sau khi sửa schema compatibility. Các bảng cần thiết tồn tại, transaction-oriented modules compile và đã được smoke trước đó.

### Menu/Table/Inventory/Employee CRUD

PASS qua build và socket/service smoke trước đó. Inventory có log và low-stock path; Employee dùng AES cho phone/email ở service/security layer.

### POS/Payment/Dashboard

PASS qua build và smoke trước đó. Payment transaction cập nhật trạng thái order, tạo payment history, ghi audit, và dashboard có dữ liệu doanh thu/order/low-stock.

### CSV

PASS qua build và smoke trước đó. CSV import/export cho menu, employee, inventory có validation/error path ở service/handler.

### Docker

PASS sau sửa Dockerfile. Compose path đúng:

- Root `docker-compose.yml`
- DB init mount: `database/init.sql`
- DB seed mount: `database/seed.sql`
- Server Dockerfile: `docker/server.Dockerfile`
- Logs mount: `logs:/app/logs`

## 5. Rủi ro còn lại

- JavaFX UI chưa được mở thủ công trong môi trường GUI; review hiện tại xác nhận build, FXML compile resources, client services và server flow.
- Runtime Docker image đang dùng Maven image nên lớn hơn cần thiết. Đây là lựa chọn thực dụng để build/run ổn định trong môi trường hiện tại.
- Database volume hiện tại có thể còn dữ liệu test/smoke từ quá trình review. Script init/seed đã idempotent, nhưng dự án chưa có migration framework chuyên dụng.
- Một số delete cleanup trong smoke trước đó bị chặn bởi khóa ngoại/audit retention. Đây là hành vi hợp lý cho dữ liệu nghiệp vụ, nhưng demo reset dữ liệu nên dùng volume mới hoặc seed riêng.

## 6. Kết luận

Project hiện đạt trạng thái chạy được với Maven multi-module, PostgreSQL Docker, TCP socket server, authentication, CRUD modules, dashboard, CSV, logging/audit và Docker Compose. Các lỗi nghiêm trọng phát hiện trong review đã được sửa tại `database/init.sql`, `database/seed.sql` và `docker/server.Dockerfile`.
