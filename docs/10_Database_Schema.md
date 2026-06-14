# Database Schema

## 1. Muc tieu

Tai lieu nay dinh nghia schema logic cho PostgreSQL. Day la tai lieu kien truc, chua sua file `database/init.sql` va chua tao migration.

PostgreSQL chay trong Docker. Server backend la thanh phan duy nhat duoc phep ket noi database qua JDBC DAO. JavaFX client khong co JDBC dependency va khong biet connection string.

## 2. Naming Convention

- Table: snake_case, plural noun, vi du `menu_items`.
- Primary key: `id BIGSERIAL`.
- Foreign key: `{entity}_id`, vi du `order_id`.
- Money: `NUMERIC(12,2)`.
- Quantity: `NUMERIC(12,3)` cho nguyen lieu, `INTEGER` cho item quantity.
- Timestamp: `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`.
- Status/role: `VARCHAR`, validate trong Service va co the them `CHECK` constraint khi implement.

## 3. Tables

### 3.1 `users`

Luu tai khoan dang nhap va phan quyen.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | User id |
| `username` | `VARCHAR(50)` | UNIQUE, NOT NULL | Login name |
| `password_hash` | `VARCHAR(255)` | NOT NULL | BCrypt hash, khong luu password plain text |
| `role` | `VARCHAR(20)` | NOT NULL | ADMIN, MANAGER, STAFF |
| `status` | `VARCHAR(20)` | NOT NULL | ACTIVE, LOCKED, INACTIVE |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

Indexes:

- Unique index on `username`.
- Optional index on `role`, `status`.

### 3.2 `employees`

Luu thong tin nhan vien. Phone/email ma hoa AES truoc khi luu.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Employee id |
| `user_id` | `BIGINT` | FK -> `users.id`, UNIQUE, nullable | Account lien ket |
| `full_name` | `VARCHAR(120)` | NOT NULL | Ten nhan vien |
| `phone_encrypted` | `TEXT` | nullable | AES-GCM ciphertext |
| `email_encrypted` | `TEXT` | nullable | AES-GCM ciphertext |
| `position` | `VARCHAR(80)` | nullable | Cashier, Barista, Manager |
| `hire_date` | `DATE` | nullable | Ngay vao lam |
| `status` | `VARCHAR(20)` | NOT NULL | ACTIVE, INACTIVE |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

### 3.3 `menu_items`

Luu menu ban hang.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Menu item id |
| `name` | `VARCHAR(120)` | NOT NULL | Ten mon |
| `category` | `VARCHAR(50)` | NOT NULL | COFFEE, TEA, FOOD, DESSERT |
| `price` | `NUMERIC(12,2)` | NOT NULL, >= 0 | Gia hien tai |
| `status` | `VARCHAR(20)` | NOT NULL | ACTIVE, INACTIVE, OUT_OF_STOCK |
| `description` | `TEXT` | nullable | Mo ta |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

Indexes:

- Index on `category`.
- Index on `status`.
- Optional search index on lower-case `name`.

### 3.4 `cafe_tables`

Luu ban trong quan.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Table id |
| `table_code` | `VARCHAR(20)` | UNIQUE, NOT NULL | T01, T02 |
| `seat_count` | `INTEGER` | NOT NULL, > 0 | So ghe |
| `status` | `VARCHAR(20)` | NOT NULL | AVAILABLE, OCCUPIED, RESERVED, CLEANING |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

### 3.5 `orders`

Luu order header va payment summary. Khong tao bang `payments` rieng de giu scope vua suc; payment field nam tren order.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Order id |
| `order_no` | `VARCHAR(40)` | UNIQUE, NOT NULL | Ma order hien thi |
| `table_id` | `BIGINT` | FK -> `cafe_tables.id` | Ban |
| `employee_id` | `BIGINT` | FK -> `employees.id` | Nhan vien tao |
| `status` | `VARCHAR(20)` | NOT NULL | OPEN, PAID, CANCELLED |
| `subtotal_amount` | `NUMERIC(12,2)` | NOT NULL | Tong truoc discount |
| `discount_amount` | `NUMERIC(12,2)` | NOT NULL | Discount |
| `total_amount` | `NUMERIC(12,2)` | NOT NULL | Thanh tien |
| `payment_method` | `VARCHAR(20)` | nullable | CASH, CARD, TRANSFER |
| `paid_at` | `TIMESTAMP` | nullable | Time paid |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

Indexes:

- Unique index on `order_no`.
- Index on `status`.
- Index on `created_at`.
- Index on `table_id`.

Important constraint:

- Partial unique index nen duoc them khi implement: one OPEN order per `table_id`.

### 3.6 `order_items`

Luu cac dong mon trong order. Ten/gia duoc snapshot de lich su order khong thay doi khi menu thay doi sau nay.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Order item id |
| `order_id` | `BIGINT` | FK -> `orders.id` | Parent order |
| `menu_item_id` | `BIGINT` | FK -> `menu_items.id` | Menu item |
| `item_name_snapshot` | `VARCHAR(120)` | NOT NULL | Ten tai thoi diem ban |
| `unit_price_snapshot` | `NUMERIC(12,2)` | NOT NULL | Gia tai thoi diem ban |
| `quantity` | `INTEGER` | NOT NULL, > 0 | So luong |
| `line_total` | `NUMERIC(12,2)` | NOT NULL | unit price * quantity |
| `note` | `TEXT` | nullable | Ghi chu pha che |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |

### 3.7 `ingredients`

Luu ton kho nguyen lieu.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Ingredient id |
| `name` | `VARCHAR(120)` | UNIQUE, NOT NULL | Milk, Beans, Cups |
| `unit` | `VARCHAR(20)` | NOT NULL | ml, g, pcs |
| `quantity_on_hand` | `NUMERIC(12,3)` | NOT NULL | Ton hien tai |
| `low_stock_threshold` | `NUMERIC(12,3)` | NOT NULL | Nguong canh bao |
| `status` | `VARCHAR(20)` | NOT NULL | ACTIVE, INACTIVE |
| `created_at` | `TIMESTAMP` | NOT NULL | Created time |
| `updated_at` | `TIMESTAMP` | NOT NULL | Updated time |

### 3.8 `menu_item_ingredients`

Bang ho tro cong thuc tru kho.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Recipe row id |
| `menu_item_id` | `BIGINT` | FK -> `menu_items.id` | Mon |
| `ingredient_id` | `BIGINT` | FK -> `ingredients.id` | Nguyen lieu |
| `quantity_required` | `NUMERIC(12,3)` | NOT NULL, > 0 | Luong tru cho 1 item |

Unique:

- `menu_item_id`, `ingredient_id`.

### 3.9 `inventory_logs`

Luu lich su thay doi ton kho.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Log id |
| `ingredient_id` | `BIGINT` | FK -> `ingredients.id` | Ingredient |
| `user_id` | `BIGINT` | FK -> `users.id` | Actor |
| `order_id` | `BIGINT` | FK -> `orders.id`, nullable | Neu tru kho do ban hang |
| `movement_type` | `VARCHAR(30)` | NOT NULL | IMPORT, ADJUSTMENT, SALE_DEDUCTION, WASTE |
| `quantity_change` | `NUMERIC(12,3)` | NOT NULL | Am khi tru, duong khi nhap |
| `quantity_after` | `NUMERIC(12,3)` | NOT NULL | Ton sau thay doi |
| `reason` | `TEXT` | nullable | Ly do |
| `created_at` | `TIMESTAMP` | NOT NULL | Time |

### 3.10 `audit_logs`

Luu hanh dong quan trong de debug va demo tinh chuyen nghiep.

| Column | Type | Constraint | Note |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | Audit id |
| `user_id` | `BIGINT` | FK -> `users.id`, nullable | Actor |
| `action` | `VARCHAR(80)` | NOT NULL | LOGIN, CHECKOUT_ORDER, UPDATE_MENU |
| `entity_type` | `VARCHAR(80)` | nullable | ORDER, MENU_ITEM |
| `entity_id` | `BIGINT` | nullable | Target id |
| `result` | `VARCHAR(20)` | NOT NULL | SUCCESS, FAILED, DENIED |
| `details` | `TEXT` | nullable | Safe details, khong log password |
| `created_at` | `TIMESTAMP` | NOT NULL | Time |

## 4. Transaction Boundaries

### Create Order Transaction

Trong mot transaction:

1. Kiem tra permission `ORDER_CREATE`.
2. Kiem tra table ton tai va khong co order OPEN.
3. Insert `orders` status OPEN.
4. Insert `order_items`.
5. Update `cafe_tables.status = OCCUPIED`.
6. Insert `audit_logs`.
7. Commit.

Rollback neu bat ky buoc nao loi.

### Checkout Transaction

Trong mot transaction:

1. Kiem tra permission `ORDER_CHECKOUT`.
2. Lock/read order OPEN va order_items.
3. Tinh subtotal/discount/total o server.
4. Kiem tra inventory theo `menu_item_ingredients`.
5. Update `ingredients.quantity_on_hand`.
6. Insert `inventory_logs` cho tung ingredient bi tru.
7. Update `orders.status = PAID`, payment fields, paid_at.
8. Update `cafe_tables.status = AVAILABLE`.
9. Insert `audit_logs`.
10. Commit.

Rollback neu inventory khong du, payment invalid hoac database error.

## 5. CSV Import/Export Mapping

| CSV Flow | Tables | Note |
|---|---|---|
| Menu import | `menu_items` | Validate name/category/price/status |
| Inventory import | `ingredients`, `inventory_logs` | Import co the tao ADJUSTMENT log |
| Reports export | `orders`, `order_items` | Read-only export |
| Employee export | `employees`, `users` | Chi Admin; phone/email nen decrypt tai server neu duoc phep |

## 6. Seed Data Direction

Giai doan implementation sau se dung:

- `database/init.sql`: tao schema, constraints, indexes va optional helper seed user role constants neu can.
- `database/seed.sql`: tao du lieu demo nhu users, employees, cafe tables, menu items, ingredients va mot vai recipe rows.

Seed data can phuc vu demo trong `docs/08_Demo_Script.md`:

- 3 demo accounts: admin, manager, staff.
- 8-12 cafe tables.
- 10-20 menu items.
- 5-8 ingredients, trong do co it nhat 1 low-stock item.
- Recipe mapping du don gian de checkout co the tru kho.

Khong ghi password plain text vao tai lieu nop. Seed file khi implement chi nen luu BCrypt hash hoac password demo local duoc recreate bang script rieng neu can.

## 7. Schema Rules

- Khong cascade delete order history.
- Xoa menu item nen la soft delete/status INACTIVE.
- Xoa employee nen la status INACTIVE, khong xoa user/order history.
- `order_items` giu snapshot de bao cao on dinh.
- Audit log khong luu password, raw AES key, token, stack trace day du.

## 8. Highlands-Style Schema Update

Bang `orders` bo sung cac truong phuc vu POS tai quay:

- `order_type`: `TAKEAWAY`, `DINE_IN_FREE_SEATING`, `TABLE_SERVICE`.
- `pickup_number`: ma nhan nuoc cho don khong can ban.
- `table_id`: nullable; chi bat buoc ve nghiep vu khi `order_type = TABLE_SERVICE`.
- `cashier_id`: user xu ly tai quay.
- `payment_status`: `UNPAID`, `PAID`, `REFUNDED`.

Bang `payments.status` dung `PAID` va `REFUNDED` cho MVP. Thanh toan that voi gateway nam ngoai scope.

## 9. Nguon Chinh Thuc

- PostgreSQL constraints: https://www.postgresql.org/docs/18/ddl-constraints.html
- PostgreSQL transactions: https://www.postgresql.org/docs/current/tutorial-transactions.html
- JDBC `Connection` transaction API: https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Connection.html
