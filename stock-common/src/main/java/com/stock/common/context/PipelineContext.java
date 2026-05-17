package com.stock.common.context;

import com.stock.common.enums.AgentType;
import com.stock.common.models.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@Builder
public class PipelineContext {
    private String pipelineId;
    private String stockCode;
    private String stockName;
    private StockQuery query;

    @Builder.Default
    private Map<AgentType, TaskState> agentStates = new ConcurrentHashMap<>();

    @Builder.Default
    private Map<AgentType, Object> agentResults = new ConcurrentHashMap<>();

    private ResearchResult researchResult;
    private TechnicalAnalysisResult technicalResult;
    private SentimentResult sentimentResult;
    private InvestmentAdvice finalAdvice;

    private List<String> errorMessages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private PipelineStatus status;

    public enum PipelineStatus {
        INITIATED,
        RUNNING,
        COMPLETED,
        FAILED,
        CANCELLED
    }

    public void updateAgentState(AgentType agentType, TaskState state) {
        this.agentStates.put(agentType, state);
        this.updatedAt = LocalDateTime.now();
    }

    public void setAgentResult(AgentType agentType, Object result) {
        this.agentResults.put(agentType, result);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isAllAgentsCompleted() {
        return agentStates.values().stream()
            .allMatch(state -> state == TaskState.COMPLETED);
    }

    public boolean hasFailed() {
        return agentStates.values().stream()
            .anyMatch(state -> state == TaskState.FAILED);
    }
}
