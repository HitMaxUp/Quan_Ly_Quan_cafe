package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.CafeTableDeleteRequest;
import com.brewmaster.shared.dto.request.CafeTableRequest;
import com.brewmaster.shared.dto.response.CafeTableResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.List;
import java.util.UUID;

public class TableClientService {
    private final SocketClient socketClient;

    public TableClientService() {
        this(new SocketClient());
    }

    public TableClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public List<CafeTableResponse> listAll() throws AuthClientException {
        return expectTableList(send(CommandType.TABLE_LIST, null));
    }

    public CafeTableResponse create(CafeTableRequest request) throws AuthClientException {
        return expectTable(send(CommandType.TABLE_CREATE, request));
    }

    public CafeTableResponse update(CafeTableRequest request) throws AuthClientException {
        return expectTable(send(CommandType.TABLE_UPDATE, request));
    }

    public void delete(long id) throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.TABLE_DELETE, new CafeTableDeleteRequest(id));
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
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

    private static CafeTableResponse expectTable(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof CafeTableResponse tableResponse)) {
            throw new AuthClientException("Dữ liệu bàn không hợp lệ.");
        }
        return tableResponse;
    }

    private static List<CafeTableResponse> expectTableList(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Danh sách bàn không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof CafeTableResponse)) {
                throw new AuthClientException("Dữ liệu bàn trong danh sách không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(CafeTableResponse.class::cast)
                .toList();
    }
}
