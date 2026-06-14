package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.IngredientDeleteRequest;
import com.brewmaster.shared.dto.request.IngredientRequest;
import com.brewmaster.shared.dto.request.StockAdjustmentRequest;
import com.brewmaster.shared.dto.response.IngredientResponse;
import com.brewmaster.shared.dto.response.InventoryLogResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.List;
import java.util.UUID;

public class InventoryClientService {
    private final SocketClient socketClient;

    public InventoryClientService() {
        this(new SocketClient());
    }

    public InventoryClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public List<IngredientResponse> listAll() throws AuthClientException {
        return expectIngredientList(send(CommandType.INVENTORY_LIST, null));
    }

    public List<IngredientResponse> lowStock() throws AuthClientException {
        return expectIngredientList(send(CommandType.INVENTORY_LOW_STOCK, null));
    }

    public List<InventoryLogResponse> logs() throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.INVENTORY_LOGS, null);
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Danh sách nhật ký kho không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof InventoryLogResponse)) {
                throw new AuthClientException("Dữ liệu nhật ký kho không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(InventoryLogResponse.class::cast)
                .toList();
    }

    public IngredientResponse create(IngredientRequest request) throws AuthClientException {
        return expectIngredient(send(CommandType.INVENTORY_CREATE, request));
    }

    public IngredientResponse update(IngredientRequest request) throws AuthClientException {
        return expectIngredient(send(CommandType.INVENTORY_UPDATE, request));
    }

    public void delete(long id) throws AuthClientException {
        send(CommandType.INVENTORY_DELETE, new IngredientDeleteRequest(id));
    }

    public IngredientResponse stockIn(StockAdjustmentRequest request) throws AuthClientException {
        return expectIngredient(send(CommandType.INVENTORY_STOCK_IN, request));
    }

    public IngredientResponse stockOut(StockAdjustmentRequest request) throws AuthClientException {
        return expectIngredient(send(CommandType.INVENTORY_STOCK_OUT, request));
    }

    private ResponseEnvelope<?> send(CommandType commandType, Object payload) throws AuthClientException {
        String authToken = ClientSession.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            throw new AuthClientException("Phiên đăng nhập không hợp lệ.");
        }
        RequestEnvelope<Object> request = new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                commandType,
                authToken,
                payload
        );
        ResponseEnvelope<?> response = socketClient.send(request);
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        return response;
    }

    private static IngredientResponse expectIngredient(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof IngredientResponse ingredientResponse)) {
            throw new AuthClientException("Dữ liệu nguyên liệu không hợp lệ.");
        }
        return ingredientResponse;
    }

    private static List<IngredientResponse> expectIngredientList(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Danh sách nguyên liệu không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof IngredientResponse)) {
                throw new AuthClientException("Dữ liệu nguyên liệu trong danh sách không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(IngredientResponse.class::cast)
                .toList();
    }
}
