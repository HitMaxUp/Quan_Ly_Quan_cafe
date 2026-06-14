# Wireframes

Wireframes duoi day la low-fidelity de dinh huong layout JavaFX. Khong phai pixel-perfect design.

## 1. Login

```text
+------------------------------------------------------------+
|                                                            |
|                    BrewMaster POS                         |
|              Cafe Management System                       |
|                                                            |
|              +----------------------------+                |
|              | Username                   |                |
|              +----------------------------+                |
|              | Password                   |                |
|              +----------------------------+                |
|              | [ Login ]                  |                |
|              +----------------------------+                |
|                                                            |
|              Error message area                            |
|                                                            |
+------------------------------------------------------------+
```

## 2. App Shell

```text
+----------------------+-------------------------------------+
| BrewMaster           | Dashboard                 admin  [☾] |
|----------------------|-------------------------------------|
| > Dashboard          |                                     |
|   POS                | Main content area                   |
|   Tables             |                                     |
|   Menu               |                                     |
|   Inventory          |                                     |
|   Employees          |                                     |
|   Reports            |                                     |
|   Settings           |                                     |
|                      |                                     |
+----------------------+-------------------------------------+
```

## 3. Dashboard

```text
+----------------------+-------------------------------------+
| Sidebar              | Dashboard                            |
|                      |                                     |
|                      | +----------+ +----------+ +---------+|
|                      | | Revenue  | | Orders   | | Tables  ||
|                      | | $1,240   | | 38 paid  | | 6 busy  ||
|                      | +----------+ +----------+ +---------+|
|                      |                                     |
|                      | +------------------+ +--------------+|
|                      | | Revenue Today    | | Low Stock    ||
|                      | | simple chart     | | Milk 2L      ||
|                      | |                  | | Cups 30      ||
|                      | +------------------+ +--------------+|
|                      |                                     |
|                      | +------------------+ +--------------+|
|                      | | Open Orders      | | Top Items    ||
|                      | | T03 - 4 items    | | Latte        ||
|                      | | T07 - 2 items    | | Americano    ||
|                      | +------------------+ +--------------+|
+----------------------+-------------------------------------+
```

## 4. POS Order - Main Demo Screen

```text
+----------------------+------------------------------------------------------+
| Sidebar              | POS                                  staff   [☾]      |
|----------------------|------------------------------------------------------|
| Dashboard            | Tables         | Menu                              | Cart |
| > POS                | +----+ +----+  | [Search drink/food]             |------|
| Tables               | | T1 | | T2 |  | [Coffee] [Tea] [Food] [All]     | T03  |
| Menu                 | |Free| |Busy|  |                                  |      |
| Inventory            | +----+ +----+  | +------------+ +------------+   | Latte x2 |
| Reports              | +----+ +----+  | | Latte      | | Americano  |   | 5.00     |
|                      | | T3 | | T4 |  | | $2.50      | | $2.00      |   |          |
|                      | |Busy| |Free|  | | [Add]      | | [Add]      |   | Croissant x1 |
|                      | +----+ +----+  | +------------+ +------------+   | 3.00       |
|                      |                | +------------+ +------------+   |----------|
|                      |                | | Milk Tea   | | Sandwich   |   | Subtotal 8.00 |
|                      |                | | $2.80      | | $4.00      |   | Tax      0.00 |
|                      |                | | [Add]      | | [Add]      |   | Total    8.00 |
|                      |                | +------------+ +------------+   | [Checkout] |
+----------------------+------------------------------------------------------+
```

POS design notes:

- Cart phai luon nhin thay.
- Checkout nam goc duoi phai.
- Ban co mau/status ro: Free, Busy, Reserved, Cleaning.
- Menu card disable khi het hang.

## 5. Table Management

```text
+----------------------+-------------------------------------+
| Sidebar              | Tables                    [+ Add]    |
|                      |                                     |
|                      | [All] [Available] [Occupied]        |
|                      |                                     |
|                      | +-----+ +-----+ +-----+ +-----+     |
|                      | | T01 | | T02 | | T03 | | T04 |     |
|                      | | Free| | Busy| | Busy| | Clean|    |
|                      | +-----+ +-----+ +-----+ +-----+     |
|                      |                                     |
|                      | Selected table detail/edit panel     |
+----------------------+-------------------------------------+
```

## 6. Menu Management

```text
+----------------------+-------------------------------------+
| Sidebar              | Menu                      [+ Add]    |
|                      |                                     |
|                      | [Search] [Category v] [Status v]    |
|                      |                                     |
|                      | +---------------------------------+ |
|                      | | Name       Category Price Status | |
|                      | | Latte      Coffee   2.50  Active | |
|                      | | Americano  Coffee   2.00  Active | |
|                      | | Sandwich   Food     4.00  Active | |
|                      | +---------------------------------+ |
|                      |                                     |
|                      | Edit form/dialog for selected item  |
+----------------------+-------------------------------------+
```

## 7. Inventory

```text
+----------------------+-------------------------------------+
| Sidebar              | Inventory       [Import] [Export]   |
|                      |                                     |
|                      | [Search] [Low stock only]           |
|                      |                                     |
|                      | +---------------------------------+ |
|                      | | Item        Qty Unit Threshold    | |
|                      | | Milk        2   L    5    LOW     | |
|                      | | Beans       8   kg   3            | |
|                      | | Cups        30  pcs  50   LOW     | |
|                      | +---------------------------------+ |
|                      |                                     |
|                      | [Adjust Stock] panel/dialog         |
+----------------------+-------------------------------------+
```

## 8. Employees

```text
+----------------------+-------------------------------------+
| Sidebar              | Employees                 [+ Add]    |
|                      |                                     |
|                      | [Search] [Role v] [Status v]        |
|                      |                                     |
|                      | +---------------------------------+ |
|                      | | Name     Username Role   Status  | |
|                      | | An       staff    Staff  Active  | |
|                      | | Binh     manager  Manager Active | |
|                      | | Admin    admin    Admin  Active  | |
|                      | +---------------------------------+ |
|                      |                                     |
|                      | [Reset Password] [Lock Account]     |
+----------------------+-------------------------------------+
```

## 9. Reports

```text
+----------------------+-------------------------------------+
| Sidebar              | Reports                  [Export]   |
|                      |                                     |
|                      | [From date] [To date] [Apply]       |
|                      |                                     |
|                      | +----------+ +----------+ +---------+|
|                      | | Revenue  | | Orders   | | Avg bill||
|                      | +----------+ +----------+ +---------+|
|                      |                                     |
|                      | +------------------+ +--------------+|
|                      | | Orders table     | | Top Items    ||
|                      | | #102 Paid 8.00   | | Latte 20    ||
|                      | | #103 Paid 5.50   | | Tea 13      ||
|                      | +------------------+ +--------------+|
+----------------------+-------------------------------------+
```
