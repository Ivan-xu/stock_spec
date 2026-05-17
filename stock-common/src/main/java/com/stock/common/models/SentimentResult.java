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
public class SentimentResult {
    private String stockCode;
    private double sentimentScore;
    private String sentimentLabel;
    private String keyThemes;
    private Map<String, Object> sentimentMetrics;
    private LocalDateTime analysisTime;
    private String newsSummary;
    private String socialMediaSummary;
}
