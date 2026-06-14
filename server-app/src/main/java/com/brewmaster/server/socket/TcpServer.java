package com.brewmaster.server.socket;

import com.brewmaster.shared.protocol.ResponseEnvelope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TcpServer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TcpServer.class);
    private static final int THREAD_POOL_SIZE = 12;
    private static final int READ_TIMEOUT_MILLIS = 15_000;

    private final int port;
    private final RequestDispatcher requestDispatcher;
    private final ClientConnectionManager connectionManager;
    private final ExecutorService clientExecutor;
    private volatile boolean running;
    private volatile ServerSocket serverSocket;

    public TcpServer(int port, RequestDispatcher requestDispatcher, ClientConnectionManager connectionManager) {
        this.port = port;
        this.requestDispatcher = requestDispatcher;
        this.connectionManager = connectionManager;
        this.clientExecutor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    }

    public void start() {
        LOGGER.info("BrewMaster TCP server starting on port {}", port);
        running = true;
        try (ServerSocket openedSocket = new ServerSocket(port)) {
            serverSocket = openedSocket;
            LOGGER.info("BrewMaster TCP server listening on port {}", getBoundPort());
            while (running && !Thread.currentThread().isInterrupted()) {
                Socket clientSocket = openedSocket.accept();
                clientExecutor.submit(() -> handleClient(clientSocket));
            }
        } catch (SocketException exception) {
            if (running) {
                LOGGER.error("TCP server socket error", exception);
            }
        } catch (IOException exception) {
            LOGGER.error("TCP server stopped unexpectedly", exception);
        } finally {
            running = false;
            shutdownExecutor();
        }
    }

    public void stop() {
        running = false;
        ServerSocket socketToClose = serverSocket;
        if (socketToClose != null && !socketToClose.isClosed()) {
            try {
                socketToClose.close();
            } catch (IOException exception) {
                LOGGER.warn("Unable to close TCP server socket", exception);
            }
        }
        shutdownExecutor();
    }

    public int getBoundPort() {
        ServerSocket socket = serverSocket;
        return socket == null ? port : socket.getLocalPort();
    }

    public int getActiveConnectionCount() {
        return connectionManager.activeCount();
    }

    private void handleClient(Socket clientSocket) {
        ClientConnection connection = connectionManager.register(clientSocket);
        try (Socket socket = clientSocket;
             ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream())) {
            socket.setSoTimeout(READ_TIMEOUT_MILLIS);
            Object incoming = inputStream.readObject();
            ResponseEnvelope<?> response = requestDispatcher.dispatch(incoming);
            outputStream.writeObject(response);
            outputStream.flush();
        } catch (EOFException exception) {
            LOGGER.warn("Client disconnected before completing request");
        } catch (IOException | ClassNotFoundException exception) {
            LOGGER.warn("Unable to process client request", exception);
        } finally {
            connectionManager.unregister(connection.getId());
        }
    }

    private void shutdownExecutor() {
        clientExecutor.shutdown();
        try {
            if (!clientExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                clientExecutor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            clientExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
