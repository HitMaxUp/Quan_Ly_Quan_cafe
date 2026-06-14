package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.PingRequest;
import com.brewmaster.shared.dto.response.PingResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.UUID;

public class SocketClient {
    private final ClientConnectionManager connectionManager;
    private final ReconnectStrategy reconnectStrategy;

    public SocketClient() {
        this(new ClientConnectionManager(), new ReconnectStrategy());
    }

    public SocketClient(ClientConnectionManager connectionManager, ReconnectStrategy reconnectStrategy) {
        this.connectionManager = connectionManager;
        this.reconnectStrategy = reconnectStrategy;
    }

    public ResponseEnvelope<?> send(RequestEnvelope<?> request) throws AuthClientException {
        IOException lastIoException = null;
        for (int attempt = 1; attempt <= reconnectStrategy.getMaxAttempts(); attempt++) {
            try {
                return sendOnce(request);
            } catch (IOException exception) {
                lastIoException = exception;
                waitBeforeRetry(attempt);
            } catch (ClassNotFoundException exception) {
                throw new AuthClientException("Không đọc được phản hồi từ server.", exception);
            }
        }
        throw new AuthClientException("Không thể kết nối tới server.", lastIoException);
    }

    public PingResponse ping(String clientId) throws AuthClientException {
        ResponseEnvelope<?> response = send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                CommandType.PING,
                null,
                new PingRequest(clientId)
        ));

        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        Object data = response.getData();
        if (!(data instanceof PingResponse pingResponse)) {
            throw new AuthClientException("Dữ liệu ping từ server không hợp lệ.");
        }
        return pingResponse;
    }

    private ResponseEnvelope<?> sendOnce(RequestEnvelope<?> request) throws IOException, ClassNotFoundException, AuthClientException {
        try (Socket socket = connectionManager.open();
             ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream())) {
            outputStream.writeObject(request);
            outputStream.flush();

            Object response = inputStream.readObject();
            if (!(response instanceof ResponseEnvelope<?> envelope)) {
                throw new AuthClientException("Phản hồi từ server không hợp lệ.");
            }
            return envelope;
        }
    }

    private void waitBeforeRetry(int attempt) throws AuthClientException {
        try {
            reconnectStrategy.waitBeforeRetry(attempt);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AuthClientException("Kết nối tới server bị gián đoạn.", exception);
        }
    }
}
