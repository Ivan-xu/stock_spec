package com.stock.agent.core;

public enum AgentType {
    ANALYSIS("分析代理"),
    TRADING("交易代理"),
    RESEARCH("研究代理"),
    RISK("风险评估代理"),
    REPORT("报告生成代理"),
    ORCHESTRATOR("编排代理");

    private final String description;

    AgentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
