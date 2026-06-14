# ERD

## 1. Muc tieu

ERD nay mo ta mo hinh du lieu cho BrewMaster theo huong POS-centered desktop system. JavaFX client khong truy cap database truc tiep; moi thay doi du lieu di qua TCP socket den server, sau do server goi Service va DAO de lam viec voi PostgreSQL.

## 2. Bang bat buoc

Theo yeu cau kien truc, database phai co toi thieu cac bang:

- `users`
- `employees`
- `menu_items`
- `cafe_tables`
- `orders`
- `order_items`
- `ingredients`
- `inventory_logs`
- `audit_logs`

De inventory deduction sau checkout co co so du lieu ro rang, tai lieu de xuat them bang ho tro:

- `menu_item_ingredients`

Neu can cat scope, `menu_item_ingredients` co the implement don gian sau; tuy nhien ve mat kien truc, no giup tranh hard-code cong thuc tru kho trong Java.

## 3. ERD Tong Quan

```mermaid
erDiagram
    users ||--o| employees : "account_for"
    users ||--o{ audit_logs : "performs"

    employees ||--o{ orders : "creates"
    cafe_tables ||--o{ orders : "assigned_to"

    orders ||--|{ order_items : "contains"
    menu_items ||--o{ order_items : "sold_as"

    menu_items ||--o{ menu_item_ingredients : "uses"
    ingredients ||--o{ menu_item_ingredients : "recipe_component"

    ingredients ||--o{ inventory_logs : "stock_movement"
    users ||--o{ inventory_logs : "adjusted_by"

    users {
        bigint id PK
        varchar username UK
        varchar password_hash
        varchar role
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    employees {
        bigint id PK
        bigint user_id FK
        varchar full_name
        varchar phone_encrypted
        varchar email_encrypted
        varchar position
        date hire_date
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    menu_items {
        bigint id PK
        varchar name
        varchar category
        numeric price
        varchar status
        text description
        timestamp created_at
        timestamp updated_at
    }

    cafe_tables {
        bigint id PK
        varchar table_code UK
        int seat_count
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    orders {
        bigint id PK
        varchar order_no UK
        bigint table_id FK
        bigint employee_id FK
        varchar status
        numeric subtotal_amount
        numeric discount_amount
        numeric total_amount
        varchar payment_method
        timestamp paid_at
        timestamp created_at
        timestamp updated_at
    }

    order_items {
        bigint id PK
        bigint order_id FK
        bigint menu_item_id FK
        varchar item_name_snapshot
        numeric unit_price_snapshot
        int quantity
        numeric line_total
        text note
        timestamp created_at
    }

    ingredients {
        bigint id PK
        varchar name
        varchar unit
        numeric quantity_on_hand
        numeric low_stock_threshold
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    menu_item_ingredients {
        bigint id PK
        bigint menu_item_id FK
        bigint ingredient_id FK
        numeric quantity_required
    }

    inventory_logs {
        bigint id PK
        bigint ingredient_id FK
        bigint user_id FK
        bigint order_id FK
        varchar movement_type
        numeric quantity_change
        numeric quantity_after
        text reason
        timestamp created_at
    }

    audit_logs {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar entity_type
        bigint entity_id
        varchar result
        text details
        timestamp created_at
    }
```

## 4. Quan He Chinh

| Quan he | Cardinality | Ly do |
|---|---|---|
| `users` -> `employees` | 1 -> 0..1 | Mot account co the gan voi mot ho so nhan vien; admin system co the khong can employee profile day du |
| `employees` -> `orders` | 1 -> many | Nhan vien tao nhieu order |
| `cafe_tables` -> `orders` | 1 -> many | Mot ban co nhieu order theo thoi gian; tai mot thoi diem chi nen co toi da mot order OPEN |
| `orders` -> `order_items` | 1 -> many | Mot order co nhieu dong mon |
| `menu_items` -> `order_items` | 1 -> many | Mon menu duoc ban nhieu lan |
| `menu_items` -> `menu_item_ingredients` | 1 -> many | Mot mon co nhieu nguyen lieu |
| `ingredients` -> `inventory_logs` | 1 -> many | Moi thay doi ton kho duoc ghi log |
| `users` -> `audit_logs` | 1 -> many | Moi hanh dong quan trong gan voi user |

## 5. Trang Thai Du Kien

### User Status

- `ACTIVE`
- `LOCKED`
- `INACTIVE`

### Role

- `ADMIN`
- `MANAGER`
- `STAFF`

### Table Status

- `AVAILABLE`
- `OCCUPIED`
- `RESERVED`
- `CLEANING`

### Order Status

- `OPEN`
- `PAID`
- `CANCELLED`

### Inventory Movement Type

- `IMPORT`
- `ADJUSTMENT`
- `SALE_DEDUCTION`
- `WASTE`

## 6. Invariants Can Bao Ve

- `users.username` la duy nhat.
- `orders.order_no` la duy nhat.
- `cafe_tables.table_code` la duy nhat.
- `order_items.quantity` phai lon hon 0.
- `menu_items.price` phai >= 0.
- `ingredients.quantity_on_hand` khong duoc am sau checkout neu ap dung rule strict.
- `orders.status = PAID` phai co `payment_method`, `paid_at` va `total_amount`.
- Mot table khong nen co hon mot `orders.status = OPEN` tai cung thoi diem.

## 7. Nguon Chinh Thuc

- PostgreSQL constraints: https://www.postgresql.org/docs/18/ddl-constraints.html
- PostgreSQL transactions: https://www.postgresql.org/docs/current/tutorial-transactions.html
- PostgreSQL COMMIT/ROLLBACK behavior: https://www.postgresql.org/docs/current/sql-commit.html
