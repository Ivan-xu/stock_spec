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
public class StockQuery {
    private String stockCode;
    private String stockName;
    private List<String> analysisTypes;
    private Map<String, Object> parameters;
    private LocalDateTime queryTime;
    private String userId;
    private String requestId;
}
