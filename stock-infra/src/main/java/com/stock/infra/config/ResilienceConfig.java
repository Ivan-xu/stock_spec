package com.stock.infra.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ResilienceConfig {

    private final InfraProperties infraProperties;

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig defaultConfig = CircuitBreakerConfig.custom()
                .failureRateThreshold(infraProperties.getCircuitBreaker().getFailureRateThreshold())
                .slowCallRateThreshold(infraProperties.getCircuitBreaker().getSlowCallRateThreshold())
                .slowCallDurationThreshold(Duration.ofMillis(
                        infraProperties.getCircuitBreaker().getSlowCallDurationThreshold()))
                .permittedNumberOfCallsInHalfOpenState(
                        infraProperties.getCircuitBreaker().getPermittedNumberOfCallsInHalfOpenState())
                .slidingWindowSize((int) infraProperties.getCircuitBreaker().getSlidingWindowSize())
                .minimumNumberOfCalls((int) infraProperties.getCircuitBreaker().getMinimumNumberOfCalls())
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .build();

        return CircuitBreakerRegistry.of(defaultConfig);
    }

    @Bean
    public CircuitBreaker defaultCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker(infraProperties.getCircuitBreaker().getName());
    }

    @Bean
    public TimeLimiterRegistry timeLimiterRegistry() {
        TimeLimiterConfig defaultConfig = TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(5))
                .cancelRunningFuture(true)
                .build();

        return TimeLimiterRegistry.of(defaultConfig);
    }

    @Bean
    public TimeLimiter defaultTimeLimiter(TimeLimiterRegistry registry) {
        return registry.timeLimiter("default");
    }
}
