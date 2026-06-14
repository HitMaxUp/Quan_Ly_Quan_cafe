package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.PaymentRequest;
import com.brewmaster.shared.dto.response.PaymentResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.List;
import java.util.UUID;

public class PaymentClientService {
    private final SocketClient socketClient;

    public PaymentClientService() {
        this(new SocketClient());
    }

    public PaymentClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public PaymentResponse process(PaymentRequest request) throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.PAYMENT_PROCESS, request);
        Object data = response.getData();
        if (!(data instanceof PaymentResponse paymentResponse)) {
            throw new AuthClientException("Dữ liệu thanh toán không hợp lệ.");
        }
        return paymentResponse;
    }

    public List<PaymentResponse> history() throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.PAYMENT_HISTORY, null);
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Lịch sử thanh toán không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof PaymentResponse)) {
                throw new AuthClientException("Dữ liệu thanh toán trong danh sách không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(PaymentResponse.class::cast)
                .toList();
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
}
