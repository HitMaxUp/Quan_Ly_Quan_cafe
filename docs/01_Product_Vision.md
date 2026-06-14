# BrewMaster Cafe Management System - Product Vision

## 1. Dinh huong san pham

BrewMaster la he thong quan ly quan cafe tren desktop, lay man hinh POS lam trung tam. San pham duoc thiet ke cho nhan vien quan cafe thao tac nhanh trong gio ban hang, dong thoi giup quan ly theo doi doanh thu, don hang, ban, hang ton va nhan su.

Huong tiep can cua du an khong phai la mot ung dung CRUD don gian. BrewMaster can tao cam giac nhu mot san pham POS thuong mai thu nho: nhanh, ro rang, de demo, co phan quyen, co dashboard, co luong order den thanh toan va co cap nhat ton kho/doanh thu sau moi giao dich.

## 2. Muc tieu san pham

- Cho phep nhan vien chon ban, tao order, them mon, dieu chinh so luong, ap dung ghi chu va thanh toan.
- Cho phep quan ly/admin theo doi tinh hinh kinh doanh qua dashboard va bao cao.
- Cho phep quan ly menu, ban, kho, nhan vien va phan quyen tai khoan.
- Dam bao du an dap ung yeu cau Java Desktop: JavaFX client, TCP socket client/server, server da luong, DAO, service layer, database, ma hoa mat khau va import/export CSV.
- Giu pham vi vua suc do an dai hoc, de cai dat, de test, de trinh bay.

## 2.1. Ranh gioi giai doan hien tai

Giai doan nay chi tao tai lieu san pham trong `docs/01` den `docs/08`. Chua tao Java code, chua tao database schema, chua tao Maven modules va chua implement bat ky logic nao. Cac tai lieu nay la co so de duyet product/spec truoc khi sang kien truc va implementation.

## 3. Nguoi dung muc tieu

- Nhan vien thu ngan/barista lam viec truc tiep tai quay.
- Quan ly cua hang can xem doanh thu, quan ly menu, ton kho va nhan vien.
- Admin he thong can cau hinh tai khoan, vai tro va du lieu nen.

## 4. Gia tri cot loi

- Toc do thao tac: POS phai uu tien nhap order nhanh hon trang tri phuc tap.
- Do ro rang: moi trang thai quan trong nhu ban dang dung, order chua thanh toan, hang sap het phai nhin thay ngay.
- Tin cay: server xu ly nghiep vu, database luu tru tap trung, client khong truy cap database truc tiep.
- Bao mat vua du: dang nhap, phan quyen, BCrypt cho password, AES cho thong tin nhay cam neu can luu tru.
- De demo: co luong demo lien mach tu login den order, thanh toan, dashboard va ton kho.

## 5. Luong san pham cot loi

Khach vao quan -> nhan vien chon ban -> tao order -> them do uong/do an -> xac nhan che bien -> thanh toan -> doanh thu, lich su order va ton kho duoc cap nhat.

## 6. Dinh vi demo

Man hinh demo chinh la POS Order. Dashboard, menu, ban, kho, nhan vien va bao cao dong vai tro bo tro de chung minh san pham co day du vong doi van hanh cua quan cafe.

## 7. Nguyen tac pham vi

- Lam tot it chuc nang quan trong thay vi lam nhieu chuc nang mong.
- Uu tien tinh nang co the demo truc tiep.
- Khong them cong nghe ngoai yeu cau.
- Khong bien du an thanh ERP, CRM hay he thong chuoi cua hang.

## 8. Tieu chi thanh cong

- Nguoi xem co the hieu ngay day la POS quan cafe, khong phai app quan ly bang du lieu chung chung.
- Luong tao order va thanh toan hoat dong ro rang ve mat thiet ke.
- Moi module co ly do ton tai trong van hanh quan cafe.
- Tai lieu san pham du ro de sang giai doan thiet ke kien truc va lap trinh.
