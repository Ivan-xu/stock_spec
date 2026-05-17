package com.stock.agent.core;

import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import reactor.core.publisher.Mono;

public interface SubAgent {
    AgentType getAgentType();

    String getAgentName();

    Mono<Void> execute(PipelineContext context);

    Mono<Void> validateInput(PipelineContext context);

    boolean canHandle(PipelineContext context);
}
