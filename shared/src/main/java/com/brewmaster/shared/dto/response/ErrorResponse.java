package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.protocol.ErrorCode;

import java.io.Serializable;

public class ErrorResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private ErrorCode code;
    private String message;

    public ErrorResponse() {
    }

    public ErrorResponse(ErrorCode code, String message) {
        this.code = code;
        this.message = message;
    }

    public ErrorCode getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
