package com.stock.agent.core;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
public abstract class AbstractAgent implements Agent {

    protected final String agentId;
    protected final AgentType agentType;
    protected volatile boolean available = true;

    protected AbstractAgent(AgentType agentType) {
        this.agentId = UUID.randomUUID().toString();
        this.agentType = agentType;
    }

    @Override
    public Mono<AgentResponse> execute(AgentRequest request) {
        if (!isAvailable()) {
            return Mono.just(AgentResponse.builder()
                    .requestId(request.getRequestId())
                    .agentId(agentId)
                    .agentType(agentType)
                    .status("UNAVAILABLE")
                    .errorMessage("Agent is not available")
                    .build());
        }

        LocalDateTime startTime = LocalDateTime.now();
        Long timeout = request.getTimeoutMs() != null ? request.getTimeoutMs() : 30000L;

        return Mono.fromCallable(() -> processRequest(request))
                .timeout(Duration.ofMillis(timeout))
                .subscribeOn(Schedulers.boundedElastic())
                .map(result -> buildSuccessResponse(request, result, startTime))
                .onErrorResume(error -> Mono.just(buildErrorResponse(request, error, startTime)))
                .doOnSuccess(response -> log.info("Agent {} executed request {} with status {}",
                        agentId, request.getRequestId(), response.getStatus()));
    }

    @Override
    public String getAgentId() {
        return agentId;
    }

    @Override
    public AgentType getAgentType() {
        return agentType;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    protected abstract String processRequest(AgentRequest request);

    private AgentResponse buildSuccessResponse(AgentRequest request, String result, LocalDateTime startTime) {
        LocalDateTime endTime = LocalDateTime.now();
        return AgentResponse.builder()
                .requestId(request.getRequestId())
                .agentId(agentId)
                .agentType(agentType)
                .status("SUCCESS")
                .result(result)
                .startTime(startTime)
                .endTime(endTime)
                .executionTimeMs(Duration.between(startTime, endTime).toMillis())
                .build();
    }

    private AgentResponse buildErrorResponse(AgentRequest request, Throwable error, LocalDateTime startTime) {
        LocalDateTime endTime = LocalDateTime.now();
        log.error("Agent {} error for request {}: {}", agentId, request.getRequestId(), error.getMessage());
        return AgentResponse.builder()
                .requestId(request.getRequestId())
                .agentId(agentId)
                .agentType(agentType)
                .status("ERROR")
                .errorMessage(error.getMessage())
                .startTime(startTime)
                .endTime(endTime)
                .executionTimeMs(Duration.between(startTime, endTime).toMillis())
                .build();
    }
}
