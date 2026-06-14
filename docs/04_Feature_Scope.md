# Feature Scope

## 1. Nguyen tac chia scope

BrewMaster duoc chia thanh MVP, Should Have va Future Scope. Muc tieu la hoan thanh mot san pham demo chac chan, khong mo rong qua muc cho do an Java Desktop.

## 2. MVP - Bat buoc cho demo

### Authentication

- Login/logout.
- Role Admin/Manager/Staff.
- BCrypt password.
- Permission check o server.

### POS Order

- Chon ban.
- Tao order.
- Them mon theo category.
- Sua so luong.
- Ghi chu item/order.
- Checkout order.
- Cap nhat doanh thu va inventory sau checkout.

### Dashboard

- Doanh thu hom nay.
- So order da thanh toan.
- So ban dang su dung.
- Low-stock alerts.
- Top selling items.

### Menu Management

- CRUD menu item.
- Category.
- Price.
- Active/inactive.
- Search/filter/sort.

### Table Management

- CRUD table.
- Trang thai ban.
- Gan order vao ban.

### Inventory

- CRUD inventory item.
- Quantity, unit, low-stock threshold.
- Low-stock warning.
- CSV import/export.

### Employee Management

- CRUD employee/user.
- Role assignment.
- Active/locked status.

### Reports

- Revenue by day.
- Order list.
- Top items.
- CSV export.

## 3. Should Have - Neu con thoi gian

- Discount co permission.
- Void order voi ly do.
- Shift summary cho nhan vien.
- Print receipt dang text/PDF gia lap.
- Dark mode toggle.
- Basic audit log viewer cho Admin.
- Ingredient recipe mapping don gian cho menu item.

## 4. Could Have - Khong uu tien

- Table reservation.
- Split bill.
- Merge table/order.
- Customer profile.
- Loyalty points.
- Kitchen status: pending/preparing/ready/served.
- Multi-language UI.

## 5. Won't Have Trong Pham Vi Do An

- Spring Boot backend.
- REST API.
- Web frontend.
- Mobile app.
- Supabase.
- Redis cache.
- Kubernetes.
- Microservices.
- Online ordering.
- Payment gateway.
- Multi-branch operations.

## 6. Module Scope Chi Tiet

| Module | MVP scope | Ghi chu |
|---|---|---|
| Auth | Login, logout, role, BCrypt | Bat buoc theo assignment |
| POS | Order flow end-to-end | Man hinh demo chinh |
| Dashboard | KPI va alert | Chua can chart phuc tap |
| Menu | CRUD, search/filter/sort | Can du dep de POS dung du lieu that |
| Tables | CRUD va status | Giup POS co ngu canh cafe |
| Inventory | CRUD, low-stock, CSV | Can lien ket sau checkout o muc demo |
| Employees | CRUD user, role | The hien permission |
| Reports | Revenue/order/top items, CSV | Phuc vu demo sau checkout |
| Logging | Logback server logs | Khong can UI phuc tap |

## 7. Data Objects Du Kien

Chua tao database schema o giai doan nay. Danh sach duoi day chi la cac nhom du lieu nghiep vu can duoc tinh den khi thiet ke kien truc sau nay, khong phai dinh nghia table/column:

- User/Employee
- Role/Permission
- Table
- Menu Category
- Menu Item
- Order
- Order Item
- Payment
- Inventory Item
- Inventory Transaction
- Audit Log

## 8. Ranh Gioi Chat Luong

Lam MVP du sau:

- Moi man hinh co action ro rang.
- Moi thao tac co validate.
- Loi hien thi de hieu.
- Khong co thao tac client goi database truc tiep.
- Khong phu thuoc network ngoai Docker/PostgreSQL local.
