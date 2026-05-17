package com.stock.common.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResearchResult {
    private String stockCode;
    private String stockName;
    private String companyOverview;
    private String industryAnalysis;
    private String businessModel;
    private String financialHighlights;
    private Map<String, Object> keyMetrics;
    private LocalDateTime researchTime;
    private double confidenceScore;
    private String dataSources;
}
