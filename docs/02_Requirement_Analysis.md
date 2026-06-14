# Requirement Analysis

## 1. Nguon yeu cau

Tai lieu nay dua tren:

- Assignment PDF tai `/Users/mac/Antigravity/Brewmaster/docs/Assignment.pdf`.
- Rule project tai `/Users/mac/Antigravity/Brewmaster/.codex/rules/java-desktop-project.md`.
- Huong san pham da chot: coffee shop POS-centered desktop system.
- Cong nghe co dinh do nguoi dung yeu cau.

Ghi chu: rule project cu co nhac SQLite, nhung yeu cau hien tai da khoa PostgreSQL in Docker. Tai lieu nay uu tien yeu cau hien tai.

## 2. Assumptions

- Ung dung desktop chi chay client bang JavaFX; khong co web frontend.
- Client khong ket noi database truc tiep.
- Server chay rieng, co the dong goi Docker backend only.
- PostgreSQL chay bang Docker va la database chinh, du rule cu co nhac SQLite.
- He thong chi phuc vu mot quan cafe don le, khong phai chuoi nhieu chi nhanh.
- Thanh toan chi can ghi nhan phuong thuc thanh toan, khong tich hop cong thanh toan that.
- Inventory cap nhat o muc demo hop ly: tru nguyen lieu theo mon sau khi checkout.

## 2.1. Ranh gioi giai doan tai lieu

- Chi sinh tai lieu product/spec trong `docs/01_Product_Vision.md` den `docs/08_Demo_Script.md`.
- Khong tao Java code, FXML, CSS, SQL schema, Maven module hay Docker runtime file trong giai doan nay.
- Database schema, package structure va socket protocol se duoc thiet ke o giai doan architecture rieng neu duoc phe duyet.
- Cac yeu cau ky thuat trong tai lieu nay la constraint cho giai doan sau, khong phai file implementation da ton tai.

## 3. Cong nghe co dinh

- Java 21
- Maven Multi Module
- JavaFX Client
- TCP Socket Client/Server
- ExecutorService ThreadPool
- PostgreSQL in Docker
- JDBC DAO Pattern
- Service Layer
- DTO Request/Response
- BCrypt
- AES
- CSV Import/Export
- Logback
- Docker Backend Only

## 4. Cong nghe khong su dung

- Spring Boot
- Supabase
- REST API
- Web frontend
- Redis
- Kubernetes
- Microservices

## 5. Yeu cau tu assignment

- Co dang nhap va phan quyen toi thieu Admin/User.
- Co chia lop ro rang, khong viet tat ca trong mot file.
- Co UI desktop bang Swing hoac JavaFX; du an chon JavaFX.
- Co client/server qua socket.
- Server xu ly nghiep vu, database va nhieu client dong thoi.
- Co CRUD cho nhieu doi tuong nghiep vu.
- Co tim kiem, loc, sap xep.
- Co import/export file CSV.
- Co validate du lieu va thong bao loi/thanh cong.
- Co database co quan he, toi thieu 4 bang.
- Khong luu password plain text.
- Co bao mat thong tin co ban.
- Co xu ly da luong bang Thread hoac ThreadPool.

## 6. Functional Requirements

### FR-01: Authentication

- Nguoi dung dang nhap bang username/password.
- Server xac thuc tai khoan bang BCrypt.
- Sau dang nhap, server tra ve thong tin user, role va permission.
- Client hien thi chuc nang theo permission.

### FR-02: Dashboard

- Hien thi doanh thu ngay hien tai.
- Hien thi so order da thanh toan, order dang mo, ban dang su dung.
- Hien thi danh sach san pham ban chay.
- Hien thi canh bao hang sap het.

### FR-03: POS Order

- Nhan vien chon ban.
- Tao order moi cho ban trong.
- Them mon theo danh muc menu.
- Tang/giam so luong mon.
- Them ghi chu cho tung mon hoac cho order.
- Xem tam tinh, giam gia neu co quyen, thue/phi neu can demo.
- Checkout bang tien mat hoac chuyen khoan/card gia lap.
- Sau checkout, doanh thu va ton kho cap nhat.

### FR-04: Table Management

- Quan ly danh sach ban.
- Trang thai ban: available, occupied, reserved, cleaning.
- Doi ban cho order dang mo.
- Gop/tach order co the de future scope, khong bat buoc MVP.

### FR-05: Menu Management

- Tao, sua, xoa hoac vo hieu hoa mon.
- Quan ly danh muc: coffee, tea, juice, food, dessert.
- Quan ly gia, anh/ten hien thi, trang thai dang ban/het hang.
- Tim kiem, loc theo danh muc, sap xep theo ten/gia/trang thai.

### FR-06: Inventory

- Quan ly nguyen lieu co ban: coffee bean, milk, sugar, cup, syrup.
- Hien thi ton hien tai, don vi, nguong canh bao.
- Canh bao low-stock tren Inventory va Dashboard.
- Nhap/xuat CSV danh sach inventory.
- Cap nhat ton kho sau checkout theo cong thuc demo don gian.

### FR-07: Employee Management

- Admin/manager tao va cap nhat tai khoan nhan vien.
- Phan vai tro: Admin, Manager, Staff.
- Khoa/mo khoa tai khoan.
- Reset password theo quy trinh demo.

### FR-08: Reports

- Bao cao doanh thu theo ngay.
- Bao cao order da thanh toan.
- Bao cao mon ban chay.
- Export CSV bao cao doanh thu/order.

### FR-09: Audit va Logging

- Server ghi log request, loi nghiep vu va loi he thong bang Logback.
- Cac thao tac quan trong nhu login fail, checkout, update menu, update inventory nen co log.

## 7. Non Functional Requirements

- UI thao tac POS phai nhanh, it buoc, uu tien button lon va trang thai ro.
- Server phai xu ly nhieu client bang ExecutorService ThreadPool.
- Client khong bi treo khi request lau; thao tac network nen chay ngoai JavaFX Application Thread.
- Request/response phai co DTO ro rang.
- DAO chi chua logic database; Service chua logic nghiep vu.
- Password luu bang BCrypt.
- Thong tin nhay cam co the ma hoa AES neu luu tru can bao mat.
- Loi phai tra ve response co ma loi va message than thien.
- He thong phai de setup cho demo bang Maven va Docker.

## 8. Out of Scope

- Dat hang online.
- QR order cho khach.
- Tich hop may in hoa don that.
- Tich hop cong thanh toan that.
- Chuong trinh khuyen mai phuc tap.
- Quan ly nhieu chi nhanh.
- Loyalty/membership nang cao.
- Realtime kitchen display rieng.
- Mobile app.
- Web admin.

## 9. Highlands-Style MVP Update

Huong hien tai cua san pham la POS tai quay theo mo hinh Highlands Coffee:

- Khach goi mon va thanh toan tai quay.
- He thong tao ma nhan nuoc ngan gon cho don mang di hoac ngoi tu do.
- Ban khong con la buoc bat buoc; chi dung khi chon "Phuc vu tai ban".
- POS gom tao don va thanh toan trong mot luong thao tac.
- Man hinh Payment duoc chuyen thanh "Doanh thu & lich su thanh toan", khong con la noi xu ly thanh toan chinh.
- Staff can xem menu de ban hang nhung khong duoc sua gia, sua mon, sua kho hoac quan ly nhan vien.

## 10. Success Criteria

- Co the demo mot nhan vien dang nhap, tao don tai quay, them mon, thanh toan va lay ma nhan nuoc.
- Dashboard thay doi theo order da thanh toan.
- Inventory hien canh bao low-stock.
- Admin thay duoc cac man hinh quan ly ma Staff bi gioi han.
- Tai lieu nay du chi tiet de sang giai doan architecture va implementation ma khong can them cong nghe.
