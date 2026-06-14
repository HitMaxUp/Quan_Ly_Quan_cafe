package com.brewmaster.server.socket;

import java.net.SocketAddress;
import java.time.Instant;
import java.util.UUID;

public class ClientConnection {
    private final String id;
    private final SocketAddress remoteAddress;
    private final Instant connectedAt;

    public ClientConnection(SocketAddress remoteAddress) {
        this.id = UUID.randomUUID().toString();
        this.remoteAddress = remoteAddress;
        this.connectedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public SocketAddress getRemoteAddress() {
        return remoteAddress;
    }

    public Instant getConnectedAt() {
        return connectedAt;
    }
}
