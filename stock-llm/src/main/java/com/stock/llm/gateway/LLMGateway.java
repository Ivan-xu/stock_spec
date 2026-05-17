package com.stock.llm.gateway;

import reactor.core.publisher.Mono;

import java.util.List;

public interface LlmGateway {
    Mono<String> generate(String prompt);

    Mono<String> generate(String prompt, LlmConfig config);

    Mono<List<String>> generateBatch(List<String> prompts);

    Mono<Boolean> isAvailable();

    LlmProvider getProvider();
}
