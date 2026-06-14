package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.MenuItemDeleteRequest;
import com.brewmaster.shared.dto.request.MenuItemRequest;
import com.brewmaster.shared.dto.request.MenuItemSearchRequest;
import com.brewmaster.shared.dto.response.MenuItemResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.List;
import java.util.UUID;

public class MenuClientService {
    private final SocketClient socketClient;

    public MenuClientService() {
        this(new SocketClient());
    }

    public MenuClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public List<MenuItemResponse> listAll() throws AuthClientException {
        return expectMenuList(send(CommandType.MENU_LIST, null));
    }

    public List<MenuItemResponse> search(String keyword) throws AuthClientException {
        return expectMenuList(send(CommandType.MENU_SEARCH, new MenuItemSearchRequest(keyword)));
    }

    public MenuItemResponse create(MenuItemRequest request) throws AuthClientException {
        return expectMenuItem(send(CommandType.MENU_CREATE, request));
    }

    public MenuItemResponse update(MenuItemRequest request) throws AuthClientException {
        return expectMenuItem(send(CommandType.MENU_UPDATE, request));
    }

    public void delete(long id) throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.MENU_DELETE, new MenuItemDeleteRequest(id));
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

    private static MenuItemResponse expectMenuItem(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof MenuItemResponse menuItemResponse)) {
            throw new AuthClientException("Dữ liệu món không hợp lệ.");
        }
        return menuItemResponse;
    }

    private static List<MenuItemResponse> expectMenuList(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Danh sách menu không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof MenuItemResponse)) {
                throw new AuthClientException("Dữ liệu món trong danh sách không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(MenuItemResponse.class::cast)
                .toList();
    }
}
