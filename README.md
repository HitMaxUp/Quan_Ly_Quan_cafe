# BrewMaster Cafe Management System

BrewMaster là hệ thống POS quản lý quán cà phê dạng desktop. Ứng dụng tập trung vào flow bán hàng tại quầy: chọn món, tạo đơn, xác nhận thanh toán, cập nhật doanh thu/kho và xem báo cáo.

JavaFX client chạy native trên máy người dùng. Backend server và PostgreSQL chạy bằng Docker. Client chỉ giao tiếp với server qua TCP Socket, không kết nối trực tiếp database.

## Tech Stack

| Phần | Công nghệ |
|---|---|
| Language | Java 21 |
| Build | Maven Multi Module |
| Desktop UI | JavaFX, FXML, CSS |
| Client/Server | TCP Socket, Java Object Stream |
| Backend concurrency | ExecutorService ThreadPool |
| Database | PostgreSQL 16 trong Docker |
| Data access | JDBC DAO Pattern |
| Business logic | Service Layer |
| Contract | DTO Request/Response trong module `shared` |
| Security | BCrypt password hashing, AES cho phone/email nhân viên |
| Import/Export | CSV |
| Logging | SLF4J + Logback |
| Deployment | Docker backend only, JavaFX client native |

Không dùng Spring Boot, REST API, web frontend, Supabase, Redis, Kubernetes hoặc microservices.

## Project Structure

```text
shared/                  DTO, request/response envelope, enum, constants
server-app/              TCP server, handler, service, DAO, model, security, config
client-app/              JavaFX app, controller, service, viewmodel, FXML, CSS
database/                PostgreSQL init.sql và seed.sql
docker/                  Dockerfile cho backend server
docs/                    Product, architecture, backlog
sample-data/csv/         File CSV mẫu để import
packaging/windows/       Script và hướng dẫn chạy/test trên Windows
```

## Prerequisites

Cần cài:

- Java JDK 21
- Maven 3.9+
- Docker Desktop hoặc Docker Engine có Docker Compose

Kiểm tra:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## Environment

Tạo file `.env` từ mẫu:

```bash
cp .env.example .env
```

Giá trị mặc định:

```text
POSTGRES_DB=brewmaster
POSTGRES_USER=brewmaster
POSTGRES_PASSWORD=change_me
SERVER_PORT=9000
AES_SECRET=change_me_32_byte_secret
```

## Run Backend

Chạy PostgreSQL và backend server:

```bash
docker compose up -d --build
```

Kiểm tra container:

```bash
docker compose ps
```

Xem log server:

```bash
docker compose logs -f brewmaster-server
```

Dừng backend:

```bash
docker compose down
```

Reset database và seed lại từ đầu:

```bash
docker compose down -v
docker compose up -d --build
```

Lưu ý: `localhost:9000` là TCP Socket endpoint cho JavaFX client, không phải web server HTTP. Mở bằng browser sẽ báo lỗi hoặc không có response là bình thường.

## Build And Run Client

Build toàn bộ project:

```bash
mvn clean package
```

Chạy JavaFX client bằng Maven:

```bash
mvn -pl client-app javafx:run
```

Nếu chạy bằng classpath thủ công trên macOS hiện tại:

```bash
java --module-path "$HOME/.m2/repository/org/openjfx/javafx-base/21.0.6/javafx-base-21.0.6-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-graphics/21.0.6/javafx-graphics-21.0.6-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-controls/21.0.6/javafx-controls-21.0.6-mac-aarch64.jar:$HOME/.m2/repository/org/openjfx/javafx-fxml/21.0.6/javafx-fxml-21.0.6-mac-aarch64.jar" --add-modules javafx.controls,javafx.fxml -cp "client-app/target/classes:shared/target/classes" com.brewmaster.client.BrewMasterClientApp
```

## Windows Setup/Test

Đã có bộ script trong:

```text
packaging/windows/
```

Thứ tự chạy trên Windows:

```bat
packaging\windows\01-start-backend.bat
packaging\windows\02-build-client.bat
packaging\windows\03-run-client.bat
```

Reset database trên Windows:

```bat
packaging\windows\04-reset-database.bat
```

Dừng backend:

```bat
packaging\windows\05-stop-backend.bat
```

Hướng dẫn chi tiết nằm ở:

```text
packaging/windows/README_WINDOWS_SETUP.md
```

File zip đóng gói để gửi test Windows có thể tạo bằng:

```bash
packaging/windows/build-windows-test-zip.sh
```

Artifact sẽ nằm tại:

```text
release/BrewMaster-Windows-Test.zip
```

## Test Accounts

```text
admin / Admin@123   Quản lý cửa hàng
staff / Admin@123   Nhân viên bán hàng
```

Quyền chính:

- `admin`: Dashboard, POS, thanh toán/lịch sử hóa đơn, thực đơn, bàn, kho, nhân viên, CSV.
- `staff`: POS bán hàng, thanh toán/lịch sử ca làm việc, thông tin cá nhân.

## CSV Import/Export

File mẫu nằm tại:

```text
sample-data/csv/
```

Gồm:

```text
menu_items_import_template.csv
inventory_import_template.csv
employees_import_template.csv
```

Khi import trong UI, chọn đúng loại:

- `MENU_ITEMS` cho thực đơn
- `INVENTORY` cho kho
- `EMPLOYEES` cho nhân viên

Lưu ý:

- Header phải đúng thứ tự.
- Giá tiền/số lượng dùng số thuần, không thêm `đ`.
- Status hợp lệ: `ACTIVE`, `INACTIVE`; riêng user có thêm `LOCKED`.
- Import nhân viên sẽ hash mật khẩu bằng BCrypt trên server.

## Main Features

- Đăng nhập bằng BCrypt password verification.
- Khóa tạm tài khoản khi nhập sai mật khẩu nhiều lần.
- Phân quyền Admin/Staff.
- POS bán hàng: tìm món, thêm món, tăng/giảm số lượng, xác nhận thanh toán.
- Đơn chờ món: hiển thị mã đơn, món đã gọi, tổng tiền, hoàn thành đơn.
- Thanh toán tiền mặt, tính tiền thối.
- Quản lý thực đơn: thêm/sửa/xóa mềm, bật/tắt hiển thị ở POS.
- Quản lý kho: CRUD nguyên liệu, nhập/xuất kho, cảnh báo tồn thấp.
- Quản lý nhân viên: tạo/cập nhật/vô hiệu hóa, mã hóa phone/email bằng AES.
- Dashboard: doanh thu hôm nay, đơn hôm nay, bàn đang dùng, món bán chạy, cảnh báo kho.
- CSV import/export.
- Audit log và Logback logging.

## Notes For Demo

Luồng demo khuyến nghị:

1. Chạy backend bằng Docker.
2. Chạy JavaFX client.
3. Đăng nhập `staff`.
4. Vào POS, thêm món, xác nhận thanh toán.
5. Xem đơn chờ món và hoàn thành đơn.
6. Đăng xuất, đăng nhập `admin`.
7. Xem dashboard, thực đơn, kho, nhân viên, CSV.

## Troubleshooting

Nếu client không đăng nhập được:

```bash
docker compose ps
docker compose logs -f brewmaster-server
```

Nếu muốn làm sạch dữ liệu test:

```bash
docker compose down -v
docker compose up -d --build
```

Nếu browser mở `localhost:9000` báo lỗi: đây không phải lỗi app. Server đang dùng TCP Socket, không phải HTTP.
