package com.brewmaster.server.service;

import com.brewmaster.server.dao.MenuDAO;
import com.brewmaster.server.model.MenuItem;
import com.brewmaster.shared.dto.request.MenuItemDeleteRequest;
import com.brewmaster.shared.dto.request.MenuItemRequest;
import com.brewmaster.shared.dto.request.MenuItemSearchRequest;
import com.brewmaster.shared.dto.response.MenuItemResponse;
import com.brewmaster.shared.enums.MenuItemStatus;

import java.math.BigDecimal;
import java.util.List;

public class MenuService {
    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_CODE_LENGTH = 20;
    private static final int MAX_CATEGORY_LENGTH = 60;

    private final MenuDAO menuDAO;

    public MenuService(MenuDAO menuDAO) {
        this.menuDAO = menuDAO;
    }

    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem menuItem = toNewMenuItem(request);
        return toResponse(menuDAO.create(menuItem));
    }

    public MenuItemResponse update(MenuItemRequest request) {
        validateId(request == null ? null : request.getId());
        MenuItem menuItem = toExistingMenuItem(request);
        return menuDAO.update(menuItem)
                .map(MenuService::toResponse)
                .orElseThrow(() -> new ValidationException("Không tìm thấy món."));
    }

    public void delete(MenuItemDeleteRequest request) {
        if (request == null || request.getId() <= 0) {
            throw new ValidationException("Mã nội bộ của món là bắt buộc.");
        }
        if (!menuDAO.deactivate(request.getId())) {
            throw new ValidationException("Không tìm thấy món.");
        }
    }

    public List<MenuItemResponse> listAll() {
        return menuDAO.listAll().stream()
                .map(MenuService::toResponse)
                .toList();
    }

    public List<MenuItemResponse> search(MenuItemSearchRequest request) {
        String keyword = request == null ? "" : trimToEmpty(request.getKeyword());
        if (keyword.isEmpty()) {
            return listAll();
        }
        return menuDAO.search(keyword).stream()
                .map(MenuService::toResponse)
                .toList();
    }

    private static MenuItem toNewMenuItem(MenuItemRequest request) {
        validateMenuRequest(request);
        return new MenuItem(
                0L,
                normalizeCode(request.getCode()),
                request.getName().trim(),
                request.getCategory().trim(),
                request.getPrice(),
                normalizeDescription(request.getDescription()),
                request.getStatus()
        );
    }

    private static MenuItem toExistingMenuItem(MenuItemRequest request) {
        validateMenuRequest(request);
        return new MenuItem(
                request.getId(),
                normalizeCode(request.getCode()),
                request.getName().trim(),
                request.getCategory().trim(),
                request.getPrice(),
                normalizeDescription(request.getDescription()),
                request.getStatus()
        );
    }

    private static void validateMenuRequest(MenuItemRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu món là bắt buộc.");
        }
        if (isBlank(request.getCode()) || request.getCode().trim().length() > MAX_CODE_LENGTH) {
            throw new ValidationException("Mã món là bắt buộc và tối đa 20 ký tự.");
        }
        if (isBlank(request.getName()) || request.getName().trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Tên món là bắt buộc và tối đa 120 ký tự.");
        }
        if (isBlank(request.getCategory()) || request.getCategory().trim().length() > MAX_CATEGORY_LENGTH) {
            throw new ValidationException("Nhóm món là bắt buộc và tối đa 60 ký tự.");
        }
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Giá món không được âm.");
        }
        if (request.getStatus() == null) {
            throw new ValidationException("Trạng thái món là bắt buộc.");
        }
    }

    private static void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("Mã nội bộ của món là bắt buộc.");
        }
    }

    private static String normalizeDescription(String value) {
        String description = trimToEmpty(value);
        return description.isEmpty() ? null : description;
    }

    private static String normalizeCode(String value) {
        return trimToEmpty(value).toUpperCase();
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static MenuItemResponse toResponse(MenuItem menuItem) {
        MenuItemStatus status = menuItem.getStatus();
        return new MenuItemResponse(
                menuItem.getId(),
                menuItem.getCode(),
                menuItem.getName(),
                menuItem.getCategory(),
                menuItem.getPrice(),
                menuItem.getDescription(),
                status
        );
    }
}
