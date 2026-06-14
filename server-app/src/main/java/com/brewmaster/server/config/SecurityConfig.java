package com.brewmaster.server.config;

public class SecurityConfig {
    private final String aesSecret;

    public SecurityConfig() {
        this(readRequired("AES_SECRET"));
    }

    public SecurityConfig(String aesSecret) {
        this.aesSecret = aesSecret;
    }

    public String getAesSecret() {
        return aesSecret;
    }

    private static String readRequired(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " is required");
        }
        return value;
    }
}
