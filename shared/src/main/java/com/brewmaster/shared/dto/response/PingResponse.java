package com.brewmaster.shared.dto.response;

import java.io.Serializable;
import java.time.Instant;

public class PingResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private String status;
    private Instant serverTime;

    public PingResponse() {
    }

    public PingResponse(String status, Instant serverTime) {
        this.status = status;
        this.serverTime = serverTime;
    }

    public String getStatus() {
        return status;
    }

    public Instant getServerTime() {
        return serverTime;
    }
}
