package com.brewmaster.client.service;

import com.brewmaster.shared.dto.response.DashboardSummaryResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.UUID;

public class DashboardClientService {
    private final SocketClient socketClient;

    public DashboardClientService() {
        this(new SocketClient());
    }

    public DashboardClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public DashboardSummaryResponse summary() throws AuthClientException {
        String authToken = ClientSession.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            throw new AuthClientException("Phiên đăng nhập không hợp lệ.");
        }
        ResponseEnvelope<?> response = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.DASHBOARD_SUMMARY,
                authToken,
                null
        ));
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        Object data = response.getData();
        if (!(data instanceof DashboardSummaryResponse dashboardSummaryResponse)) {
            throw new AuthClientException("Dữ liệu dashboard không hợp lệ.");
        }
        return dashboardSummaryResponse;
    }
}
