package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.EmployeeDeleteRequest;
import com.brewmaster.shared.dto.request.EmployeeRequest;
import com.brewmaster.shared.dto.response.EmployeeResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.List;
import java.util.UUID;

public class EmployeeClientService {
    private final SocketClient socketClient;

    public EmployeeClientService() {
        this(new SocketClient());
    }

    public EmployeeClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public List<EmployeeResponse> listAll() throws AuthClientException {
        ResponseEnvelope<?> response = send(CommandType.EMPLOYEE_LIST, null);
        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            throw new AuthClientException("Danh sách nhân viên không hợp lệ.");
        }
        for (Object item : rawList) {
            if (!(item instanceof EmployeeResponse)) {
                throw new AuthClientException("Dữ liệu nhân viên trong danh sách không hợp lệ.");
            }
        }
        return rawList.stream()
                .map(EmployeeResponse.class::cast)
                .toList();
    }

    public EmployeeResponse create(EmployeeRequest request) throws AuthClientException {
        return expectEmployee(send(CommandType.EMPLOYEE_CREATE, request));
    }

    public EmployeeResponse update(EmployeeRequest request) throws AuthClientException {
        return expectEmployee(send(CommandType.EMPLOYEE_UPDATE, request));
    }

    public void delete(long employeeId) throws AuthClientException {
        send(CommandType.EMPLOYEE_DELETE, new EmployeeDeleteRequest(employeeId));
    }

    private ResponseEnvelope<?> send(CommandType commandType, Object payload) throws AuthClientException {
        String authToken = ClientSession.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            throw new AuthClientException("Phiên đăng nhập không hợp lệ.");
        }
        ResponseEnvelope<?> response = socketClient.send(new RequestEnvelope<>(
                UUID.randomUUID().toString(),
                commandType,
                authToken,
                payload
        ));
        if (!response.isSuccess()) {
            throw new AuthClientException(response.getMessage());
        }
        return response;
    }

    private static EmployeeResponse expectEmployee(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof EmployeeResponse employeeResponse)) {
            throw new AuthClientException("Dữ liệu nhân viên không hợp lệ.");
        }
        return employeeResponse;
    }
}
