package com.brewmaster.shared.protocol;

import java.io.Serializable;

public class RequestEnvelope<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private CommandType type;
    private String authToken;
    private T payload;

    public RequestEnvelope() {
    }

    public RequestEnvelope(String requestId, CommandType type, String authToken, T payload) {
        this.requestId = requestId;
        this.type = type;
        this.authToken = authToken;
        this.payload = payload;
    }

    public String getRequestId() {
        return requestId;
    }

    public CommandType getType() {
        return type;
    }

    public String getAuthToken() {
        return authToken;
    }

    public T getPayload() {
        return payload;
    }
}
