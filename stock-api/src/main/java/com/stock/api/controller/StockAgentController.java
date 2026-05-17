package com.stock.api.controller;

import com.stock.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/agents")
public class StockAgentController {

    @GetMapping("/health")
    public Mono<ApiResponse<String>> health() {
        log.info("Agent health check");
        return Mono.just(ApiResponse.success("Agent service is running"));
    }

    @PostMapping("/analyze")
    public Mono<ApiResponse<String>> analyzeStock(@RequestBody AnalyzeRequest request) {
        log.info("Analyze stock request: {}", request);
        return Mono.just(ApiResponse.success("Stock analysis completed"));
    }

    @PostMapping("/recommend")
    public Mono<ApiResponse<String>> recommend(@RequestBody RecommendRequest request) {
        log.info("Stock recommendation request: {}", request);
        return Mono.just(ApiResponse.success("Stock recommendation generated"));
    }

    @GetMapping("/status/{agentId}")
    public Mono<ApiResponse<String>> getAgentStatus(@PathVariable String agentId) {
        log.info("Get agent status: {}", agentId);
        return Mono.just(ApiResponse.success("Agent status retrieved"));
    }

    @PostMapping("/execute")
    public Mono<ApiResponse<String>> executeTask(@RequestBody TaskRequest request) {
        log.info("Execute task: {}", request);
        return Mono.just(ApiResponse.success("Task executed successfully"));
    }
}

@lombok.Data
class AnalyzeRequest {
    private String stockCode;
    private String dateRange;
    private String analysisType;
}

@lombok.Data
class RecommendRequest {
    private String stockCode;
    private String riskLevel;
    private Double targetPrice;
}

@lombok.Data
class TaskRequest {
    private String taskType;
    private String parameters;
    private Integer priority;
}
