package com.stock.infra.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "stock.infra")
public class InfraProperties {
    private RedisProperties redis = new RedisProperties();
    private DatabaseProperties database = new DatabaseProperties();
    private CircuitBreakerProperties circuitBreaker = new CircuitBreakerProperties();
    private RateLimiterProperties rateLimiter = new RateLimiterProperties();

    @Data
    public static class RedisProperties {
        private String host = "localhost";
        private int port = 6379;
        private String password;
        private int timeout = 3000;
        private int maxActive = 100;
        private int maxIdle = 10;
        private int minIdle = 5;
    }

    @Data
    public static class DatabaseProperties {
        private String host = "localhost";
        private int port = 5432;
        private String database;
        private String username;
        private String password;
        private int maxPoolSize = 20;
        private int minIdle = 5;
    }

    @Data
    public static class CircuitBreakerProperties {
        private String name = "default";
        private int failureRateThreshold = 50;
        private int slowCallRateThreshold = 80;
        private long slowCallDurationThreshold = 2000;
        private int permittedNumberOfCallsInHalfOpenState = 10;
        private long slidingWindowSize = 100;
        private long minimumNumberOfCalls = 20;
    }

    @Data
    public static class RateLimiterProperties {
        private String name = "default";
        private int limitForPeriod = 100;
        private long limitRefreshPeriod = 1000;
        private int timeoutDuration = 5000;
    }
}
