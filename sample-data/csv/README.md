# BrewMaster CSV Import Templates

Thu muc nay chua file mau de test tinh nang Import/Export CSV trong ung dung.

## File mau

| File | Chon loai du lieu tren UI |
|---|---|
| `menu_items_import_template.csv` | `MENU_ITEMS` |
| `inventory_import_template.csv` | `INVENTORY` |
| `employees_import_template.csv` | `EMPLOYEES` |

## Luu y khi import

- Header phai giu dung ten cot va dung thu tu.
- Gia tien va so luong dung so thuan, khong them dau phay hay ky tu `đ`.
- Trang thai hop le:
  - Menu/Kho: `ACTIVE`, `INACTIVE`
  - Nhan vien: `ACTIVE`, `LOCKED`, `INACTIVE`
- Vai tro nhan vien hop le: `ADMIN`, `MANAGER`, `STAFF`.
- Import menu tao mon moi. Neu `code` bi trung voi mon dang co, server se bao loi cho dong do.
- Import nhan vien tao tai khoan moi. Mat khau se duoc hash BCrypt tren server.
- Import kho tao nguyen lieu moi.
