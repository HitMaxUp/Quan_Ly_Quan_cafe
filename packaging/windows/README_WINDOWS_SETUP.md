# BrewMaster POS - Huong Dan Setup/Test Tren Windows

Tai lieu nay dung de setup va test project BrewMaster Cafe Management System tren Windows.

## 1. Yeu cau cai dat

Can cai san:

- Windows 10/11 64-bit
- Docker Desktop
- Java JDK 21
- Maven 3.9+
- Git, neu lay project tu repository

Kiem tra nhanh bang Command Prompt hoac PowerShell:

```bat
java -version
mvn -version
docker --version
docker compose version
```

## 2. Giai nen / mo project

Neu ban nhan file zip:

1. Giai nen zip.
2. Mo Command Prompt tai thu muc project `Brewmaster`.
3. Dam bao thay cac file:
   - `pom.xml`
   - `docker-compose.yml`
   - `packaging\windows\01-start-backend.bat`

## 3. Khoi dong backend

Chay:

```bat
packaging\windows\01-start-backend.bat
```

Script nay se:

- Tao `.env` tu `.env.example` neu chua co.
- Build Docker image cho server.
- Chay PostgreSQL va Java TCP Server.
- Publish server ra `localhost:9000`.

Kiem tra trang thai:

```bat
docker compose ps
```

Can thay:

- `brewmaster-db` dang Up/healthy
- `brewmaster-server` dang Up

## 4. Build JavaFX client

Chay:

```bat
packaging\windows\02-build-client.bat
```

Script nay se:

- Build Maven multi-module.
- Download dung JavaFX runtime cho Windows.
- Copy dependency runtime vao `client-app\target\dependency`.

## 5. Chay giao dien JavaFX

Chay:

```bat
packaging\windows\03-run-client.bat
```

Tai khoan mac dinh:

| Vai tro | Username | Password |
|---|---|---|
| Quan ly | `admin` | `Admin@123` |
| Nhan vien | `staff` | `Admin@123` |

## 6. Reset database khi can test lai tu dau

Lenh nay se xoa volume PostgreSQL va tao lai data seed:

```bat
packaging\windows\04-reset-database.bat
```

Chi chay khi muon xoa toan bo data test hien tai.

## 7. Dung backend

```bat
packaging\windows\05-stop-backend.bat
```

## 8. File CSV mau

File mau nam o:

```text
sample-data\csv
```

Gom:

- `menu_items_import_template.csv`
- `inventory_import_template.csv`
- `employees_import_template.csv`

Trong UI Import/Export, chon dung loai du lieu:

- `MENU_ITEMS` cho file menu
- `INVENTORY` cho file kho
- `EMPLOYEES` cho file nhan vien

## 9. Loi thuong gap

### Docker chua chay

Neu backend loi, mo Docker Desktop truoc, doi Docker bao `Running`, sau do chay lai:

```bat
packaging\windows\01-start-backend.bat
```

### Port 9000 bi trung

Kiem tra tien trinh dang dung port 9000:

```bat
netstat -ano | findstr :9000
```

Dung tien trinh do hoac doi `SERVER_PORT` trong `.env` va mapping port trong `docker-compose.yml`.

### JavaFX client khong mo

Chay lai:

```bat
packaging\windows\02-build-client.bat
packaging\windows\03-run-client.bat
```

Neu van loi, kiem tra:

```bat
java -version
```

Can dung Java 21.
