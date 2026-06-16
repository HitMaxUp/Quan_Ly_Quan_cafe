CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'MANAGER', 'STAFF')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'LOCKED', 'INACTIVE')),
    failed_login_attempts INTEGER NOT NULL DEFAULT 0 CHECK (failed_login_attempts >= 0),
    locked_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE users ADD COLUMN IF NOT EXISTS failed_login_attempts INTEGER NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP;
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_failed_login_attempts_check;
ALTER TABLE users ADD CONSTRAINT users_failed_login_attempts_check CHECK (failed_login_attempts >= 0);
CREATE INDEX IF NOT EXISTS idx_users_status ON users(status);
CREATE INDEX IF NOT EXISTS idx_users_locked_until ON users(locked_until);

CREATE TABLE IF NOT EXISTS employees (
    id BIGSERIAL PRIMARY KEY,
    employee_code VARCHAR(20) UNIQUE,
    user_id BIGINT UNIQUE NOT NULL REFERENCES users(id),
    full_name VARCHAR(120) NOT NULL,
    phone_encrypted TEXT,
    email_encrypted TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE employees ADD COLUMN IF NOT EXISTS employee_code VARCHAR(20);
WITH numbered_employees AS (
    SELECT id, 'EMP' || lpad(ROW_NUMBER() OVER (ORDER BY id)::TEXT, 3, '0') AS generated_code
    FROM employees
)
UPDATE employees
SET employee_code = numbered_employees.generated_code
FROM numbered_employees
WHERE employees.id = numbered_employees.id
  AND (employees.employee_code IS NULL OR TRIM(employees.employee_code) = '');
ALTER TABLE employees ALTER COLUMN employee_code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_employees_code_unique ON employees(employee_code);
CREATE INDEX IF NOT EXISTS idx_employees_full_name ON employees(full_name);

CREATE TABLE IF NOT EXISTS menu_items (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE,
    name VARCHAR(120) UNIQUE NOT NULL,
    category VARCHAR(60) NOT NULL,
    price NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS code VARCHAR(20);
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
UPDATE menu_items
SET code = 'MI' || lpad(id::TEXT, 4, '0')
WHERE code IS NULL OR TRIM(code) = '';
ALTER TABLE menu_items ALTER COLUMN code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_menu_items_code_unique ON menu_items(code);
CREATE INDEX IF NOT EXISTS idx_menu_items_category ON menu_items(category);
CREATE INDEX IF NOT EXISTS idx_menu_items_status ON menu_items(status);
CREATE INDEX IF NOT EXISTS idx_menu_items_deleted_at ON menu_items(deleted_at);
CREATE INDEX IF NOT EXISTS idx_menu_items_name ON menu_items(name);
CREATE INDEX IF NOT EXISTS idx_menu_items_code ON menu_items(code);

CREATE OR REPLACE VIEW products AS
SELECT
    id,
    code,
    name,
    category,
    price,
    description,
    status,
    created_at,
    updated_at
FROM menu_items;

CREATE TABLE IF NOT EXISTS cafe_tables (
    id BIGSERIAL PRIMARY KEY,
    table_code VARCHAR(20) UNIQUE,
    table_name VARCHAR(50) UNIQUE NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'RESERVED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE cafe_tables ADD COLUMN IF NOT EXISTS table_code VARCHAR(20);
ALTER TABLE cafe_tables ADD COLUMN IF NOT EXISTS table_name VARCHAR(50);
ALTER TABLE cafe_tables ADD COLUMN IF NOT EXISTS capacity INTEGER;
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'cafe_tables' AND column_name = 'table_code'
    ) THEN
        UPDATE cafe_tables
        SET table_name = COALESCE(table_name, table_code, 'Table ' || id::TEXT)
        WHERE table_name IS NULL;
    ELSE
        UPDATE cafe_tables
        SET table_name = COALESCE(table_name, 'Table ' || id::TEXT)
        WHERE table_name IS NULL;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'cafe_tables' AND column_name = 'seat_count'
    ) THEN
        UPDATE cafe_tables
        SET capacity = COALESCE(capacity, seat_count, 2)
        WHERE capacity IS NULL;
    ELSE
        UPDATE cafe_tables
        SET capacity = COALESCE(capacity, 2)
        WHERE capacity IS NULL;
    END IF;
END $$;
WITH numbered_tables AS (
    SELECT id, 'TB' || lpad(ROW_NUMBER() OVER (ORDER BY id)::TEXT, 3, '0') AS generated_code
    FROM cafe_tables
)
UPDATE cafe_tables
SET table_code = numbered_tables.generated_code
FROM numbered_tables
WHERE cafe_tables.id = numbered_tables.id
  AND (cafe_tables.table_code IS NULL OR TRIM(cafe_tables.table_code) = '');
ALTER TABLE cafe_tables ALTER COLUMN table_code SET NOT NULL;
ALTER TABLE cafe_tables ALTER COLUMN table_name SET NOT NULL;
ALTER TABLE cafe_tables ALTER COLUMN capacity SET NOT NULL;
ALTER TABLE cafe_tables DROP CONSTRAINT IF EXISTS cafe_tables_capacity_check;
ALTER TABLE cafe_tables ADD CONSTRAINT cafe_tables_capacity_check CHECK (capacity > 0);
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'cafe_tables' AND column_name = 'seat_count'
    ) THEN
        ALTER TABLE cafe_tables ALTER COLUMN seat_count DROP NOT NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_cafe_tables_status ON cafe_tables(status);
CREATE UNIQUE INDEX IF NOT EXISTS idx_cafe_tables_code_unique ON cafe_tables(table_code);
CREATE INDEX IF NOT EXISTS idx_cafe_tables_name ON cafe_tables(table_name);

CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    order_type VARCHAR(30) NOT NULL DEFAULT 'TAKEAWAY' CHECK (order_type IN ('TAKEAWAY', 'DINE_IN_FREE_SEATING', 'TABLE_SERVICE')),
    pickup_number VARCHAR(20),
    table_id BIGINT REFERENCES cafe_tables(id),
    user_id BIGINT REFERENCES users(id),
    cashier_id BIGINT REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'PAID', 'CANCELLED')),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' CHECK (payment_status IN ('UNPAID', 'PAID', 'REFUNDED')),
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0),
    payment_method VARCHAR(20) CHECK (payment_method IS NULL OR payment_method IN ('CASH', 'CARD')),
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE orders ADD COLUMN IF NOT EXISTS order_type VARCHAR(30);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS pickup_number VARCHAR(20);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS user_id BIGINT REFERENCES users(id);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS cashier_id BIGINT REFERENCES users(id);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_status VARCHAR(20);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS total_amount NUMERIC(12, 2);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS payment_method VARCHAR(20);
ALTER TABLE orders ADD COLUMN IF NOT EXISTS paid_at TIMESTAMP;
UPDATE orders
SET status = 'OPEN'
WHERE status = 'SAVED';
UPDATE orders
SET order_type = CASE WHEN table_id IS NULL THEN 'TAKEAWAY' ELSE 'TABLE_SERVICE' END
WHERE order_type IS NULL OR TRIM(order_type) = '';
UPDATE orders
SET payment_status = CASE WHEN status = 'PAID' THEN 'PAID' ELSE 'UNPAID' END
WHERE payment_status IS NULL OR TRIM(payment_status) = '';
UPDATE orders
SET cashier_id = COALESCE(cashier_id, user_id)
WHERE cashier_id IS NULL;
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'subtotal_amount'
    ) THEN
        UPDATE orders
        SET total_amount = COALESCE(total_amount, subtotal_amount, 0)
        WHERE total_amount IS NULL;
    ELSE
        UPDATE orders
        SET total_amount = COALESCE(total_amount, 0)
        WHERE total_amount IS NULL;
    END IF;
END $$;
ALTER TABLE orders ALTER COLUMN table_id DROP NOT NULL;
ALTER TABLE orders ALTER COLUMN order_type SET NOT NULL;
ALTER TABLE orders ALTER COLUMN order_type SET DEFAULT 'TAKEAWAY';
ALTER TABLE orders ALTER COLUMN status SET DEFAULT 'OPEN';
ALTER TABLE orders ALTER COLUMN payment_status SET NOT NULL;
ALTER TABLE orders ALTER COLUMN payment_status SET DEFAULT 'UNPAID';
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_status_check;
ALTER TABLE orders ADD CONSTRAINT orders_status_check CHECK (status IN ('OPEN', 'PAID', 'CANCELLED'));
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_payment_status_check;
ALTER TABLE orders ADD CONSTRAINT orders_payment_status_check CHECK (payment_status IN ('UNPAID', 'PAID', 'REFUNDED'));
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_order_type_check;
ALTER TABLE orders ADD CONSTRAINT orders_order_type_check CHECK (order_type IN ('TAKEAWAY', 'DINE_IN_FREE_SEATING', 'TABLE_SERVICE'));
ALTER TABLE orders ALTER COLUMN total_amount SET NOT NULL;
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_total_amount_check;
ALTER TABLE orders ADD CONSTRAINT orders_total_amount_check CHECK (total_amount >= 0);
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'order_no'
    ) THEN
        ALTER TABLE orders ALTER COLUMN order_no DROP NOT NULL;
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'employee_id'
    ) THEN
        ALTER TABLE orders ALTER COLUMN employee_id DROP NOT NULL;
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id),
    item_name VARCHAR(120) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    line_total NUMERIC(12, 2) NOT NULL CHECK (line_total >= 0)
);

ALTER TABLE order_items ADD COLUMN IF NOT EXISTS item_name VARCHAR(120);
ALTER TABLE order_items ADD COLUMN IF NOT EXISTS unit_price NUMERIC(12, 2);
ALTER TABLE order_items ADD COLUMN IF NOT EXISTS line_total NUMERIC(12, 2);
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'order_items' AND column_name = 'item_name_snapshot'
    ) THEN
        UPDATE order_items
        SET item_name = COALESCE(item_name, item_name_snapshot, 'Menu Item ' || menu_item_id::TEXT)
        WHERE item_name IS NULL;
    ELSE
        UPDATE order_items
        SET item_name = COALESCE(item_name, 'Menu Item ' || menu_item_id::TEXT)
        WHERE item_name IS NULL;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'order_items' AND column_name = 'unit_price_snapshot'
    ) THEN
        UPDATE order_items
        SET unit_price = COALESCE(unit_price, unit_price_snapshot, 0)
        WHERE unit_price IS NULL;
    ELSE
        UPDATE order_items
        SET unit_price = COALESCE(unit_price, 0)
        WHERE unit_price IS NULL;
    END IF;
END $$;
UPDATE order_items
SET line_total = COALESCE(line_total, unit_price * quantity, 0)
WHERE line_total IS NULL;
ALTER TABLE order_items ALTER COLUMN item_name SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN unit_price SET NOT NULL;
ALTER TABLE order_items ALTER COLUMN line_total SET NOT NULL;
ALTER TABLE order_items DROP CONSTRAINT IF EXISTS order_items_unit_price_check;
ALTER TABLE order_items ADD CONSTRAINT order_items_unit_price_check CHECK (unit_price >= 0);
ALTER TABLE order_items DROP CONSTRAINT IF EXISTS order_items_line_total_check;
ALTER TABLE order_items ADD CONSTRAINT order_items_line_total_check CHECK (line_total >= 0);
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'order_items' AND column_name = 'item_name_snapshot'
    ) THEN
        ALTER TABLE order_items ALTER COLUMN item_name_snapshot DROP NOT NULL;
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'order_items' AND column_name = 'unit_price_snapshot'
    ) THEN
        ALTER TABLE order_items ALTER COLUMN unit_price_snapshot DROP NOT NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_orders_table_id ON orders(table_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_pickup_number ON orders(pickup_number);
DROP INDEX IF EXISTS idx_orders_one_saved_per_table;
CREATE UNIQUE INDEX IF NOT EXISTS idx_orders_one_open_per_table
ON orders(table_id)
WHERE status = 'OPEN' AND table_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);

CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    user_id BIGINT REFERENCES users(id),
    payment_method VARCHAR(20) NOT NULL CHECK (payment_method IN ('CASH', 'CARD')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PAID', 'REFUNDED')),
    amount NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    change_amount NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (change_amount >= 0),
    simulated_card_reference VARCHAR(80),
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE payments DROP CONSTRAINT IF EXISTS payments_status_check;
UPDATE payments
SET status = 'PAID'
WHERE status = 'COMPLETED';
ALTER TABLE payments ADD CONSTRAINT payments_status_check CHECK (status IN ('PAID', 'REFUNDED'));

CREATE TABLE IF NOT EXISTS ingredients (
    id BIGSERIAL PRIMARY KEY,
    ingredient_code VARCHAR(20) UNIQUE,
    name VARCHAR(120) UNIQUE NOT NULL,
    unit VARCHAR(20) NOT NULL,
    quantity_on_hand NUMERIC(12, 3) NOT NULL DEFAULT 0 CHECK (quantity_on_hand >= 0),
    low_stock_threshold NUMERIC(12, 3) NOT NULL DEFAULT 0 CHECK (low_stock_threshold >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE ingredients ADD COLUMN IF NOT EXISTS ingredient_code VARCHAR(20);
WITH numbered_ingredients AS (
    SELECT id, 'ING' || lpad(ROW_NUMBER() OVER (ORDER BY id)::TEXT, 3, '0') AS generated_code
    FROM ingredients
)
UPDATE ingredients
SET ingredient_code = numbered_ingredients.generated_code
FROM numbered_ingredients
WHERE ingredients.id = numbered_ingredients.id
  AND (ingredients.ingredient_code IS NULL OR TRIM(ingredients.ingredient_code) = '');
ALTER TABLE ingredients ALTER COLUMN ingredient_code SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_ingredients_code_unique ON ingredients(ingredient_code);

CREATE TABLE IF NOT EXISTS menu_item_ingredients (
    id BIGSERIAL PRIMARY KEY,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id) ON DELETE CASCADE,
    ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
    quantity_required NUMERIC(12, 3) NOT NULL CHECK (quantity_required > 0),
    UNIQUE (menu_item_id, ingredient_id)
);

CREATE TABLE IF NOT EXISTS inventory_logs (
    id BIGSERIAL PRIMARY KEY,
    ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
    user_id BIGINT REFERENCES users(id),
    order_id BIGINT REFERENCES orders(id),
    movement_type VARCHAR(30) NOT NULL,
    quantity_change NUMERIC(12, 3) NOT NULL,
    quantity_after NUMERIC(12, 3) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80),
    entity_id BIGINT,
    result VARCHAR(20) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payments_order_id ON payments(order_id);
CREATE INDEX IF NOT EXISTS idx_payments_paid_at ON payments(paid_at);
CREATE INDEX IF NOT EXISTS idx_payments_user_paid_at ON payments(user_id, paid_at DESC);
CREATE INDEX IF NOT EXISTS idx_ingredients_status ON ingredients(status);
CREATE INDEX IF NOT EXISTS idx_inventory_logs_ingredient_id ON inventory_logs(ingredient_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_action ON audit_logs(action);
CREATE INDEX IF NOT EXISTS idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs(created_at);
