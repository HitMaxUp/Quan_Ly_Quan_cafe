# User Flow

## 1. Core POS Flow

```mermaid
flowchart TD
    A["Khach vao quan"] --> B["Staff dang nhap"]
    B --> C["Mo man hinh POS"]
    C --> D["Chon ban"]
    D --> E{"Ban co order dang mo?"}
    E -->|Khong| F["Tao order moi"]
    E -->|Co| G["Mo order hien tai"]
    F --> H["Them do uong/do an"]
    G --> H
    H --> I["Sua so luong / ghi chu"]
    I --> J{"Khach goi them?"}
    J -->|Co| H
    J -->|Khong| K["Checkout"]
    K --> L["Chon phuong thuc thanh toan"]
    L --> M["Server xac nhan payment"]
    M --> N["Cap nhat doanh thu"]
    N --> O["Cap nhat inventory"]
    O --> P["Ban ve trang thai available"]
    P --> Q["Dashboard/Reports cap nhat"]
```

## 2. Login Flow

1. User mo ung dung JavaFX.
2. Client hien Login screen.
3. User nhap username/password.
4. Client gui LoginRequest qua TCP socket.
5. Server validate input.
6. Server lay user tu DAO.
7. Server kiem tra BCrypt password.
8. Server tra LoginResponse co role/permission.
9. Client dieu huong den Dashboard hoac POS tuy role.

Neu sai thong tin:

- Server tra response loi.
- Client hien message: "Ten dang nhap hoac mat khau khong dung."
- Khong tiet lo user co ton tai hay khong.

## 3. Staff Order Flow

1. Staff vao POS.
2. Staff chon ban trong table grid.
3. Neu ban trong, client hien nut "Start Order".
4. Staff them mon tu menu grid.
5. Cart cap nhat tam tinh.
6. Staff co the tang/giam so luong.
7. Staff them ghi chu nhu "less ice", "no sugar".
8. Staff bam Checkout.
9. Client hien payment dialog.
10. Staff chon cash/card/transfer.
11. Server tao payment va dong order.
12. Server tru inventory.
13. Client hien success receipt summary.

## 4. Admin Menu Flow

1. Admin dang nhap.
2. Admin vao Menu.
3. Admin tim mon can sua.
4. Admin cap nhat ten/gia/category/status.
5. Client validate gia > 0.
6. Server validate permission.
7. Server cap nhat menu qua service va DAO.
8. POS menu grid dung data moi.

## 5. Inventory Low-Stock Flow

1. Server tinh ton kho sau checkout.
2. Neu quantity <= low_stock_threshold, item duoc danh dau low-stock.
3. Dashboard hien alert.
4. Inventory screen hien badge warning.
5. Manager/Admin vao Inventory de adjust stock.
6. Sau adjust, alert bien mat neu quantity vuot nguong.

## 6. Reports Flow

1. Manager/Admin vao Reports.
2. Chon date range.
3. Client gui ReportRequest.
4. Server tong hop order/payment data.
5. Client hien revenue, orders, top items.
6. User bam Export CSV.
7. Client luu file CSV tu response hoac request server tao du lieu export.

## 7. Permission Flow

```mermaid
flowchart TD
    A["User action"] --> B["Client kiem tra permission de hien/disable UI"]
    B --> C["Gui request den server"]
    C --> D["Server kiem tra role/permission"]
    D -->|Allowed| E["Service xu ly nghiep vu"]
    D -->|Denied| F["Tra PermissionDeniedResponse"]
    E --> G["DAO cap nhat database"]
    F --> H["Client hien loi than thien"]
```

## 8. Error Flow

- Validation error: client hien message gan input neu co the.
- Business error: server tra message ro nhu "Ban dang co order chua thanh toan."
- Permission error: server tra "Ban khong co quyen thuc hien thao tac nay."
- Network error: client hien dialog "Mat ket noi toi server. Vui long thu lai."
- Database error: server log chi tiet, client chi nhan message an toan.

## 9. Highlands-Style POS Flow Update

```mermaid
flowchart TD
    A["Khach den quay"] --> B["Nhan vien chon loai don"]
    B --> C["Mang di hoac ngoi tu do"]
    B --> D["Phuc vu tai ban"]
    C --> E["Them mon vao gio"]
    D --> F["Chon ban neu can phuc vu"]
    F --> E
    E --> G["Nhap tien mat hoac chon the"]
    G --> H["Xac nhan & thanh toan"]
    H --> I["Server tao order + payment transaction"]
    I --> J["Tru kho va ghi audit"]
    J --> K["Tra ma nhan nuoc / ma don"]
```

- `TAKEAWAY` va `DINE_IN_FREE_SEATING` khong can ban.
- `TABLE_SERVICE` cho phep them mon vao order dang mo cua ban.
- Luong chinh ket thuc ngay sau khi thanh toan, dashboard va doanh thu duoc cap nhat tu order/payment da ghi.
