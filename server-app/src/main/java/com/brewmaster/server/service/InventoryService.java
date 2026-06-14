package com.brewmaster.server.service;

import com.brewmaster.server.dao.InventoryDAO;
import com.brewmaster.server.model.Ingredient;
import com.brewmaster.server.model.InventoryLog;
import com.brewmaster.shared.dto.request.IngredientDeleteRequest;
import com.brewmaster.shared.dto.request.IngredientRequest;
import com.brewmaster.shared.dto.request.StockAdjustmentRequest;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.InventoryLogResponse;
import com.brewmaster.shared.enums.IngredientStatus;
import com.brewmaster.shared.enums.InventoryMovementType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class InventoryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryService.class);

    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_UNIT_LENGTH = 20;
    private static final int MAX_REASON_LENGTH = 255;

    private final InventoryDAO inventoryDAO;
    private final AuditService auditService;

    public InventoryService(InventoryDAO inventoryDAO, AuditService auditService) {
        this.inventoryDAO = inventoryDAO;
        this.auditService = auditService;
    }

    public IngredientResponse create(IngredientRequest request) {
        return toResponse(inventoryDAO.create(toNewIngredient(request)));
    }

    public IngredientResponse update(IngredientRequest request) {
        validateId(request == null ? null : request.getId(), "Mã nội bộ của nguyên liệu là bắt buộc.");
        return inventoryDAO.update(toExistingIngredient(request))
                .map(InventoryService::toResponse)
                .orElseThrow(() -> new ValidationException("Không tìm thấy nguyên liệu."));
    }

    public void delete(IngredientDeleteRequest request) {
        if (request == null || request.getId() <= 0) {
            throw new ValidationException("Mã nội bộ của nguyên liệu là bắt buộc.");
        }
        if (!inventoryDAO.delete(request.getId())) {
            throw new ValidationException("Không tìm thấy nguyên liệu.");
        }
    }

    public IngredientResponse stockIn(StockAdjustmentRequest request, long userId) {
        return adjust(request, InventoryMovementType.STOCK_IN, userId);
    }

    public IngredientResponse stockOut(StockAdjustmentRequest request, long userId) {
        return adjust(request, InventoryMovementType.STOCK_OUT, userId);
    }

    public List<IngredientResponse> listAll() {
        return inventoryDAO.listAll().stream()
                .map(InventoryService::toResponse)
                .toList();
    }

    public List<IngredientResponse> lowStock() {
        return inventoryDAO.lowStock().stream()
                .map(InventoryService::toResponse)
                .toList();
    }

    public List<InventoryLogResponse> logs() {
        return inventoryDAO.logs().stream()
                .map(InventoryService::toLogResponse)
                .toList();
    }

    private IngredientResponse adjust(StockAdjustmentRequest request, InventoryMovementType movementType, long userId) {
        validateStockAdjustment(request);
        IngredientResponse response = toResponse(inventoryDAO.adjustStock(
                request.getIngredientId(),
                request.getQuantity(),
                movementType,
                normalizeReason(request.getReason()),
                userId
        ));
        auditService.record(userId, "INVENTORY_UPDATE", "INGREDIENT", response.getId(), AuditService.RESULT_SUCCESS,
                movementType.name() + " quantity=" + request.getQuantity() + ", quantityAfter=" + response.getQuantityOnHand());
        LOGGER.info("Inventory updated ingredientId={} movement={} quantity={} quantityAfter={} userId={}",
                response.getId(), movementType, request.getQuantity(), response.getQuantityOnHand(), userId);
        return response;
    }

    private static Ingredient toNewIngredient(IngredientRequest request) {
        validateIngredientRequest(request);
        return new Ingredient(
                0L,
                null,
                request.getName().trim(),
                request.getUnit().trim(),
                request.getQuantityOnHand(),
                request.getLowStockThreshold(),
                request.getStatus()
        );
    }

    private static Ingredient toExistingIngredient(IngredientRequest request) {
        validateIngredientRequest(request);
        return new Ingredient(
                request.getId(),
                null,
                request.getName().trim(),
                request.getUnit().trim(),
                request.getQuantityOnHand(),
                request.getLowStockThreshold(),
                request.getStatus()
        );
    }

    private static void validateIngredientRequest(IngredientRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu nguyên liệu là bắt buộc.");
        }
        if (isBlank(request.getName()) || request.getName().trim().length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Tên nguyên liệu là bắt buộc và tối đa 120 ký tự.");
        }
        if (isBlank(request.getUnit()) || request.getUnit().trim().length() > MAX_UNIT_LENGTH) {
            throw new ValidationException("Đơn vị là bắt buộc và tối đa 20 ký tự.");
        }
        if (request.getQuantityOnHand() == null || request.getQuantityOnHand().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Tồn hiện có không được âm.");
        }
        if (request.getLowStockThreshold() == null || request.getLowStockThreshold().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Ngưỡng cảnh báo không được âm.");
        }
        if (request.getStatus() == null) {
            throw new ValidationException("Trạng thái nguyên liệu là bắt buộc.");
        }
    }

    private static void validateStockAdjustment(StockAdjustmentRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu điều chỉnh tồn kho là bắt buộc.");
        }
        if (request.getIngredientId() <= 0) {
            throw new ValidationException("Mã nội bộ của nguyên liệu là bắt buộc.");
        }
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Số lượng điều chỉnh phải lớn hơn 0.");
        }
        if (request.getReason() != null && request.getReason().trim().length() > MAX_REASON_LENGTH) {
            throw new ValidationException("Lý do điều chỉnh tối đa 255 ký tự.");
        }
    }

    private static void validateId(Long id, String message) {
        if (id == null || id <= 0) {
            throw new ValidationException(message);
        }
    }

    private static String normalizeReason(String value) {
        String reason = value == null ? "" : value.trim();
        return reason.isEmpty() ? null : reason;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static IngredientResponse toResponse(Ingredient ingredient) {
        IngredientStatus status = ingredient.getStatus();
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getIngredientCode(),
                ingredient.getName(),
                ingredient.getUnit(),
                ingredient.getQuantityOnHand(),
                ingredient.getLowStockThreshold(),
                status
        );
    }

    private static InventoryLogResponse toLogResponse(InventoryLog log) {
        return new InventoryLogResponse(
                log.getId(),
                log.getIngredientId(),
                log.getIngredientName(),
                log.getMovementType(),
                log.getQuantityChange(),
                log.getQuantityAfter(),
                log.getReason(),
                log.getCreatedAt()
        );
    }
}
