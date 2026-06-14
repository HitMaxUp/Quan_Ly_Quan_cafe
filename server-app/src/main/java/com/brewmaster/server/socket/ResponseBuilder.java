package com.brewmaster.server.socket;

import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.ResponseEnvelope;

public final class ResponseBuilder {
    private ResponseBuilder() {
    }

    public static <T> ResponseEnvelope<T> success(String requestId, String message, T data) {
        return new ResponseEnvelope<>(requestId, true, ErrorCode.OK, message, data);
    }

    public static ResponseEnvelope<Void> failure(String requestId, ErrorCode code, String message) {
        return new ResponseEnvelope<>(requestId, false, code, message, null);
    }
}
