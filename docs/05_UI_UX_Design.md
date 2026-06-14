# UI UX Design

## 1. Dinh huong UI

BrewMaster can co cam giac modern cafe POS: sang, gon, nhanh, nhieu nut thao tac lon, thong tin quan trong ro rang. UI khong nen giong form CRUD mac dinh voi bang du lieu chiem het man hinh.

## 2. Layout Tong The

Ung dung su dung layout desktop 3 vung:

- Sidebar trai: dieu huong chinh.
- Top bar: ten man hinh, user dang nhap, role, light/dark toggle neu co.
- Content area: noi dung man hinh hien tai.

POS Order co layout rieng toi uu thao tac:

- Cot trai: ban va category/menu.
- Vung giua: grid mon.
- Cot phai: order cart, subtotal, payment action.

## 3. Navigation

Sidebar navigation:

- Dashboard
- POS
- Tables
- Menu
- Inventory
- Employees
- Reports
- Settings

Theo role:

- Staff thay Dashboard limited, POS, Tables view.
- Manager thay Dashboard, POS, Tables, Menu, Inventory, Reports.
- Admin thay tat ca.

## 4. Design System

### Typography

- Font de xuat: Inter, Segoe UI hoac system sans-serif.
- Heading: 20-28px.
- Section title: 16-18px.
- Body: 13-15px.
- POS item name: 14-16px.
- Price/order total: 18-28px tuy ngu canh.

### Spacing

- Base spacing: 8px.
- Card/panel padding: 16px.
- Sidebar width: 220-248px.
- POS cart width: 340-380px.
- Button height: 40-48px; POS primary buttons co the 52-56px.

### Radius

- Panel/card: 8px.
- Button: 6-8px.
- Input: 6px.
- Table chip/status: 999px chi dung cho badge nho.

### Component Style

- Sidebar item co icon + label.
- KPI card trong dashboard dung mau trang thai nhung khong qua ruc.
- POS menu item la card nho co ten, gia, category/status.
- Order cart co line item ro: ten mon, ghi chu, quantity stepper, price.
- Low-stock warning dung mau amber/red va icon canh bao.

## 5. Color Palette

### Light Mode

| Token | Hex | Muc dich |
|---|---|---|
| Primary Espresso | `#4B2E2A` | Brand, sidebar active, primary text emphasis |
| Coffee Brown | `#7A4E35` | Primary button hover, accents |
| Cream Background | `#F7F3EE` | App background |
| Surface | `#FFFFFF` | Panels/cards |
| Border | `#E4DDD5` | Dividers, inputs |
| Text Primary | `#1F1F1F` | Main text |
| Text Secondary | `#6F675F` | Metadata |
| Success | `#2E7D32` | Paid, available, success |
| Warning | `#B7791F` | Low stock, pending |
| Danger | `#C62828` | Error, delete, void |
| Info | `#1565C0` | Neutral info/action |

### Dark Mode

| Token | Hex | Muc dich |
|---|---|---|
| Background | `#171412` | App background |
| Surface | `#221D1A` | Panels/cards |
| Surface Raised | `#2D2521` | Sidebar/cart |
| Primary Accent | `#D6A15D` | Active states |
| Text Primary | `#F5EFE8` | Main text |
| Text Secondary | `#B8AAA0` | Metadata |
| Border | `#3A312C` | Dividers |
| Success | `#66BB6A` | Success |
| Warning | `#FFB74D` | Warning |
| Danger | `#EF5350` | Error |

Dark mode la realistic should-have. Neu thoi gian han che, tai lieu va token mau can san sang, nhung implementation co the de sau MVP.

## 6. Screen List

### Login

- Logo/ten BrewMaster.
- Username/password.
- Login button.
- Error message.

### Dashboard

- KPI cards.
- Revenue trend don gian.
- Open orders.
- Low-stock alerts.
- Top selling items.

### POS Order

- Table selector.
- Category tabs.
- Menu item grid.
- Search menu.
- Order cart.
- Quantity controls.
- Checkout panel.

### Tables

- Table status grid.
- CRUD table.
- Filter by status.

### Menu Management

- Menu table/grid.
- Create/edit item form.
- Category filter.
- Active/inactive toggle.
- CSV import/export neu can.

### Inventory

- Inventory list.
- Low-stock warning.
- Adjust stock form.
- CSV import/export.

### Employees

- Employee list.
- Role selector.
- Account status.
- Reset password action.

### Reports

- Date range filter.
- Revenue summary.
- Orders table.
- Top items.
- Export CSV.

### Settings

- Basic app preferences.
- Theme option.
- Current user info.

## 7. POS UX Rules

- Checkout button phai la action ro nhat trong cart.
- Khong cho checkout order rong.
- Mon het hang phai disable hoac hien badge "Het hang".
- POS tai quay mac dinh la "Mang di" va sinh ma nhan nuoc.
- "Ngoi tu do" khong can ban; khach tu chon cho ngoi sau khi nhan ma.
- "Phuc vu tai ban" moi can chon ban va cho phep them mon vao don dang mo cua ban.
- Khi thanh toan thanh cong, hien confirmation gom ma nhan nuoc hoac ma don va tong tien.
- Loi server/network phai hien dialog ro, khong crash UI.

## 8. Accessibility Va Usability

- Mau status khong phai la cach duy nhat truyen dat thong tin; can co label.
- Nut chinh du lon cho thao tac nhanh.
- Text gia tien can can phai va de doc.
- Dialog xoa/huy can co confirm.
- Input tien/so luong chi chap nhan gia tri hop le.

## 9. Highlands-Style MVP UI Update

- POS la man hinh chinh sau dang nhap cua Staff.
- Khu trai la danh sach mon co ma ngan de search nhanh.
- Khu phai tach "Don hien tai" va "Mon sap them" de nhan vien khong nham giua mon da luu va mon moi.
- Nut chinh la "Xac nhan & thanh toan" thay vi luu don roi sang man hinh Payment.
- Man hinh "Doanh thu" la lich su giao dich va bao cao, khong phai form thanh toan.
