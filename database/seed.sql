INSERT INTO users (username, password_hash, role, status)
VALUES (
    'admin',
    '$2a$12$R.wnTysXljBpy.QcqSUBWu5GUT3KuLXnYDUmM8jABTfHr430ELoQ2',
    'ADMIN',
    'ACTIVE'
)
ON CONFLICT (username) DO UPDATE
SET password_hash = EXCLUDED.password_hash,
    role = EXCLUDED.role,
    status = EXCLUDED.status;

INSERT INTO employees (employee_code, user_id, full_name, phone_encrypted, email_encrypted)
SELECT 'EMP001', id, 'Quản trị hệ thống', NULL, NULL
FROM users
WHERE username = 'admin'
ON CONFLICT (user_id) DO UPDATE
SET employee_code = EXCLUDED.employee_code,
    full_name = EXCLUDED.full_name,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO users (username, password_hash, role, status)
VALUES
    (
        'manager',
        '$2a$12$R.wnTysXljBpy.QcqSUBWu5GUT3KuLXnYDUmM8jABTfHr430ELoQ2',
        'MANAGER',
        'ACTIVE'
    ),
    (
        'staff',
        '$2a$12$R.wnTysXljBpy.QcqSUBWu5GUT3KuLXnYDUmM8jABTfHr430ELoQ2',
        'STAFF',
        'ACTIVE'
    )
ON CONFLICT (username) DO UPDATE
SET password_hash = EXCLUDED.password_hash,
    role = EXCLUDED.role,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO employees (employee_code, user_id, full_name, phone_encrypted, email_encrypted)
SELECT employee_code, id, full_name, NULL, NULL
FROM (
    VALUES
        ('manager', 'MGR001', 'Quản lý ca'),
        ('staff', 'STF001', 'Nhân viên bán hàng')
) AS seeded_employees(username, employee_code, full_name)
JOIN users ON users.username = seeded_employees.username
ON CONFLICT (user_id) DO UPDATE
SET employee_code = EXCLUDED.employee_code,
    full_name = EXCLUDED.full_name,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO ingredients (ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status)
VALUES
    ('ING901', 'Hạt cà phê Arabica', 'g', 800, 500, 'ACTIVE'),
    ('ING902', 'Sữa tươi Đà Lạt', 'ml', 900, 1000, 'ACTIVE'),
    ('ING903', 'Siro đường mía', 'ml', 350, 300, 'ACTIVE')
ON CONFLICT (name) DO UPDATE
SET ingredient_code = EXCLUDED.ingredient_code,
    unit = EXCLUDED.unit,
    quantity_on_hand = EXCLUDED.quantity_on_hand,
    low_stock_threshold = EXCLUDED.low_stock_threshold,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO menu_items (code, name, category, price, description, status)
VALUES
    ('CF00', 'Espresso Đậm Vị', 'Cà phê', 35000, 'Shot espresso đậm, thơm hạt rang mộc.', 'ACTIVE'),
    ('CF16', 'Latte Sữa Tươi', 'Cà phê', 45000, 'Espresso pha sữa tươi đánh nóng mềm vị.', 'ACTIVE')
ON CONFLICT DO NOTHING;

INSERT INTO menu_item_ingredients (menu_item_id, ingredient_id, quantity_required)
SELECT m.id, i.id, recipe.quantity_required
FROM (VALUES
    ('Espresso Đậm Vị', 'Hạt cà phê Arabica', 18),
    ('Latte Sữa Tươi', 'Hạt cà phê Arabica', 18),
    ('Latte Sữa Tươi', 'Sữa tươi Đà Lạt', 180)
) AS recipe(menu_name, ingredient_name, quantity_required)
JOIN menu_items m ON m.name = recipe.menu_name
JOIN ingredients i ON i.name = recipe.ingredient_name
ON CONFLICT (menu_item_id, ingredient_id) DO NOTHING;

-- Demo dataset for manual testing.
-- IDs 1001-1020 are reserved for predictable seeded test data.
-- Old demo records 1021-1050 are removed to keep the MVP dataset compact.
DELETE FROM audit_logs WHERE id BETWEEN 1021 AND 1050 OR entity_id BETWEEN 1021 AND 1050;
DELETE FROM inventory_logs
WHERE id BETWEEN 1021 AND 1050
   OR ingredient_id BETWEEN 1021 AND 1050
   OR order_id BETWEEN 1021 AND 1050;
DELETE FROM payments WHERE id BETWEEN 1021 AND 1050 OR order_id BETWEEN 1021 AND 1050;
DELETE FROM payments WHERE id BETWEEN 1017 AND 1020 OR order_id BETWEEN 1017 AND 1020;
DELETE FROM order_items
WHERE id BETWEEN 1021 AND 1050
   OR order_id BETWEEN 1021 AND 1050
   OR menu_item_id BETWEEN 1021 AND 1050;
DELETE FROM orders WHERE id BETWEEN 1021 AND 1050;
DELETE FROM menu_item_ingredients
WHERE id BETWEEN 1021 AND 1050
   OR menu_item_id BETWEEN 1021 AND 1050
   OR ingredient_id BETWEEN 1021 AND 1050;
DELETE FROM ingredients WHERE id BETWEEN 1021 AND 1050;
DELETE FROM menu_items WHERE id BETWEEN 1021 AND 1050;
DELETE FROM employees WHERE id BETWEEN 1021 AND 1050;
DELETE FROM cafe_tables WHERE id BETWEEN 1021 AND 1050;
DELETE FROM users WHERE id BETWEEN 1021 AND 1050;

INSERT INTO users (id, username, password_hash, role, status)
SELECT
    1000 + n,
    'demo_user_' || lpad(n::TEXT, 2, '0'),
    '$2a$12$R.wnTysXljBpy.QcqSUBWu5GUT3KuLXnYDUmM8jABTfHr430ELoQ2',
    CASE
        WHEN n <= 3 THEN 'ADMIN'
        WHEN n <= 15 THEN 'MANAGER'
        ELSE 'STAFF'
    END,
    CASE WHEN n % 17 = 0 THEN 'INACTIVE' ELSE 'ACTIVE' END
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET username = EXCLUDED.username,
    password_hash = EXCLUDED.password_hash,
    role = EXCLUDED.role,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO employees (id, employee_code, user_id, full_name, phone_encrypted, email_encrypted)
SELECT
    1000 + n,
    'EMP' || lpad((n + 1)::TEXT, 3, '0'),
    1000 + n,
    (ARRAY[
        'Nguyễn Minh An', 'Trần Hoàng Bảo', 'Lê Gia Hân', 'Phạm Tuấn Kiệt', 'Võ Thảo Linh',
        'Đặng Nhật Nam', 'Bùi Khánh Ngọc', 'Hoàng Anh Quân', 'Đỗ Mai Trang', 'Ngô Quốc Việt',
        'Huỳnh Bảo Châu', 'Phan Minh Đức', 'Vũ Thanh Hà', 'Mai Đức Huy', 'Lý Ngọc Khánh',
        'Tạ Phương Lan', 'Cao Hoài Nam', 'Dương Bảo Ngân', 'Trịnh Gia Phúc', 'Hồ Minh Tâm',
        'Nguyễn Hải Yến', 'Trần Nhật Anh', 'Lê Bảo Anh', 'Phạm Minh Châu', 'Võ Gia Huy',
        'Đặng Hoàng Long', 'Bùi Thảo My', 'Hoàng Minh Nhật', 'Đỗ Khánh Linh', 'Ngô Tuấn Anh',
        'Huỳnh Gia Bảo', 'Phan Ngọc Diệp', 'Vũ Anh Duy', 'Mai Thu Hà', 'Lý Minh Khoa',
        'Tạ Kim Ngân', 'Cao Đức Phát', 'Dương Mai Phương', 'Trịnh Quốc Thắng', 'Hồ Thanh Trúc',
        'Nguyễn Bảo Vy', 'Trần Gia Khang', 'Lê Minh Khôi', 'Phạm Ngọc Mai', 'Võ Hải Nam',
        'Đặng Phương Nhi', 'Bùi Đức Quang', 'Hoàng Thanh Tùng', 'Đỗ Gia Tuệ', 'Ngô Minh Vũ'
    ])[n],
    NULL,
    NULL
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET employee_code = EXCLUDED.employee_code,
    user_id = EXCLUDED.user_id,
    full_name = EXCLUDED.full_name,
    phone_encrypted = EXCLUDED.phone_encrypted,
    email_encrypted = EXCLUDED.email_encrypted,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO cafe_tables (id, table_code, table_name, capacity, status)
SELECT
    1000 + n,
    'TB' || lpad(n::TEXT, 3, '0'),
    CASE WHEN n <= 12 THEN 'Bàn cửa sổ ' ELSE 'Bàn ' END || lpad(n::TEXT, 2, '0'),
    CASE WHEN n % 5 = 0 THEN 6 WHEN n % 3 = 0 THEN 4 ELSE 2 END,
    CASE WHEN n % 10 = 0 THEN 'RESERVED' WHEN n % 7 = 0 THEN 'OCCUPIED' ELSE 'AVAILABLE' END
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET table_code = EXCLUDED.table_code,
    table_name = EXCLUDED.table_name,
    capacity = EXCLUDED.capacity,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO menu_items (id, code, name, category, price, description, status)
SELECT
    1000 + n,
    CASE
        WHEN n <= 15 THEN 'CF' || lpad(n::TEXT, 2, '0')
        WHEN n <= 30 THEN 'TEA' || lpad((n - 15)::TEXT, 2, '0')
        WHEN n <= 40 THEN 'FR' || lpad((n - 30)::TEXT, 2, '0')
        ELSE 'BK' || lpad((n - 40)::TEXT, 2, '0')
    END,
    (ARRAY[
        'Cà phê đen đá', 'Cà phê sữa đá', 'Bạc xỉu Sài Gòn', 'Cà phê muối Huế', 'Cà phê dừa',
        'Espresso Nóng', 'Americano đá', 'Cappuccino nóng', 'Latte Vanilla', 'Mocha Chocolate',
        'Cold Brew Cam Vàng', 'Cold Brew Sữa Tươi', 'Cà phê trứng Hà Nội', 'Caramel Macchiato', 'Affogato Kem Vani',
        'Trà đào cam sả', 'Trà vải hoa hồng', 'Trà sen vàng', 'Trà lài mật ong', 'Trà tắc xí muội',
        'Trà sữa truyền thống', 'Trà sữa ô long', 'Matcha Latte', 'Hồng trà macchiato', 'Trà xanh chanh dây',
        'Trà dâu tằm', 'Trà nhãn sen', 'Trà gừng mật ong', 'Trà quế táo', 'Trà sữa khoai môn',
        'Chocolate đá xay', 'Matcha đá xay', 'Cookies đá xay', 'Caramel đá xay', 'Việt quất đá xay',
        'Sinh tố xoài', 'Sinh tố bơ', 'Nước ép cam', 'Nước ép táo', 'Soda chanh bạc hà',
        'Croissant bơ', 'Bánh mì que pate', 'Tiramisu ly', 'Cheesecake chanh dây', 'Brownie chocolate',
        'Bánh flan cà phê', 'Cookie hạnh nhân', 'Sandwich gà phô mai', 'Muffin việt quất', 'Bánh chuối nướng'
    ])[n],
    CASE
        WHEN n <= 15 THEN 'Cà phê'
        WHEN n <= 30 THEN 'Trà và trà sữa'
        WHEN n <= 40 THEN 'Đá xay và nước ép'
        ELSE 'Bánh ngọt'
    END,
    (ARRAY[
        29000, 32000, 35000, 39000, 45000,
        35000, 36000, 45000, 45000, 49000,
        52000, 49000, 48000, 55000, 59000,
        42000, 45000, 46000, 39000, 35000,
        42000, 46000, 49000, 47000, 43000,
        44000, 48000, 39000, 42000, 46000,
        55000, 55000, 52000, 56000, 56000,
        49000, 52000, 39000, 42000, 39000,
        32000, 29000, 42000, 45000, 39000,
        35000, 28000, 49000, 35000, 38000
    ])[n],
    (ARRAY[
        'Cà phê phin đậm vị, dùng với đá.', 'Cà phê phin pha sữa đặc truyền thống.', 'Nhiều sữa, ít cà phê, vị béo nhẹ.', 'Cà phê kem muối mặn ngọt cân bằng.', 'Cà phê pha cốt dừa béo thơm.',
        'Espresso nóng đậm vị, phục vụ trong tách nhỏ.', 'Espresso pha loãng, vị sạch và nhẹ.', 'Espresso, sữa nóng và foam mịn.', 'Latte sữa tươi thêm hương vanilla.', 'Espresso kết hợp chocolate và sữa.',
        'Cold brew ủ chậm cùng cam vàng.', 'Cold brew dịu vị pha sữa tươi.', 'Cà phê nóng phủ kem trứng béo.', 'Espresso, sữa, caramel và foam.', 'Espresso rưới lên kem vani.',
        'Trà đào, cam vàng và sả thơm.', 'Trà vải thanh mát thoảng hương hoa hồng.', 'Trà sen vị nhẹ, hậu ngọt.', 'Trà lài pha mật ong tự nhiên.', 'Trà tắc chua nhẹ cùng xí muội.',
        'Trà sữa vị truyền thống dễ uống.', 'Ô long rang thơm pha sữa béo.', 'Matcha Nhật pha sữa tươi.', 'Hồng trà phủ kem macchiato.', 'Trà xanh kết hợp chanh dây tươi.',
        'Trà trái cây dâu tằm chua ngọt.', 'Trà nhãn thơm cùng hạt sen.', 'Trà gừng ấm pha mật ong.', 'Trà táo thơm quế nhẹ.', 'Trà sữa khoai môn béo bùi.',
        'Chocolate xay đá phủ kem.', 'Matcha xay đá mịn béo.', 'Cookie xay cùng sữa và kem.', 'Caramel đá xay ngọt thơm.', 'Việt quất xay lạnh chua nhẹ.',
        'Xoài chín xay cùng sữa chua.', 'Bơ sáp xay béo mịn.', 'Cam tươi ép nguyên chất.', 'Táo ép thanh nhẹ.', 'Soda chanh bạc hà mát lạnh.',
        'Croissant bơ nướng giòn.', 'Bánh mì que pate dùng nóng.', 'Tiramisu cà phê dạng ly.', 'Cheesecake vị chanh dây.', 'Brownie chocolate đậm vị.',
        'Flan mềm thơm vị cà phê.', 'Cookie hạnh nhân giòn thơm.', 'Sandwich gà cùng phô mai.', 'Muffin mềm nhân việt quất.', 'Bánh chuối nướng kiểu nhà làm.'
    ])[n],
    CASE WHEN n % 13 = 0 THEN 'INACTIVE' ELSE 'ACTIVE' END
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    code = EXCLUDED.code,
    category = EXCLUDED.category,
    price = EXCLUDED.price,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO ingredients (id, ingredient_code, name, unit, quantity_on_hand, low_stock_threshold, status)
SELECT
    1000 + n,
    'ING' || lpad(n::TEXT, 3, '0'),
    (ARRAY[
        'Hạt cà phê Robusta', 'Hạt cà phê Arabica Cầu Đất', 'Cà phê rang xay phin', 'Sữa đặc', 'Sữa tươi không đường',
        'Kem béo thực vật', 'Muối biển mịn', 'Nước cốt dừa', 'Đường mía', 'Siro caramel',
        'Siro vanilla', 'Bột cacao', 'Chocolate sauce', 'Bột matcha Nhật', 'Bột frappe base',
        'Trà đen', 'Trà ô long', 'Trà lài', 'Trà xanh', 'Trà sen',
        'Đào miếng', 'Vải ngâm', 'Cam vàng', 'Chanh dây', 'Tắc tươi',
        'Xí muội', 'Mật ong', 'Gừng tươi', 'Quế thanh', 'Táo đỏ',
        'Trân châu đen', 'Kem macchiato', 'Bột khoai môn', 'Dâu tằm', 'Nhãn ngâm',
        'Xoài chín', 'Bơ sáp', 'Cam tươi', 'Táo tươi', 'Lá bạc hà',
        'Bột mì', 'Bơ lạt', 'Pate', 'Kem phô mai', 'Bột chocolate',
        'Trứng gà', 'Hạnh nhân lát', 'Ức gà', 'Việt quất', 'Chuối chín'
    ])[n],
    CASE WHEN n IN (4, 5, 6, 8, 12, 13, 21, 22, 23, 24, 25, 26, 27, 32, 34, 35, 36, 37, 38, 39) THEN 'ml'
         WHEN n IN (28, 29, 30, 40, 46, 47, 48, 49, 50) THEN 'pcs'
         ELSE 'g'
    END,
    CASE WHEN n % 9 = 0 THEN 20 + n ELSE 500 + (n * 25) END,
    CASE WHEN n % 9 = 0 THEN 100 ELSE 150 END,
    CASE WHEN n % 19 = 0 THEN 'INACTIVE' ELSE 'ACTIVE' END
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET ingredient_code = EXCLUDED.ingredient_code,
    name = EXCLUDED.name,
    unit = EXCLUDED.unit,
    quantity_on_hand = EXCLUDED.quantity_on_hand,
    low_stock_threshold = EXCLUDED.low_stock_threshold,
    status = EXCLUDED.status,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO menu_item_ingredients (id, menu_item_id, ingredient_id, quantity_required)
SELECT
    1000 + n,
    1000 + n,
    1000 + (((n - 1) % 20) + 1),
    15 + (n % 8)
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET menu_item_id = EXCLUDED.menu_item_id,
    ingredient_id = EXCLUDED.ingredient_id,
    quantity_required = EXCLUDED.quantity_required;

INSERT INTO orders (
    id,
    order_type,
    pickup_number,
    table_id,
    user_id,
    cashier_id,
    status,
    payment_status,
    total_amount,
    payment_method,
    paid_at,
    created_at,
    updated_at
)
SELECT
    1000 + n,
    CASE
        WHEN n % 5 = 0 THEN 'TABLE_SERVICE'
        WHEN n % 3 = 0 THEN 'DINE_IN_FREE_SEATING'
        ELSE 'TAKEAWAY'
    END,
    CASE WHEN n % 5 = 0 THEN NULL ELSE 'D' || lpad(n::TEXT, 3, '0') END,
    CASE WHEN n % 5 = 0 THEN 1000 + n ELSE NULL END,
    1000 + (((n - 1) % 20) + 1),
    1000 + (((n - 1) % 20) + 1),
    CASE WHEN n <= 16 THEN 'PAID' ELSE 'OPEN' END,
    CASE WHEN n <= 16 THEN 'PAID' ELSE 'UNPAID' END,
    ((n % 4) + 1) * (ARRAY[
        29000, 32000, 35000, 39000, 45000,
        35000, 36000, 45000, 45000, 49000,
        52000, 49000, 48000, 55000, 59000,
        42000, 45000, 46000, 39000, 35000,
        42000, 46000, 49000, 47000, 43000,
        44000, 48000, 39000, 42000, 46000,
        55000, 55000, 52000, 56000, 56000,
        49000, 52000, 39000, 42000, 39000,
        32000, 29000, 42000, 45000, 39000,
        35000, 28000, 49000, 35000, 38000
    ])[n],
    CASE WHEN n <= 16 THEN CASE WHEN n % 2 = 0 THEN 'CARD' ELSE 'CASH' END ELSE NULL END,
    CASE WHEN n <= 16 THEN CURRENT_TIMESTAMP - (((n - 1) % 7) || ' days')::INTERVAL ELSE NULL END,
    CURRENT_TIMESTAMP - (((n - 1) % 7) || ' days')::INTERVAL,
    CURRENT_TIMESTAMP
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET order_type = EXCLUDED.order_type,
    pickup_number = EXCLUDED.pickup_number,
    table_id = EXCLUDED.table_id,
    user_id = EXCLUDED.user_id,
    cashier_id = EXCLUDED.cashier_id,
    status = EXCLUDED.status,
    payment_status = EXCLUDED.payment_status,
    total_amount = EXCLUDED.total_amount,
    payment_method = EXCLUDED.payment_method,
    paid_at = EXCLUDED.paid_at,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO order_items (id, order_id, menu_item_id, item_name, quantity, unit_price, line_total)
SELECT
    1000 + n,
    1000 + n,
    1000 + n,
    (ARRAY[
        'Cà phê đen đá', 'Cà phê sữa đá', 'Bạc xỉu Sài Gòn', 'Cà phê muối Huế', 'Cà phê dừa',
        'Espresso Nóng', 'Americano đá', 'Cappuccino nóng', 'Latte Vanilla', 'Mocha Chocolate',
        'Cold Brew Cam Vàng', 'Cold Brew Sữa Tươi', 'Cà phê trứng Hà Nội', 'Caramel Macchiato', 'Affogato Kem Vani',
        'Trà đào cam sả', 'Trà vải hoa hồng', 'Trà sen vàng', 'Trà lài mật ong', 'Trà tắc xí muội',
        'Trà sữa truyền thống', 'Trà sữa ô long', 'Matcha Latte', 'Hồng trà macchiato', 'Trà xanh chanh dây',
        'Trà dâu tằm', 'Trà nhãn sen', 'Trà gừng mật ong', 'Trà quế táo', 'Trà sữa khoai môn',
        'Chocolate đá xay', 'Matcha đá xay', 'Cookies đá xay', 'Caramel đá xay', 'Việt quất đá xay',
        'Sinh tố xoài', 'Sinh tố bơ', 'Nước ép cam', 'Nước ép táo', 'Soda chanh bạc hà',
        'Croissant bơ', 'Bánh mì que pate', 'Tiramisu ly', 'Cheesecake chanh dây', 'Brownie chocolate',
        'Bánh flan cà phê', 'Cookie hạnh nhân', 'Sandwich gà phô mai', 'Muffin việt quất', 'Bánh chuối nướng'
    ])[n],
    (n % 4) + 1,
    (ARRAY[
        29000, 32000, 35000, 39000, 45000,
        35000, 36000, 45000, 45000, 49000,
        52000, 49000, 48000, 55000, 59000,
        42000, 45000, 46000, 39000, 35000,
        42000, 46000, 49000, 47000, 43000,
        44000, 48000, 39000, 42000, 46000,
        55000, 55000, 52000, 56000, 56000,
        49000, 52000, 39000, 42000, 39000,
        32000, 29000, 42000, 45000, 39000,
        35000, 28000, 49000, 35000, 38000
    ])[n],
    ((n % 4) + 1) * (ARRAY[
        29000, 32000, 35000, 39000, 45000,
        35000, 36000, 45000, 45000, 49000,
        52000, 49000, 48000, 55000, 59000,
        42000, 45000, 46000, 39000, 35000,
        42000, 46000, 49000, 47000, 43000,
        44000, 48000, 39000, 42000, 46000,
        55000, 55000, 52000, 56000, 56000,
        49000, 52000, 39000, 42000, 39000,
        32000, 29000, 42000, 45000, 39000,
        35000, 28000, 49000, 35000, 38000
    ])[n]
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET order_id = EXCLUDED.order_id,
    menu_item_id = EXCLUDED.menu_item_id,
    item_name = EXCLUDED.item_name,
    quantity = EXCLUDED.quantity,
    unit_price = EXCLUDED.unit_price,
    line_total = EXCLUDED.line_total;

INSERT INTO payments (id, order_id, user_id, payment_method, status, amount, change_amount, simulated_card_reference, paid_at)
SELECT
    1000 + n,
    1000 + n,
    1000 + (((n - 1) % 20) + 1),
    CASE WHEN n % 2 = 0 THEN 'CARD' ELSE 'CASH' END,
    'PAID',
    ((n % 4) + 1) * (ARRAY[
        29000, 32000, 35000, 39000, 45000,
        35000, 36000, 45000, 45000, 49000,
        52000, 49000, 48000, 55000, 59000,
        42000, 45000, 46000, 39000, 35000,
        42000, 46000, 49000, 47000, 43000,
        44000, 48000, 39000, 42000, 46000,
        55000, 55000, 52000, 56000, 56000,
        49000, 52000, 39000, 42000, 39000,
        32000, 29000, 42000, 45000, 39000,
        35000, 28000, 49000, 35000, 38000
    ])[n],
    CASE WHEN n % 2 = 0 THEN 0 ELSE 5000 END,
    CASE WHEN n % 2 = 0 THEN 'CARD-SIM-DEMO-' || lpad(n::TEXT, 2, '0') ELSE NULL END,
    CURRENT_TIMESTAMP - (((n - 1) % 7) || ' days')::INTERVAL
FROM generate_series(1, 16) AS n
ON CONFLICT (id) DO UPDATE
SET order_id = EXCLUDED.order_id,
    user_id = EXCLUDED.user_id,
    payment_method = EXCLUDED.payment_method,
    status = EXCLUDED.status,
    amount = EXCLUDED.amount,
    change_amount = EXCLUDED.change_amount,
    simulated_card_reference = EXCLUDED.simulated_card_reference,
    paid_at = EXCLUDED.paid_at;

INSERT INTO inventory_logs (id, ingredient_id, user_id, order_id, movement_type, quantity_change, quantity_after, reason, created_at)
SELECT
    1000 + n,
    1000 + n,
    1000 + (((n - 1) % 20) + 1),
    1000 + n,
    CASE WHEN n % 4 = 0 THEN 'STOCK_IN' ELSE 'SALE_DEDUCTION' END,
    CASE WHEN n % 4 = 0 THEN 100 ELSE -(5 + (n % 10)) END,
    CASE WHEN n % 9 = 0 THEN 20 + n ELSE 500 + (n * 25) END,
    CASE WHEN n % 4 = 0 THEN 'Nhập kho nguyên liệu demo #' ELSE 'Trừ kho sau thanh toán demo #' END || n,
    CURRENT_TIMESTAMP - (((n - 1) % 7) || ' days')::INTERVAL
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET ingredient_id = EXCLUDED.ingredient_id,
    user_id = EXCLUDED.user_id,
    order_id = EXCLUDED.order_id,
    movement_type = EXCLUDED.movement_type,
    quantity_change = EXCLUDED.quantity_change,
    quantity_after = EXCLUDED.quantity_after,
    reason = EXCLUDED.reason,
    created_at = EXCLUDED.created_at;

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, result, details, created_at)
SELECT
    1000 + n,
    1000 + (((n - 1) % 20) + 1),
    CASE
        WHEN n % 5 = 0 THEN 'LOGIN'
        WHEN n % 5 = 1 THEN 'CREATE_ORDER'
        WHEN n % 5 = 2 THEN 'PAYMENT'
        WHEN n % 5 = 3 THEN 'INVENTORY_UPDATE'
        ELSE 'LOGOUT'
    END,
    CASE
        WHEN n % 5 IN (1, 2) THEN 'ORDER'
        WHEN n % 5 = 3 THEN 'INGREDIENT'
        ELSE 'USER'
    END,
    1000 + n,
    'SUCCESS',
    'Sự kiện kiểm thử demo #' || n,
    CURRENT_TIMESTAMP - (((n - 1) % 7) || ' days')::INTERVAL
FROM generate_series(1, 20) AS n
ON CONFLICT (id) DO UPDATE
SET user_id = EXCLUDED.user_id,
    action = EXCLUDED.action,
    entity_type = EXCLUDED.entity_type,
    entity_id = EXCLUDED.entity_id,
    result = EXCLUDED.result,
    details = EXCLUDED.details,
    created_at = EXCLUDED.created_at;

UPDATE menu_items
SET status = 'INACTIVE',
    updated_at = CURRENT_TIMESTAMP
WHERE id NOT BETWEEN 1001 AND 1020;

SELECT setval('users_id_seq', GREATEST((SELECT MAX(id) FROM users), 1), true);
SELECT setval('employees_id_seq', GREATEST((SELECT MAX(id) FROM employees), 1), true);
SELECT setval('cafe_tables_id_seq', GREATEST((SELECT MAX(id) FROM cafe_tables), 1), true);
SELECT setval('menu_items_id_seq', GREATEST((SELECT MAX(id) FROM menu_items), 1), true);
SELECT setval('ingredients_id_seq', GREATEST((SELECT MAX(id) FROM ingredients), 1), true);
SELECT setval('menu_item_ingredients_id_seq', GREATEST((SELECT MAX(id) FROM menu_item_ingredients), 1), true);
SELECT setval('orders_id_seq', GREATEST((SELECT MAX(id) FROM orders), 1), true);
SELECT setval('order_items_id_seq', GREATEST((SELECT MAX(id) FROM order_items), 1), true);
SELECT setval('payments_id_seq', GREATEST((SELECT MAX(id) FROM payments), 1), true);
SELECT setval('inventory_logs_id_seq', GREATEST((SELECT MAX(id) FROM inventory_logs), 1), true);
SELECT setval('audit_logs_id_seq', GREATEST((SELECT MAX(id) FROM audit_logs), 1), true);
