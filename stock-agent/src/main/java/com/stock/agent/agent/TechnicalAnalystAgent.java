package com.stock.agent.agent;

import com.stock.agent.core.SubAgent;
import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import com.stock.common.models.StockQuery;
import com.stock.common.models.TechnicalAnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class TechnicalAnalystAgent implements SubAgent {

    private static final Logger log = LoggerFactory.getLogger(TechnicalAnalystAgent.class);

    @Override
    public AgentType getAgentType() {
        return AgentType.TECHNICAL_ANALYST;
    }

    @Override
    public String getAgentName() {
        return "Technical Analyst Agent";
    }

    @Override
    public Mono<Void> execute(PipelineContext context) {
        log.info("Technical analyst executing for stock: {}", context.getStockCode());

        return Mono.fromCallable(() -> {
            StockQuery query = context.getQuery();
            String stockCode = query != null ? query.getStockCode() : context.getStockCode();

            TechnicalAnalysisResult result = TechnicalAnalysisResult.builder()
                    .stockCode(stockCode)
                    .trendDirection("BULLISH")
                    .supportLevel(100.0)
                    .resistanceLevel(150.0)
                    .pattern("ASCENDING TRIANGLE")
                    .recommendation("HOLD")
                    .analysisTime(LocalDateTime.now())
                    .confidenceScore(0.78)
                    .build();

            context.setTechnicalResult(result);
            context.setAgentResult(AgentType.TECHNICAL_ANALYST, result);

            return result;
        }).then();
    }

    @Override
    public Mono<Void> validateInput(PipelineContext context) {
        return Mono.fromRunnable(() -> {
            if (context.getStockCode() == null || context.getStockCode().isBlank()) {
                throw new IllegalArgumentException("Stock code is required");
            }
        });
    }

    @Override
    public boolean canHandle(PipelineContext context) {
        return context.getQuery() == null ||
                context.getQuery().getAnalysisTypes() == null ||
                context.getQuery().getAnalysisTypes().isEmpty() ||
                context.getQuery().getAnalysisTypes().contains("TECHNICAL_ANALYST");
    }
}
