package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class PingRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String clientId;

    public PingRequest() {
    }

    public PingRequest(String clientId) {
        this.clientId = clientId;
    }

    public String getClientId() {
        return clientId;
    }
}
