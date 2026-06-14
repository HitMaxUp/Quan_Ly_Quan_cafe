package com.brewmaster.server.service;

import com.brewmaster.server.dao.TableDAO;
import com.brewmaster.server.model.CafeTable;
import com.brewmaster.shared.dto.request.CafeTableDeleteRequest;
import com.brewmaster.shared.dto.request.CafeTableRequest;
import com.brewmaster.shared.dto.response.CafeTableResponse;

import java.util.List;

public class TableService {
    private static final int MAX_TABLE_NAME_LENGTH = 50;

    private final TableDAO tableDAO;

    public TableService(TableDAO tableDAO) {
        this.tableDAO = tableDAO;
    }

    public CafeTableResponse create(CafeTableRequest request) {
        return toResponse(tableDAO.create(toNewCafeTable(request)));
    }

    public CafeTableResponse update(CafeTableRequest request) {
        validateId(request == null ? null : request.getId());
        return tableDAO.update(toExistingCafeTable(request))
                .map(TableService::toResponse)
                .orElseThrow(() -> new ValidationException("Không tìm thấy bàn."));
    }

    public void delete(CafeTableDeleteRequest request) {
        if (request == null || request.getId() <= 0) {
            throw new ValidationException("Mã nội bộ của bàn là bắt buộc.");
        }
        if (!tableDAO.delete(request.getId())) {
            throw new ValidationException("Không tìm thấy bàn.");
        }
    }

    public List<CafeTableResponse> listAll() {
        return tableDAO.listAll().stream()
                .map(TableService::toResponse)
                .toList();
    }

    private static CafeTable toNewCafeTable(CafeTableRequest request) {
        validateTableRequest(request);
        return new CafeTable(0L, null, request.getTableName().trim(), request.getCapacity(), request.getStatus());
    }

    private static CafeTable toExistingCafeTable(CafeTableRequest request) {
        validateTableRequest(request);
        return new CafeTable(request.getId(), null, request.getTableName().trim(), request.getCapacity(), request.getStatus());
    }

    private static void validateTableRequest(CafeTableRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu bàn là bắt buộc.");
        }
        if (request.getTableName() == null || request.getTableName().trim().isEmpty()
                || request.getTableName().trim().length() > MAX_TABLE_NAME_LENGTH) {
            throw new ValidationException("Tên bàn là bắt buộc và tối đa 50 ký tự.");
        }
        if (request.getCapacity() <= 0) {
            throw new ValidationException("Số ghế phải lớn hơn 0.");
        }
        if (request.getStatus() == null) {
            throw new ValidationException("Trạng thái bàn là bắt buộc.");
        }
    }

    private static void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("Mã nội bộ của bàn là bắt buộc.");
        }
    }

    private static CafeTableResponse toResponse(CafeTable cafeTable) {
        return new CafeTableResponse(
                cafeTable.getId(),
                cafeTable.getTableCode(),
                cafeTable.getTableName(),
                cafeTable.getCapacity(),
                cafeTable.getStatus()
        );
    }
}
