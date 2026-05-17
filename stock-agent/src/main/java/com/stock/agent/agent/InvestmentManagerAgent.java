package com.stock.agent.agent;

import com.stock.agent.core.SubAgent;
import com.stock.common.context.PipelineContext;
import com.stock.common.enums.AgentType;
import com.stock.common.models.InvestmentAdvice;
import com.stock.common.models.ResearchResult;
import com.stock.common.models.SentimentResult;
import com.stock.common.models.StockQuery;
import com.stock.common.models.TechnicalAnalysisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InvestmentManagerAgent implements SubAgent {

    private static final Logger log = LoggerFactory.getLogger(InvestmentManagerAgent.class);

    @Override
    public AgentType getAgentType() {
        return AgentType.INVESTMENT_MANAGER;
    }

    @Override
    public String getAgentName() {
        return "Investment Manager Agent";
    }

    @Override
    public Mono<Void> execute(PipelineContext context) {
        log.info("Investment manager executing for stock: {}", context.getStockCode());

        return Mono.fromCallable(() -> {
            StockQuery query = context.getQuery();
            String stockCode = query != null ? query.getStockCode() : context.getStockCode();

            ResearchResult research = context.getResearchResult();
            TechnicalAnalysisResult technical = context.getTechnicalResult();
            SentimentResult sentiment = context.getSentimentResult();

            String recommendation = synthesizeRecommendation(technical, sentiment);
            double targetPrice = calculateTargetPrice(technical);
            double stopLoss = calculateStopLoss(technical);
            double riskLevel = calculateRiskLevel(technical, sentiment);

            InvestmentAdvice advice = InvestmentAdvice.builder()
                    .stockCode(stockCode)
                    .stockName(context.getStockName())
                    .recommendation(recommendation)
                    .targetPrice(targetPrice)
                    .stopLoss(stopLoss)
                    .riskLevel(riskLevel)
                    .rationale("Synthesized from research, technical, and sentiment analysis")
                    .keyFactors(List.of(
                            "Strong technical indicators",
                            "Positive market sentiment",
                            "Favorable research outlook"
                    ))
                    .generatedAt(LocalDateTime.now())
                    .confidenceScore(0.82)
                    .build();

            context.setFinalAdvice(advice);
            context.setAgentResult(AgentType.INVESTMENT_MANAGER, advice);

            return advice;
        }).then();
    }

    private String synthesizeRecommendation(TechnicalAnalysisResult technical, SentimentResult sentiment) {
        if (technical == null || sentiment == null) {
            return "HOLD";
        }

        if ("BULLISH".equals(technical.getTrendDirection()) && sentiment.getSentimentScore() > 0.5) {
            return "BUY";
        } else if ("BEARISH".equals(technical.getTrendDirection()) && sentiment.getSentimentScore() < 0.4) {
            return "SELL";
        }
        return "HOLD";
    }

    private double calculateTargetPrice(TechnicalAnalysisResult technical) {
        if (technical == null) {
            return 0.0;
        }
        return technical.getResistanceLevel() * 1.1;
    }

    private double calculateStopLoss(TechnicalAnalysisResult technical) {
        if (technical == null) {
            return 0.0;
        }
        return technical.getSupportLevel() * 0.95;
    }

    private double calculateRiskLevel(TechnicalAnalysisResult technical, SentimentResult sentiment) {
        double risk = 0.5;
        if (technical != null) {
            risk -= (technical.getConfidenceScore() - 0.5) * 0.3;
        }
        if (sentiment != null) {
            risk += (1.0 - sentiment.getSentimentScore()) * 0.2;
        }
        return Math.max(0.0, Math.min(1.0, risk));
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
                context.getQuery().getAnalysisTypes().contains("INVESTMENT_MANAGER");
    }
}
