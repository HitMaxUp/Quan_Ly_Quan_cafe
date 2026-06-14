package com.brewmaster.client.service;

import com.brewmaster.shared.dto.request.CsvExportRequest;
import com.brewmaster.shared.dto.request.CsvImportRequest;
import com.brewmaster.shared.dto.response.CsvResultResponse;
import com.brewmaster.shared.enums.CsvEntityType;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.util.UUID;

public class CsvClientService {
    private final SocketClient socketClient;

    public CsvClientService() {
        this(new SocketClient());
    }

    public CsvClientService(SocketClient socketClient) {
        this.socketClient = socketClient;
    }

    public CsvResultResponse exportCsv(CsvEntityType entityType) throws AuthClientException {
        return expectCsvResult(send(CommandType.CSV_EXPORT, new CsvExportRequest(entityType)));
    }

    public CsvResultResponse importCsv(CsvEntityType entityType, String csvContent) throws AuthClientException {
        return expectCsvResult(send(CommandType.CSV_IMPORT, new CsvImportRequest(entityType, csvContent)));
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

    private static CsvResultResponse expectCsvResult(ResponseEnvelope<?> response) throws AuthClientException {
        Object data = response.getData();
        if (!(data instanceof CsvResultResponse csvResultResponse)) {
            throw new AuthClientException("Dữ liệu CSV không hợp lệ.");
        }
        return csvResultResponse;
    }
}
