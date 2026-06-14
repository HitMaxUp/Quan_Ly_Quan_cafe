# BrewMaster - Hệ thống quản lý quán cà phê

BrewMaster là project POS quán cà phê dạng desktop dùng Java 21. JavaFX client chạy trực tiếp trên máy người dùng và giao tiếp với backend server chạy trong Docker qua TCP socket. Backend chịu trách nhiệm toàn bộ business logic và truy cập database.

## Cấu trúc project

```text
shared/      DTO, request/response envelope, enum, constant
server-app/  TCP socket server, handler, service, DAO, model, security, config, util
client-app/  JavaFX application, controller, service, viewmodel, FXML, CSS
docker/      Dockerfile cho backend server
database/    Script khởi tạo và seed PostgreSQL
docs/        Tài liệu product, architecture và backlog
```

## Yêu cầu

- Java 21
- Maven
- Docker và Docker Compose

## Cấu hình

Tạo file `.env` local từ file mẫu:

```bash
cp .env.example .env
```

JavaFX client mặc định kết nối tới `localhost:9000`. Client không được kết nối trực tiếp tới PostgreSQL.

## Backend

Chạy backend environment bằng Docker:

```bash
docker compose up --build
```

Lệnh này chạy:

- `brewmaster-db`: PostgreSQL
- `brewmaster-server`: Java backend server

Lưu ý: `localhost:9000` là TCP socket endpoint cho JavaFX client, không phải trang web HTTP. Mở bằng browser sẽ thấy response rỗng hoặc lỗi protocol vì server chờ request socket Java, không phải HTTP `GET`.

## Maven

Kiểm tra Maven multi-module:

```bash
mvn validate
```

Compile toàn bộ module:

```bash
mvn clean compile
```

Chạy JavaFX client bằng:

```bash
mvn -pl client-app javafx:run
```

## Tài khoản test

Dùng các tài khoản này để test local:

```text
admin / Admin@123   Quản trị viên cửa hàng
staff / Admin@123   Nhân viên bán hàng/thu ngân
```

## Dữ liệu demo

`database/seed.sql` có bộ dữ liệu demo chạy lặp lại được. Tài khoản đăng nhập chỉ giữ 2 tài khoản chính: `admin` và `staff`.

Các bảng nghiệp vụ vẫn có dữ liệu demo để test POS, hóa đơn, thực đơn, nhân viên và dashboard:

- `menu_items`
- `cafe_tables`
- `orders`
- `order_items`
- `payments`
- `ingredients`
- `menu_item_ingredients`
- `inventory_logs`
- `audit_logs`

## Trạng thái hiện tại

Project hiện có JavaFX client shell/screens, TCP socket server, authentication, role check, các module CRUD thực đơn/bàn/kho/nhân viên, flow POS order, flow thanh toán, dashboard, CSV import/export, Logback logging, audit logs, PostgreSQL Docker setup và dữ liệu demo.
