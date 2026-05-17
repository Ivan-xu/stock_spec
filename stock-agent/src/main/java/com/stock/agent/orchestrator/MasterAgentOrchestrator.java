package com.stock.agent.orchestrator;

import com.stock.agent.core.SubAgent;
import com.stock.agent.state.PipelineStateManager;
import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import com.stock.common.enums.TaskState;
import com.stock.common.models.StockQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MasterAgentOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(MasterAgentOrchestrator.class);

    private final Map<AgentType, SubAgent> agentRegistry;
    private final PipelineStateManager stateManager;

    public MasterAgentOrchestrator(List<SubAgent> agents, PipelineStateManager stateManager) {
        this.agentRegistry = agents.stream()
                .collect(Collectors.toMap(SubAgent::getAgentType, Function.identity()));
        this.stateManager = stateManager;
    }

    public Mono<PipelineContext> executePipeline(StockQuery query) {
        String pipelineId = UUID.randomUUID().toString();
        log.info("Starting pipeline execution: {}", pipelineId);

        PipelineContext context = stateManager.createContext(
                pipelineId,
                query.getStockCode(),
                query.getStockName()
        );
        context.setQuery(query);

        return processPipeline(context)
                .then(Mono.defer(() -> Mono.just(stateManager.getContext(pipelineId))))
                .doOnError(error -> {
                    log.error("Pipeline {} failed: {}", pipelineId, error.getMessage());
                    stateManager.markPipelineStatus(pipelineId, PipelineContext.PipelineStatus.FAILED);
                })
                .doOnSuccess(ctx -> {
                    if (ctx != null && ctx.getStatus() != PipelineContext.PipelineStatus.FAILED) {
                        stateManager.markPipelineStatus(pipelineId, PipelineContext.PipelineStatus.COMPLETED);
                        log.info("Pipeline {} completed successfully", pipelineId);
                    }
                });
    }

    private Mono<Void> processPipeline(PipelineContext context) {
        List<SubAgent> executionOrder = getExecutionOrder(context);

        return Flux.fromIterable(executionOrder)
                .flatMap(agent -> executeAgent(agent, context))
                .then();
    }

    private List<SubAgent> getExecutionOrder(PipelineContext context) {
        List<AgentType> defaultOrder = List.of(
                AgentType.RESEARCHER,
                AgentType.TECHNICAL_ANALYST,
                AgentType.SENTIMENT_ANALYST,
                AgentType.INVESTMENT_MANAGER
        );

        if (context.getQuery() != null && context.getQuery().getAnalysisTypes() != null) {
            return context.getQuery().getAnalysisTypes().stream()
                    .map(type -> {
                        try {
                            return AgentType.valueOf(type.toUpperCase());
                        } catch (IllegalArgumentException e) {
                            log.warn("Unknown agent type: {}", type);
                            return null;
                        }
                    })
                    .filter(type -> type != null && agentRegistry.containsKey(type))
                    .map(agentRegistry::get)
                    .collect(Collectors.toList());
        }

        return defaultOrder.stream()
                .map(agentRegistry::get)
                .collect(Collectors.toList());
    }

    private Mono<Void> executeAgent(SubAgent agent, PipelineContext context) {
        String pipelineId = context.getPipelineId();
        AgentType agentType = agent.getAgentType();

        log.info("Executing agent {} for pipeline {}", agentType, pipelineId);

        return Mono.just(agent)
                .filterWhen(a -> Mono.fromCallable(() -> a.canHandle(context)))
                .switchIfEmpty(Mono.error(new IllegalStateException(
                        "Agent " + agentType + " cannot handle this context")))
                .flatMap(a -> a.validateInput(context))
                .then(
                        stateManager.updateState(pipelineId, agentType, TaskState.PROCESSING),
                        Mono.fromRunnable(() -> log.debug("Agent {} state updated to PROCESSING", agentType))
                )
                .then(agent.execute(context))
                .then(
                        Mono.fromRunnable(() -> {
                            stateManager.updateState(pipelineId, agentType, TaskState.COMPLETED);
                            log.info("Agent {} completed for pipeline {}", agentType, pipelineId);
                        })
                )
                .onErrorResume(error -> {
                    log.error("Agent {} failed for pipeline {}: {}",
                            agentType, pipelineId, error.getMessage());
                    stateManager.updateState(pipelineId, agentType, TaskState.FAILED);
                    return Mono.empty();
                });
    }

    public Mono<Void> cancelPipeline(String pipelineId) {
        PipelineContext context = stateManager.getContext(pipelineId);
        if (context == null) {
            return Mono.error(new IllegalArgumentException("Pipeline not found: " + pipelineId));
        }

        log.info("Cancelling pipeline {}", pipelineId);
        stateManager.markPipelineStatus(pipelineId, PipelineContext.PipelineStatus.CANCELLED);

        return Flux.fromIterable(context.getAgentStates().entrySet())
                .filter(entry -> entry.getValue() == TaskState.QUEUED ||
                        entry.getValue() == TaskState.PROCESSING)
                .doOnNext(entry -> stateManager.updateState(pipelineId, entry.getKey(), TaskState.CANCELLED))
                .then();
    }

    public PipelineContext getPipelineStatus(String pipelineId) {
        return stateManager.getContext(pipelineId);
    }
}
