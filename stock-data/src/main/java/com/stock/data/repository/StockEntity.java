package com.stock.data.repository;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockEntity implements Serializable {
    private Long id;
    private String stockCode;
    private String stockName;
    private String market;
    private BigDecimal currentPrice;
    private BigDecimal changePercent;
    private BigDecimal volume;
    private BigDecimal turnover;
    private BigDecimal highPrice;
    private BigDecimal lowPrice;
    private BigDecimal openPrice;
    private BigDecimal closePrice;
    private LocalDateTime tradingDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
