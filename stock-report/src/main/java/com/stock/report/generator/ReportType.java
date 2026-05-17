package com.stock.report.generator;

public enum ReportType {
    ANALYSIS("股票分析报告"),
    DAILY("每日报告"),
    WEEKLY("周报"),
    MONTHLY("月报"),
    QUARTERLY("季报"),
    ANNUAL("年报"),
    RISK("风险评估报告"),
    PREDICTION("预测报告"),
    CUSTOM("自定义报告");

    private final String description;

    ReportType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
