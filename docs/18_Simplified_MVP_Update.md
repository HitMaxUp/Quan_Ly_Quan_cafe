# BrewMaster Simplified MVP Update

## 1. Muc tieu moi

Du an duoc cat gon theo huong "giao dien toi gian - chuc nang thuc dung" de phu hop voi do an Java Desktop va de demo on dinh.

Trong tam:

- Dang nhap va phan quyen.
- Ban hang tai quay bang POS.
- Luu hoa don xuong database.
- Quan ly thuc don.
- Quan ly nhan vien/tai khoan cho Admin.
- Xem lich su hoa don va thong ke co ban.
- Import/export CSV cho thuc don.

## 2. Vai tro Staff

Staff chi tap trung ban hang:

- Vao man hinh POS sau dang nhap.
- Tim mon theo ma/ten/danh muc.
- Them mon vao gio.
- Thanh toan tien mat hoac mo phong the.
- Xem lich su ban hang cua chinh minh trong ngay.
- Loc lich su ca theo ma don/ma thanh toan va khung gio `HH:mm`.
- Xem thong tin tai khoan va doi mat khau ca nhan.
- Dang xuat.

Staff khong quan ly menu, nhan vien, kho, ban hay import/export.

## 3. Vai tro Admin

Admin quan ly cua hang:

- Dashboard: doanh thu hom nay, so don hom nay, so mon da ban, mon ban chay.
- Quan ly thuc don: them, sua, an/xoa mon.
- Quan ly nhan vien: tao tai khoan, gan role, khoa/mo tai khoan.
- Quan ly hoa don: xem lich su thanh toan cua cua hang.
- Import/export CSV danh sach thuc don.
- Xem thong tin tai khoan va doi mat khau ca nhan.

## 3.1. Tai khoan demo chinh

He thong demo chi giu 2 tai khoan dang nhap de tranh roi:

| Username | Password | Vai tro | Man hinh sau dang nhap |
|---|---|---|---|
| `admin` | `Admin@123` | Admin quan ly cua hang | Dashboard |
| `staff` | `Admin@123` | Nhan vien ban hang/thu ngan | POS |

## 4. Database trinh bay

Khi trinh bay co the noi theo bo bang loi:

- `users`: tai khoan, role, trang thai, BCrypt password hash, khoa tam thoi login.
- `products`: view don gian tro den `menu_items`.
- `orders`: hoa don/order.
- `order_items`: chi tiet hoa don.

He thong van giu cac bang phu nhu `payments`, `employees`, `audit_logs` de dap ung bao mat, nhan vien va logging.

## 5. Login lock

- Sai mat khau 5 lan lien tiep thi bi khoa tam thoi 10 giay.
- Het 10 giay co the dang nhap lai.
- Dang nhap dung se reset bo dem sai.
