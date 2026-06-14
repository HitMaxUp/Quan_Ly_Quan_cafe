package com.brewmaster.shared.protocol;

import com.brewmaster.shared.dto.response.ErrorResponse;

import java.io.Serializable;

public class ResponseEnvelope<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private boolean success;
    private ErrorCode code;
    private String message;
    private T data;
    private ErrorResponse error;

    public ResponseEnvelope() {
    }

    public ResponseEnvelope(String requestId, boolean success, ErrorCode code, String message, T data) {
        this(requestId, success, code, message, data, success ? null : new ErrorResponse(code, message));
    }

    public ResponseEnvelope(String requestId, boolean success, ErrorCode code, String message, T data, ErrorResponse error) {
        this.requestId = requestId;
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.error = error;
    }

    public String getRequestId() {
        return requestId;
    }

    public boolean isSuccess() {
        return success;
    }

    public ErrorCode getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public ErrorResponse getError() {
        return error;
    }
}
