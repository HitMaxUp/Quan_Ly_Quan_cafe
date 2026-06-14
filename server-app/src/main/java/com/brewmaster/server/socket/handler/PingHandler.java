package com.brewmaster.server.socket.handler;

import com.brewmaster.server.socket.ResponseBuilder;
import com.brewmaster.shared.dto.request.PingRequest;
import com.brewmaster.shared.dto.response.PingResponse;
import com.brewmaster.shared.protocol.RequestEnvelope;
import com.brewmaster.shared.protocol.ResponseEnvelope;

import java.time.Instant;

public class PingHandler {
    public ResponseEnvelope<PingResponse> handle(RequestEnvelope<PingRequest> request) {
        return ResponseBuilder.success(
                request.getRequestId(),
                "PONG",
                new PingResponse("PONG", Instant.now())
        );
    }
}
