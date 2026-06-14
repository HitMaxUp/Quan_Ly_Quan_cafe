package com.brewmaster.server.socket;

import com.brewmaster.server.socket.handler.PingHandler;
import com.brewmaster.shared.dto.request.PingRequest;
import com.brewmaster.shared.dto.response.PingResponse;
import com.brewmaster.shared.protocol.CommandType;
import com.brewmaster.shared.protocol.ErrorCode;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;
import org.junit.jupiter.api.Test;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TcpServerConcurrencyTest {
    private static final int CLIENT_COUNT = 8;

    @Test
    void handlesMultiplePingClientsAtTheSameTime() throws Exception {
        TcpServer server = new TcpServer(
                0,
                new RequestDispatcher(null, new PingHandler()),
                new ClientConnectionManager()
        );
        Thread serverThread = new Thread(server::start, "test-tcp-server");
        serverThread.setDaemon(true);
        serverThread.start();

        int port = waitForBoundPort(server);
        ExecutorService clients = Executors.newFixedThreadPool(CLIENT_COUNT);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<ResponseEnvelope<?>>> futures = new ArrayList<>();

        for (int index = 0; index < CLIENT_COUNT; index++) {
            int clientIndex = index;
            futures.add(clients.submit(sendPingWhenReleased(port, startGate, clientIndex)));
        }

        startGate.countDown();
        for (Future<ResponseEnvelope<?>> future : futures) {
            ResponseEnvelope<?> response = future.get(5, TimeUnit.SECONDS);
            assertTrue(response.isSuccess());
            assertEquals(ErrorCode.OK, response.getCode());
            assertInstanceOf(PingResponse.class, response.getData());
        }

        clients.shutdownNow();
        server.stop();
        assertTrue(clients.awaitTermination(5, TimeUnit.SECONDS));
    }

    private static Callable<ResponseEnvelope<?>> sendPingWhenReleased(int port, CountDownLatch startGate, int clientIndex) {
        return () -> {
            startGate.await();
            try (Socket socket = new Socket("localhost", port);
                 ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream())) {
                socket.setSoTimeout(5_000);
                RequestEnvelope<PingRequest> request = new RequestEnvelope<>(
                        UUID.randomUUID().toString(),
                        CommandType.PING,
                        null,
                        new PingRequest("client-" + clientIndex)
                );
                outputStream.writeObject(request);
                outputStream.flush();

                Object response = inputStream.readObject();
                return assertInstanceOf(ResponseEnvelope.class, response);
            }
        };
    }

    private static int waitForBoundPort(TcpServer server) throws InterruptedException {
        long deadlineNanos = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadlineNanos) {
            int port = server.getBoundPort();
            if (port > 0) {
                return port;
            }
            Thread.sleep(20);
        }
        throw new AssertionError("Server did not bind a port in time.");
    }
}
