package com.stock.common.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentAdvice {
    private String stockCode;
    private String stockName;
    private String recommendation;
    private double targetPrice;
    private double stopLoss;
    private double riskLevel;
    private String rationale;
    private List<String> keyFactors;
    private Map<String, Object> riskMetrics;
    private LocalDateTime generatedAt;
    private double confidenceScore;
}
