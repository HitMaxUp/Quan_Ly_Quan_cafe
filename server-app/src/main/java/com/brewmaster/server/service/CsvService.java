package com.brewmaster.server.service;

import com.brewmaster.shared.dto.request.CsvExportRequest;
import com.brewmaster.shared.dto.request.CsvImportRequest;
import com.brewmaster.shared.dto.request.EmployeeRequest;
import com.brewmaster.shared.dto.request.IngredientRequest;
import com.brewmaster.shared.dto.request.MenuItemRequest;
import com.brewmaster.shared.dto.response.CsvResultResponse;
import com.brewmaster.shared.dto.response.EmployeeResponse;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.MenuItemResponse;
import com.brewmaster.shared.enums.CsvEntityType;
import com.brewmaster.shared.enums.IngredientStatus;
import com.brewmaster.shared.enums.MenuItemStatus;
import com.brewmaster.shared.enums.Role;
import com.brewmaster.shared.enums.UserStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CsvService {
    private static final List<String> MENU_HEADER = List.of("code", "name", "category", "price", "description", "status");
    private static final List<String> INVENTORY_HEADER = List.of("name", "unit", "quantityOnHand", "lowStockThreshold", "status");
    private static final List<String> EMPLOYEE_HEADER = List.of("username", "password", "fullName", "phone", "email", "role", "status");

    private final MenuService menuService;
    private final InventoryService inventoryService;
    private final EmployeeService employeeService;

    public CsvService(MenuService menuService, InventoryService inventoryService, EmployeeService employeeService) {
        this.menuService = menuService;
        this.inventoryService = inventoryService;
        this.employeeService = employeeService;
    }

    public CsvResultResponse exportCsv(CsvExportRequest request) {
        CsvEntityType entityType = requireEntityType(request == null ? null : request.getEntityType());
        String csvContent = switch (entityType) {
            case MENU_ITEMS -> exportMenuItems();
            case INVENTORY -> exportInventory();
            case EMPLOYEES -> exportEmployees();
        };
        int rowCount = Math.max(0, csvContent.split("\\R").length - 1);
        return new CsvResultResponse(entityType, csvContent, rowCount, 0, List.of());
    }

    public CsvResultResponse importCsv(CsvImportRequest request) {
        CsvEntityType entityType = requireEntityType(request == null ? null : request.getEntityType());
        if (request == null) {
            throw new ValidationException("Dữ liệu nhập CSV là bắt buộc.");
        }
        if (request.getCsvContent() == null || request.getCsvContent().isBlank()) {
            throw new ValidationException("Nội dung CSV là bắt buộc.");
        }
        List<List<String>> rows = parseCsv(request.getCsvContent());
        if (rows.isEmpty()) {
            throw new ValidationException("File CSV đang trống.");
        }
        validateHeader(rows.get(0), headerFor(entityType));

        int successCount = 0;
        List<String> errors = new ArrayList<>();
        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {
            List<String> row = rows.get(rowIndex);
            if (isEmptyRow(row)) {
                continue;
            }
            try {
                importRow(entityType, row);
                successCount++;
            } catch (RuntimeException exception) {
                errors.add("Dòng " + (rowIndex + 1) + ": " + safeMessage(exception));
            }
        }
        return new CsvResultResponse(entityType, null, successCount, errors.size(), errors);
    }

    private void importRow(CsvEntityType entityType, List<String> row) {
        List<String> header = headerFor(entityType);
        if (row.size() != header.size()) {
            throw new ValidationException("Cần " + header.size() + " cột nhưng nhận được " + row.size() + " cột.");
        }
        switch (entityType) {
            case MENU_ITEMS -> menuService.create(new MenuItemRequest(
                    null,
                    value(row, 0),
                    value(row, 1),
                    value(row, 2),
                    decimal(row, 3, "price"),
                    value(row, 4),
                    enumValue(MenuItemStatus.class, row, 5, "status")
            ));
            case INVENTORY -> inventoryService.create(new IngredientRequest(
                    null,
                    value(row, 0),
                    value(row, 1),
                    decimal(row, 2, "quantityOnHand"),
                    decimal(row, 3, "lowStockThreshold"),
                    enumValue(IngredientStatus.class, row, 4, "status")
            ));
            case EMPLOYEES -> employeeService.create(new EmployeeRequest(
                    null,
                    null,
                    value(row, 0),
                    value(row, 1),
                    value(row, 2),
                    value(row, 3),
                    value(row, 4),
                    enumValue(Role.class, row, 5, "role"),
                    enumValue(UserStatus.class, row, 6, "status")
            ));
        }
    }

    private String exportMenuItems() {
        List<List<String>> rows = new ArrayList<>();
        rows.add(MENU_HEADER);
        for (MenuItemResponse item : menuService.listAll()) {
            rows.add(List.of(
                    item.getCode(),
                    item.getName(),
                    item.getCategory(),
                    item.getPrice().toPlainString(),
                    item.getDescription() == null ? "" : item.getDescription(),
                    item.getStatus().name()
            ));
        }
        return writeCsv(rows);
    }

    private String exportInventory() {
        List<List<String>> rows = new ArrayList<>();
        rows.add(INVENTORY_HEADER);
        for (IngredientResponse ingredient : inventoryService.listAll()) {
            rows.add(List.of(
                    ingredient.getName(),
                    ingredient.getUnit(),
                    ingredient.getQuantityOnHand().toPlainString(),
                    ingredient.getLowStockThreshold().toPlainString(),
                    ingredient.getStatus().name()
            ));
        }
        return writeCsv(rows);
    }

    private String exportEmployees() {
        List<List<String>> rows = new ArrayList<>();
        rows.add(EMPLOYEE_HEADER);
        for (EmployeeResponse employee : employeeService.listAll()) {
            rows.add(Arrays.asList(
                    employee.getUsername(),
                    "",
                    employee.getFullName(),
                    employee.getPhone() == null ? "" : employee.getPhone(),
                    employee.getEmail() == null ? "" : employee.getEmail(),
                    employee.getRole().name(),
                    employee.getStatus().name()
            ));
        }
        return writeCsv(rows);
    }

    private static CsvEntityType requireEntityType(CsvEntityType entityType) {
        if (entityType == null) {
            throw new ValidationException("Loại dữ liệu CSV là bắt buộc.");
        }
        return entityType;
    }

    private static List<String> headerFor(CsvEntityType entityType) {
        return switch (entityType) {
            case MENU_ITEMS -> MENU_HEADER;
            case INVENTORY -> INVENTORY_HEADER;
            case EMPLOYEES -> EMPLOYEE_HEADER;
        };
    }

    private static void validateHeader(List<String> actual, List<String> expected) {
        if (actual.size() != expected.size()) {
            throw new ValidationException("Header CSV phải là: " + String.join(",", expected));
        }
        for (int index = 0; index < expected.size(); index++) {
            if (!expected.get(index).equalsIgnoreCase(actual.get(index).trim())) {
                throw new ValidationException("Header CSV phải là: " + String.join(",", expected));
            }
        }
    }

    private static boolean isEmptyRow(List<String> row) {
        return row.stream().allMatch(value -> value == null || value.isBlank());
    }

    private static String value(List<String> row, int index) {
        return index >= row.size() ? "" : row.get(index).trim();
    }

    private static BigDecimal decimal(List<String> row, int index, String fieldName) {
        try {
            return new BigDecimal(value(row, index));
        } catch (NumberFormatException exception) {
            throw new ValidationException(fieldName + " phải là số hợp lệ.");
        }
    }

    private static <T extends Enum<T>> T enumValue(Class<T> enumType, List<String> row, int index, String fieldName) {
        try {
            return Enum.valueOf(enumType, value(row, index).toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(fieldName + " không hợp lệ.");
        }
    }

    private static String safeMessage(RuntimeException exception) {
        return exception.getMessage() == null ? "Nhập dữ liệu thất bại." : exception.getMessage();
    }

    private static String writeCsv(List<List<String>> rows) {
        StringBuilder builder = new StringBuilder();
        for (List<String> row : rows) {
            for (int index = 0; index < row.size(); index++) {
                if (index > 0) {
                    builder.append(',');
                }
                builder.append(escape(row.get(index)));
            }
            builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

    private static String escape(String value) {
        String normalized = value == null ? "" : value;
        boolean quote = normalized.contains(",")
                || normalized.contains("\"")
                || normalized.contains("\n")
                || normalized.contains("\r");
        if (!quote) {
            return normalized;
        }
        return "\"" + normalized.replace("\"", "\"\"") + "\"";
    }

    private static List<List<String>> parseCsv(String csvContent) {
        List<List<String>> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < csvContent.length(); index++) {
            char character = csvContent.charAt(index);
            if (quoted) {
                if (character == '"') {
                    if (index + 1 < csvContent.length() && csvContent.charAt(index + 1) == '"') {
                        currentValue.append('"');
                        index++;
                    } else {
                        quoted = false;
                    }
                } else {
                    currentValue.append(character);
                }
                continue;
            }
            if (character == '"') {
                quoted = true;
            } else if (character == ',') {
                currentRow.add(currentValue.toString());
                currentValue.setLength(0);
            } else if (character == '\n') {
                currentRow.add(stripTrailingCarriageReturn(currentValue.toString()));
                rows.add(currentRow);
                currentRow = new ArrayList<>();
                currentValue.setLength(0);
            } else {
                currentValue.append(character);
            }
        }
        if (quoted) {
            throw new ValidationException("CSV contains an unclosed quoted field");
        }
        if (!currentRow.isEmpty() || currentValue.length() > 0) {
            currentRow.add(stripTrailingCarriageReturn(currentValue.toString()));
            rows.add(currentRow);
        }
        return rows;
    }

    private static String stripTrailingCarriageReturn(String value) {
        return value.endsWith("\r") ? value.substring(0, value.length() - 1) : value;
    }
}
