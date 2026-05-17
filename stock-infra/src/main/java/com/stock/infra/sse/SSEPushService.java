package com.stock.infra.sse;

import com.stock.common.enums.AgentType;
import com.stock.common.enums.TaskState;
import com.stock.common.events.AgentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SSEPushService {

    private final Map<String, Sinks.Many<SSEMessage>> clientSinks = new ConcurrentHashMap<>();

    public String subscribe(String clientId) {
        Sinks.Many<SSEMessage> sink = Sinks.many().multicast().onBackpressureBuffer();
        clientSinks.put(clientId, sink);

        log.info("Client {} subscribed to SSE events", clientId);

        return clientId;
    }

    public void unsubscribe(String clientId) {
        clientSinks.remove(clientId);
        log.info("Client {} unsubscribed from SSE events", clientId);
    }

    public void pushEvent(String clientId, AgentEvent event) {
        Sinks.Many<SSEMessage> sink = clientSinks.get(clientId);
        if (sink != null) {
            SSEMessage message = SSEMessage.builder()
                    .type("AGENT_EVENT")
                    .pipelineId(event.getPipelineId())
                    .agentType(event.getAgentType())
                    .state(event.getCurrentState())
                    .message(event.getMessage())
                    .timestamp(event.getTimestamp())
                    .build();

            sink.emitNext(message, Sinks.EmitFailureHandler.FAIL_FAST);
            log.debug("Pushed event to client {}: {}", clientId, event.getAgentType());
        }
    }

    public void pushProgress(String clientId, String pipelineId, AgentType agentType, double progress) {
        Sinks.Many<SSEMessage> sink = clientSinks.get(clientId);
        if (sink != null) {
            SSEMessage message = SSEMessage.builder()
                    .type("PROGRESS_UPDATE")
                    .pipelineId(pipelineId)
                    .agentType(agentType)
                    .progress(progress)
                    .build();

            sink.emitNext(message, Sinks.EmitFailureHandler.FAIL_FAST);
        }
    }

    public void pushError(String clientId, String pipelineId, String errorMessage) {
        Sinks.Many<SSEMessage> sink = clientSinks.get(clientId);
        if (sink != null) {
            SSEMessage message = SSEMessage.builder()
                    .type("ERROR")
                    .pipelineId(pipelineId)
                    .message(errorMessage)
                    .build();

            sink.emitNext(message, Sinks.EmitFailureHandler.FAIL_FAST);
            log.error("Pushed error to client {}: {}", clientId, errorMessage);
        }
    }

    public void pushCompletion(String clientId, String pipelineId, String resultSummary) {
        Sinks.Many<SSEMessage> sink = clientSinks.get(clientId);
        if (sink != null) {
            SSEMessage message = SSEMessage.builder()
                    .type("COMPLETION")
                    .pipelineId(pipelineId)
                    .message(resultSummary)
                    .build();

            sink.emitNext(message, Sinks.EmitFailureHandler.FAIL_FAST);
            log.info("Pushed completion to client {}", clientId);
        }
    }

    public Flux<SSEMessage> getEventStream(String clientId) {
        Sinks.Many<SSEMessage> sink = clientSinks.get(clientId);
        if (sink == null) {
            return Flux.empty();
        }

        return sink.asFlux()
                .mergeWith(Flux.interval(Duration.ofSeconds(30))
                        .map(tick -> SSEMessage.builder()
                                .type("HEARTBEAT")
                                .timestamp(java.time.LocalDateTime.now())
                                .build()))
                .doOnCancel(() -> {
                    log.debug("SSE stream cancelled for client {}", clientId);
                    unsubscribe(clientId);
                });
    }

    public int getActiveClientCount() {
        return clientSinks.size();
    }

    public boolean isClientSubscribed(String clientId) {
        return clientSinks.containsKey(clientId);
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SSEMessage {
        private String type;
        private String pipelineId;
        private AgentType agentType;
        private TaskState state;
        private String message;
        private Double progress;
        private java.time.LocalDateTime timestamp;
    }
}
