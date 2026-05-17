package com.stock.llm.gateway;

public enum LlmProvider {
    OPENAI("OpenAI"),
    ANTHROPIC("Anthropic"),
    BEDROCK("AWS Bedrock"),
    LOCAL("Local Model"),
    MOCK("Mock Provider");

    private final String description;

    LlmProvider(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
