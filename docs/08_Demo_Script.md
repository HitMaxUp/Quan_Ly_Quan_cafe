# Demo Script

## 1. Muc tieu demo

Chung minh BrewMaster la mot cafe POS desktop co client/server that, khong phai CRUD app don gian. Demo nen tap trung vao luong order va cac man hinh cap nhat sau thanh toan.

Thoi luong de xuat: 7-10 phut.

## 2. Chuan bi truoc demo

- PostgreSQL Docker dang chay.
- Server dang chay va lang nghe TCP socket.
- JavaFX client dang mo.
- Co san data mau:
  - 3 users: admin, manager, staff.
  - 8-12 tables.
  - 10-20 menu items.
  - 5-8 inventory items, trong do co it nhat 1 low-stock.
  - Mot vai order lich su de reports/dashboard co du lieu.

## 3. Demo Flow

### Step 1: Login voi Staff

Noi:

"Dau tien em dang nhap bang tai khoan Staff. Staff chi thay cac chuc nang can cho ban hang, khong thay cac man hinh quan tri nhan vien."

Thao tac:

- Nhap staff account.
- Login.
- Chi ra sidebar bi gioi han.

### Step 2: Mo POS va chon ban

Noi:

"Man hinh chinh cua san pham la POS. Nhan vien chon ban truoc, sau do tao order cho ban."

Thao tac:

- Vao POS.
- Chon ban trong.
- Start Order.

### Step 3: Them mon vao order

Noi:

"Menu duoc chia theo danh muc. Nhan vien co the tim mon, them nhanh, tang giam so luong va ghi chu pha che."

Thao tac:

- Chon category Coffee.
- Add Latte.
- Add Americano.
- Tang so luong Latte.
- Them ghi chu "less ice" hoac "no sugar".

### Step 4: Checkout

Noi:

"Khi checkout, client gui request sang server. Server xu ly payment, dong order, cap nhat doanh thu va ton kho. Client khong thao tac truc tiep database."

Thao tac:

- Bam Checkout.
- Chon Cash hoac Transfer.
- Xac nhan thanh toan.
- Hien success message.
- Ban tro ve available hoac order dong lai.

### Step 5: Dashboard cap nhat

Noi:

"Sau khi thanh toan, dashboard cap nhat doanh thu, so order va canh bao ton kho neu co mat hang cham nguong."

Thao tac:

- Chuyen sang Dashboard.
- Chi vao Revenue Today, Paid Orders, Low Stock.

### Step 6: Inventory low-stock

Noi:

"Inventory khong chi la CRUD. Sau checkout, ton kho co the giam va tao canh bao low-stock de quan ly nhap them hang."

Thao tac:

- Vao Inventory.
- Filter low-stock.
- Mo mot item low-stock.
- Neu demo cho Manager/Admin, adjust stock.

### Step 7: Login Admin va permission

Noi:

"He thong co phan quyen. Admin thay du cac man hinh quan ly, con Staff bi gioi han."

Thao tac:

- Logout Staff.
- Login Admin.
- Chi ra Employees, Menu, Reports xuat hien.

### Step 8: Menu management

Noi:

"Admin hoac Manager co the cap nhat menu. POS se dung du lieu menu nay, vi vay day la luong van hanh that cua quan cafe."

Thao tac:

- Vao Menu.
- Tim Latte.
- Sua gia hoac status.
- Save.

### Step 9: Reports va CSV

Noi:

"Cuoi ngay, quan ly xem bao cao doanh thu va export CSV."

Thao tac:

- Vao Reports.
- Chon ngay hien tai.
- Xem revenue/orders/top items.
- Bam Export CSV.

## 4. Diem ky thuat can nhan manh

- Java 21, Maven multi-module.
- JavaFX client rieng.
- TCP socket client/server, khong REST.
- Server dung ExecutorService ThreadPool de xu ly nhieu client.
- DTO Request/Response ro rang.
- Service layer xu ly nghiep vu.
- JDBC DAO truy cap PostgreSQL.
- Password hash bang BCrypt.
- AES cho thong tin nhay cam neu can.
- CSV import/export.
- Logback ghi server logs.
- Docker chi dung cho backend/database, khong dockerize client desktop.

## 5. Cau tra loi ngan cho cau hoi thuong gap

### Vi sao khong dung Spring Boot?

Vi de bai va constraint yeu cau TCP socket client/server, Java Desktop va khong dung Spring Boot. Du an tap trung vao kien truc Java core, thread, socket, DAO va service layer.

### Vi sao khong lam web?

Vi day la do an Java Desktop. JavaFX phu hop voi POS tai quay va dung yeu cau mon hoc.

### Client co truy cap database khong?

Khong. Client chi gui request qua socket. Server moi xu ly business logic va database.

### Co qua lon voi do an dai hoc khong?

Scope da duoc cat theo MVP. Cac tinh nang nang cao nhu payment gateway, online order, split bill, loyalty va multi-branch duoc de ngoai pham vi.

## 6. Checklist truoc khi nop

- Login thanh cong cho Staff va Admin.
- POS tao order va checkout duoc.
- Dashboard thay doi sau checkout.
- Inventory hien low-stock.
- Menu CRUD chay.
- Table status chay.
- Employee permission chay.
- Reports hien du lieu va export CSV.
- Server log co request/error co ban.
- Khong co Java code truy cap database tu client.
- Khong luu password plain text.

## 7. Highlands-Style Demo Update

1. Dang nhap bang `staff`.
2. He thong mo man POS ban hang.
3. Chon loai don `Mang di`.
4. Search mon bang ma ngan, vi du `CF01` hoac ten mon.
5. Them 2-3 mon vao gio.
6. Chon tien mat, nhap tien khach dua.
7. Bam `Xac nhan & thanh toan`.
8. Doc ma nhan nuoc hien tren POS cho khach.
9. Dang nhap `admin` de xem Dashboard, Doanh thu, Kho va Nhan vien.
