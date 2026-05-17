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
public class TechnicalAnalysisResult {
    private String stockCode;
    private String trendDirection;
    private double supportLevel;
    private double resistanceLevel;
    private String pattern;
    private Map<String, Object> indicators;
    private String recommendation;
    private LocalDateTime analysisTime;
    private double confidenceScore;
}
