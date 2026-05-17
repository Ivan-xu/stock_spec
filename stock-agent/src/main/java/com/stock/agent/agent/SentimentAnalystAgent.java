package com.stock.agent.agent;

import com.stock.agent.core.SubAgent;
import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import com.stock.common.models.SentimentResult;
import com.stock.common.models.StockQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class SentimentAnalystAgent implements SubAgent {

    private static final Logger log = LoggerFactory.getLogger(SentimentAnalystAgent.class);

    @Override
    public AgentType getAgentType() {
        return AgentType.SENTIMENT_ANALYST;
    }

    @Override
    public String getAgentName() {
        return "Sentiment Analyst Agent";
    }

    @Override
    public Mono<Void> execute(PipelineContext context) {
        log.info("Sentiment analyst executing for stock: {}", context.getStockCode());

        return Mono.fromCallable(() -> {
            StockQuery query = context.getQuery();
            String stockCode = query != null ? query.getStockCode() : context.getStockCode();

            SentimentResult result = SentimentResult.builder()
                    .stockCode(stockCode)
                    .sentimentScore(0.65)
                    .sentimentLabel("POSITIVE")
                    .keyThemes("Earnings beat, Strong guidance, Market expansion")
                    .newsSummary("Recent news coverage is generally positive (pending full implementation)")
                    .socialMediaSummary("Social sentiment analysis pending full implementation")
                    .analysisTime(LocalDateTime.now())
                    .build();

            context.setSentimentResult(result);
            context.setAgentResult(AgentType.SENTIMENT_ANALYST, result);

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
                context.getQuery().getAnalysisTypes().contains("SENTIMENT_ANALYST");
    }
}
