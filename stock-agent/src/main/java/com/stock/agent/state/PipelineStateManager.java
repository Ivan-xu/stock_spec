package com.stock.agent.state;

import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import com.stock.common.enums.TaskState;
import com.stock.common.events.AgentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PipelineStateManager {

    private final Map<String, PipelineContext> contexts = new ConcurrentHashMap<>();
    private final Sinks.Many<AgentEvent> eventSink = Sinks.many().multicast().onBackpressureBuffer();

    public PipelineContext createContext(String pipelineId, String stockCode, String stockName) {
        PipelineContext context = PipelineContext.builder()
                .pipelineId(pipelineId)
                .stockCode(stockCode)
                .stockName(stockName)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .status(PipelineContext.PipelineStatus.INITIATED)
                .build();
        contexts.put(pipelineId, context);
        return context;
    }

    public PipelineContext getContext(String pipelineId) {
        return contexts.get(pipelineId);
    }

    public void updateState(String pipelineId, AgentType agentType, TaskState state) {
        PipelineContext context = contexts.get(pipelineId);
        if (context != null) {
            TaskState previousState = context.getAgentStates().get(agentType);
            context.updateAgentState(agentType, state);

            AgentEvent event = AgentEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .pipelineId(pipelineId)
                    .agentType(agentType)
                    .previousState(previousState)
                    .currentState(state)
                    .timestamp(LocalDateTime.now())
                    .build();

            eventSink.emitNext(event, Sinks.EmitFailureHandler.FAIL_FAST);
        }
    }

    public void setResult(String pipelineId, AgentType agentType, Object result) {
        PipelineContext context = contexts.get(pipelineId);
        if (context != null) {
            context.setAgentResult(agentType, result);
            context.setUpdatedAt(LocalDateTime.now());
        }
    }

    public void markPipelineStatus(String pipelineId, PipelineContext.PipelineStatus status) {
        PipelineContext context = contexts.get(pipelineId);
        if (context != null) {
            context.setStatus(status);
            context.setUpdatedAt(LocalDateTime.now());
        }
    }

    public Flux<AgentEvent> getEventStream() {
        return eventSink.asFlux();
    }

    public void removeContext(String pipelineId) {
        contexts.remove(pipelineId);
    }

    public boolean hasActivePipeline(String pipelineId) {
        return contexts.containsKey(pipelineId);
    }
}
