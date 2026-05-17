package com.stock.llm.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LLMConfig {
    private String provider;
    private String modelName;
    private String apiKey;
    private String endpoint;
    private int maxTokens;
    private double temperature;
    private double topP;
    private int timeout;
    private int maxRetries;
    private CircuitBreakerConfig circuitBreakerConfig;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CircuitBreakerConfig {
        private int failureRateThreshold;
        private int waitDurationInOpenState;
        private int slidingWindowSize;
        private int minimumNumberOfCalls;
        private String name;
    }

    public static LLMConfig defaultConfig() {
        return LLMConfig.builder()
                .provider("openai")
                .modelName("gpt-4")
                .maxTokens(2000)
                .temperature(0.7)
                .topP(1.0)
                .timeout(30000)
                .maxRetries(3)
                .circuitBreakerConfig(CircuitBreakerConfig.builder()
                        .failureRateThreshold(50)
                        .waitDurationInOpenState(60000)
                        .slidingWindowSize(100)
                        .minimumNumberOfCalls(10)
                        .name("llm-circuit-breaker")
                        .build())
                .build();
    }
}
