# User Roles And Permissions

## 1. Vai tro

He thong su dung 3 vai tro de vua dap ung assignment, vua tao cam giac san pham POS that.

| Role | Mo ta | Muc tieu |
|---|---|---|
| Admin | Chu quan hoac nguoi quan tri he thong | Toan quyen cau hinh, nhan su, du lieu va bao cao |
| Manager | Quan ly ca/cua hang | Quan ly van hanh, menu, kho, bao cao |
| Staff | Thu ngan/barista | Ban hang hang ngay tren POS |

Neu can toi gian cho demo, Manager co the duoc gop vao Admin, nhung tai lieu UI van nen the hien su khac biet quyen.

## 2. Permission Matrix

| Chuc nang | Admin | Manager | Staff |
|---|---:|---:|---:|
| Dang nhap | Yes | Yes | Yes |
| Xem dashboard | Yes | Yes | Limited |
| Tao order | Yes | Yes | Yes |
| Them/sua mon trong order | Yes | Yes | Yes |
| Huy item trong order | Yes | Yes | Yes |
| Huy toan bo order | Yes | Yes | No |
| Ap dung giam gia | Yes | Yes | No |
| Checkout | Yes | Yes | Yes |
| Xem lich su order | Yes | Yes | Own shift only |
| Quan ly menu | Yes | Yes | No |
| Quan ly ban | Yes | Yes | No |
| Quan ly inventory | Yes | Yes | View only |
| Import/export CSV | Yes | Yes | No |
| Quan ly nhan vien | Yes | No | No |
| Khoa/mo khoa tai khoan | Yes | No | No |
| Xem reports | Yes | Yes | Limited |
| Xem server logs | Yes | No | No |
| Cau hinh he thong | Yes | No | No |

## 3. Admin

Admin co toan quyen trong he thong.

Admin co the:

- Tao/sua/khoa tai khoan nhan vien.
- Gan role cho nguoi dung.
- Quan ly menu, ban, inventory.
- Xem dashboard day du va reports.
- Export CSV.
- Reset password.
- Cau hinh cac tham so demo nhu low-stock threshold mac dinh.

Admin khong nen:

- Sua truc tiep database tu client.
- Xem password goc cua nguoi dung.

## 4. Manager

Manager chiu trach nhiem van hanh hang ngay.

Manager co the:

- Tao va checkout order.
- Quan ly menu, ban, inventory.
- Xem dashboard va reports.
- Import/export CSV cho menu, inventory, reports.
- Huy order trong truong hop loi nghiep vu.

Manager khong the:

- Tao tai khoan Admin.
- Khoa/mo khoa tai khoan nhan vien.
- Cau hinh bao mat he thong.

## 5. Staff

Staff la nguoi dung chinh cua man hinh POS.

Staff co the:

- Tao order tai quay.
- Chon loai don: mang di, ngoi tu do, hoac phuc vu tai ban.
- Chon ban khi don la phuc vu tai ban.
- Them mon, sua so luong, them ghi chu.
- Thanh toan tien mat hoac mo phong the ngay tren POS.
- Xem menu de ban hang.
- Xem canh bao mon het hang/khong du inventory.

Staff khong the:

- Sua gia menu.
- Sua ton kho.
- Xem toan bo bao cao doanh thu neu khong duoc cap quyen.
- Quan ly nhan vien.
- Ap dung giam gia tuy y.

## 6. Permission Notes Cho UI

- Sidebar an hoac disable cac muc khong co quyen.
- Nut nguy hiem nhu Delete, Void Order, Apply Discount can hien thi theo role.
- Khi user khong co quyen, server van phai tu choi request, khong chi dua vao client UI.
- Response loi nen than thien: "Ban khong co quyen thuc hien thao tac nay."

## 7. Demo Accounts De Xuat

| Username | Role | Muc dich demo |
|---|---|---|
| admin | Admin | Demo dashboard, employee, reports, full management |
| manager | Manager | Demo van hanh va quan ly menu/kho |
| staff | Staff | Demo POS order flow |

Password demo khong ghi trong tai lieu cong khai khi implement that. Khi seed data co the dung password mac dinh va yeu cau doi sau lan dang nhap dau tien neu co thoi gian.

## 8. Highlands-Style Permission Update

- Staff vao thang POS sau dang nhap neu khong co quyen dashboard.
- Sidebar cua Staff chi nen hien thi cac muc duoc cap quyen; cac muc quan tri nhu Nhan vien, Kho, Ban, CSV, Doanh thu an hoac bi chan.
- Server van la noi quyet dinh quyen cuoi cung qua permission trong session token.
- Quyen `MENU_VIEW` duoc tach rieng de Staff xem danh sach mon khi ban hang, con tao/sua/xoa mon van can `MENU_MANAGE`.
