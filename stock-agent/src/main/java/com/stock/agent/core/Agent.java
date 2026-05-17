package com.stock.agent.core;

import reactor.core.publisher.Mono;

public interface Agent {
    Mono<AgentResponse> execute(AgentRequest request);

    String getAgentId();

    AgentType getAgentType();

    boolean isAvailable();
}
