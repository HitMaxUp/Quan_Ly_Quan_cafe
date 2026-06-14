package com.brewmaster.client.service;

import com.brewmaster.shared.constants.AppConstants;
import com.brewmaster.shared.dto.request.ChangePasswordRequest;
import com.brewmaster.shared.dto.request.LoginRequest;
import com.brewmaster.shared.dto.response.LoginResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.UUID;

public class AuthClientService {
    private final SocketClient socketClient;

    public AuthClientService() {
        this(AppConstants.DEFAULT_SERVER_HOST, AppConstants.DEFAULT_SERVER_PORT);
    }

    public AuthClientService(String host, int port) {
        this(new SocketClient(new ClientConnectionManager(host, port), new ReconnectStrategy()));
    }

    public AuthClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public LoginResponse login(String username, String password) throws AuthClientException {
        RequestEnvelope<LoginRequest> request = new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.LOGIN,
                null,
                new LoginRequest(username, password)
        );

        ResponseEnvelope<?> envelope = socketClient.send(request);
        if (!envelope.isSuccess()) {
            throw new AuthClientException(envelope.getMessage());
        }

        Object data = envelope.getData();
        if (!(data instanceof LoginResponse loginResponse)) {
            throw new AuthClientException("Dữ liệu đăng nhập từ server không hợp lệ.");
        }

        return loginResponse;
    }

    public void logout() throws AuthClientException {
        ResponseEnvelope<?> envelope = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.LOGOUT,
                ClientSession.getAuthToken(),
                null
        ));
        if (!envelope.isSuccess()) {
            throw new AuthClientException(envelope.getMessage());
        }
        ClientSession.clear();
    }

    public void changePassword(String currentPassword, String newPassword) throws AuthClientException {
        ResponseEnvelope<?> envelope = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.AUTH_CHANGE_PASSWORD,
                ClientSession.getAuthToken(),
                new ChangePasswordRequest(currentPassword, newPassword)
        ));
        if (!envelope.isSuccess()) {
            throw new AuthClientException(envelope.getMessage());
        }
    }
}
