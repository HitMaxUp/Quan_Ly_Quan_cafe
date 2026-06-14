package com.brewmaster.server.socket;

import java.net.Socket;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class ClientConnectionManager {
    private final ConcurrentMap<String, ClientConnection> activeConnections = new ConcurrentHashMap<>();

    public ClientConnection register(Socket socket) {
        ClientConnection connection = new ClientConnection(socket.getRemoteSocketAddress());
        activeConnections.put(connection.getId(), connection);
        return connection;
    }

    public void unregister(String connectionId) {
        if (connectionId != null) {
            activeConnections.remove(connectionId);
        }
    }

    public Optional<ClientConnection> find(String connectionId) {
        return Optional.ofNullable(activeConnections.get(connectionId));
    }

    public int activeCount() {
        return activeConnections.size();
    }

    public Collection<ClientConnection> activeConnections() {
        return activeConnections.values();
    }
}
