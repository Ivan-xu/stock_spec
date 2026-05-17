package com.stock.data.repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface StockRepository {
    Mono<StockEntity> findById(Long id);

    Mono<StockEntity> findByStockCodeAndTradingDate(String stockCode, LocalDateTime tradingDate);

    Flux<StockEntity> findByStockCode(String stockCode);

    Flux<StockEntity> findByStockCodeAndDateRange(String stockCode, LocalDateTime startDate, LocalDateTime endDate);

    Flux<StockEntity> findByMarket(String market);

    Mono<StockEntity> save(StockEntity stock);

    Flux<StockEntity> saveAll(List<StockEntity> stocks);

    Mono<Void> deleteById(Long id);

    Mono<Long> count();

    Mono<Boolean> existsByStockCode(String stockCode);
}
