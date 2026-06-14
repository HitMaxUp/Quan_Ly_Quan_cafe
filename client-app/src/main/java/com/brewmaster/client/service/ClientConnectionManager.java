package com.brewmaster.client.service;

import com.brewmaster.shared.constants.AppConstants;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ClientConnectionManager {
    private static final int DEFAULT_CONNECT_TIMEOUT_MILLIS = 5_000;
    private static final int DEFAULT_READ_TIMEOUT_MILLIS = 10_000;

    private final String host;
    private final int port;
    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;

    public ClientConnectionManager() {
        this(AppConstants.DEFAULT_SERVER_HOST, AppConstants.DEFAULT_SERVER_PORT);
    }

    public ClientConnectionManager(String host, int port) {
        this(host, port, DEFAULT_CONNECT_TIMEOUT_MILLIS, DEFAULT_READ_TIMEOUT_MILLIS);
    }

    public ClientConnectionManager(String host, int port, int connectTimeoutMillis, int readTimeoutMillis) {
        this.host = host;
        this.port = port;
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public Socket open() throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), connectTimeoutMillis);
        socket.setSoTimeout(readTimeoutMillis);
        return socket;
    }
}
