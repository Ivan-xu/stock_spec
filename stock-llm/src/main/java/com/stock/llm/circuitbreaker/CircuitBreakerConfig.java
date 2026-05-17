package com.stock.llm.circuitbreaker;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CircuitBreakerConfig {

    @Builder.Default
    private int failureRateThreshold = 50;

    @Builder.Default
    private int waitDurationInOpenState = 60000;

    @Builder.Default
    private int slidingWindowSize = 100;

    @Builder.Default
    private int minimumNumberOfCalls = 10;

    @Builder.Default
    private String name = "default-circuit-breaker";

    @Builder.Default
    private boolean automaticTransitionEnabled = true;

    @Builder.Default
    private int halfOpenMaxCalls = 5;

    public enum CircuitBreakerState {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    public static CircuitBreakerConfig createDefault() {
        return CircuitBreakerConfig.builder()
                .failureRateThreshold(50)
                .waitDurationInOpenState(60000)
                .slidingWindowSize(100)
                .minimumNumberOfCalls(10)
                .name("default-circuit-breaker")
                .automaticTransitionEnabled(true)
                .halfOpenMaxCalls(5)
                .build();
    }

    public static CircuitBreakerConfig createStrict() {
        return CircuitBreakerConfig.builder()
                .failureRateThreshold(30)
                .waitDurationInOpenState(120000)
                .slidingWindowSize(50)
                .minimumNumberOfCalls(20)
                .name("strict-circuit-breaker")
                .automaticTransitionEnabled(true)
                .halfOpenMaxCalls(3)
                .build();
    }

    public static CircuitBreakerConfig createPermissive() {
        return CircuitBreakerConfig.builder()
                .failureRateThreshold(70)
                .waitDurationInOpenState(30000)
                .slidingWindowSize(200)
                .minimumNumberOfCalls(5)
                .name("permissive-circuit-breaker")
                .automaticTransitionEnabled(true)
                .halfOpenMaxCalls(10)
                .build();
    }
}
