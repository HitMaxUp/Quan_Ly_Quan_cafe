package com.brewmaster.client.service;

public class ReconnectStrategy {
    private static final int DEFAULT_MAX_ATTEMPTS = 3;
    private static final long DEFAULT_DELAY_MILLIS = 300L;

    private final int maxAttempts;
    private final long delayMillis;

    public ReconnectStrategy() {
        this(DEFAULT_MAX_ATTEMPTS, DEFAULT_DELAY_MILLIS);
    }

    public ReconnectStrategy(int maxAttempts, long delayMillis) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        if (delayMillis < 0) {
            throw new IllegalArgumentException("delayMillis must be zero or positive");
        }
        this.maxAttempts = maxAttempts;
        this.delayMillis = delayMillis;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void waitBeforeRetry(int attempt) throws InterruptedException {
        if (attempt < maxAttempts && delayMillis > 0) {
            Thread.sleep(delayMillis);
        }
    }
}
