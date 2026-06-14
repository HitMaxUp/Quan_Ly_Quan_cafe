package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.CreateOrderRequest;
import com.brewmaster.shared.dto.request.TableOrderRequest;
import com.brewmaster.shared.dto.response.OrderResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.UUID;

public class OrderClientService {
    private final SocketClient socketClient;

    public OrderClientService() {
        this(new SocketClient());
    }

    public OrderClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public OrderResponse createOrder(CreateOrderRequest request) throws AuthClientException {
        String authToken = ClientSession.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            throw new AuthClientException("Phiên đăng nhập không hợp lệ.");
        }
        ResponseEnvelope<?> response = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.ORDER_CREATE,
                authToken,
                request
        ));
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        Object data = response.getData();
        if (!(data instanceof OrderResponse orderResponse)) {
            throw new AuthClientException("Dữ liệu order không hợp lệ.");
        }
        return orderResponse;
    }

    public OrderResponse findOpenByTable(long tableId) throws AuthClientException {
        String authToken = ClientSession.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            throw new AuthClientException("Phiên đăng nhập không hợp lệ.");
        }
        ResponseEnvelope<?> response = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.ORDER_OPEN_BY_TABLE,
                authToken,
                new TableOrderRequest(tableId)
        ));
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        Object data = response.getData();
        if (data == null) {
            return null;
        }
        if (!(data instanceof OrderResponse orderResponse)) {
            throw new AuthClientException("Dữ liệu order hiện tại không hợp lệ.");
        }
        return orderResponse;
    }
}
