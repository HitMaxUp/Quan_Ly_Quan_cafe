package com.brewmaster.client.service;

public class AuthClientException extends Exception {
    public AuthClientException(String message) {
        super(message);
    }

    public AuthClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
