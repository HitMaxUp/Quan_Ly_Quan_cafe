package com.brewmaster.server.config;

public class ServerConfig {
    public static final int DEFAULT_PORT = 9000;

    private final int serverPort;

    public ServerConfig() {
        this.serverPort = readInt("SERVER_PORT", DEFAULT_PORT);
    }

    public int getServerPort() {
        return serverPort;
    }

    private static int readInt(String name, int defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }
}
