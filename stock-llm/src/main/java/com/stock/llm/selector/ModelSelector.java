package com.stock.llm.selector;

import com.stock.llm.config.LLMConfig;
import com.stock.llm.gateway.LLMGateway;
import com.stock.common.enums.AgentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModelSelector {

    private final LLMGateway llmGateway;
    private final Map<AgentType, String> agentModelMapping = new ConcurrentHashMap<>();

    public ModelSelector(LLMGateway llmGateway) {
        this.llmGateway = llmGateway;
        initializeDefaultMappings();
    }

    private void initializeDefaultMappings() {
        agentModelMapping.put(AgentType.RESEARCHER, "gpt-4");
        agentModelMapping.put(AgentType.TECHNICAL_ANALYST, "gpt-4-turbo");
        agentModelMapping.put(AgentType.SENTIMENT_ANALYST, "gpt-4");
        agentModelMapping.put(AgentType.INVESTMENT_MANAGER, "gpt-4");
    }

    public LLMConfig selectModel(AgentType agentType) {
        String modelName = agentModelMapping.getOrDefault(agentType, "gpt-4");
        return llmGateway.getProviderConfig("default").toBuilder()
                .modelName(modelName)
                .build();
    }

    public LLMConfig selectModel(AgentType agentType, String customModel) {
        return selectModel(agentType).toBuilder()
                .modelName(customModel)
                .build();
    }

    public Mono<LLMConfig> selectModelAsync(AgentType agentType) {
        return Mono.fromCallable(() -> selectModel(agentType));
    }

    public void registerModelMapping(AgentType agentType, String modelName) {
        agentModelMapping.put(agentType, modelName);
        log.info("Registered model {} for agent type {}", modelName, agentType);
    }

    public String getCurrentModel(AgentType agentType) {
        return agentModelMapping.getOrDefault(agentType, "gpt-4");
    }

    public Map<AgentType, String> getAllMappings() {
        return Map.copyOf(agentModelMapping);
    }

    public LLMConfig selectModelForComplexTask(AgentType agentType) {
        return selectModel(agentType).toBuilder()
                .maxTokens(4000)
                .temperature(0.5)
                .build();
    }

    public LLMConfig selectModelForCreativeTask(AgentType agentType) {
        return selectModel(agentType).toBuilder()
                .temperature(0.9)
                .topP(0.95)
                .build();
    }
}
