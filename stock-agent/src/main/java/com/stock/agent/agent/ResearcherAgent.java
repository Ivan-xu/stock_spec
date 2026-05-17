package com.stock.agent.agent;

import com.stock.agent.core.SubAgent;
import com.stock.common.context.PipelineContext;
import com.stock.common.models.ResearchResult;
import com.stock.common.models.StockQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class ResearcherAgent implements SubAgent {

    private static final Logger log = LoggerFactory.getLogger(ResearcherAgent.class);

    @Override
    public AgentType getAgentType() {
        return AgentType.RESEARCHER;
    }

    @Override
    public String getAgentName() {
        return "Stock Researcher Agent";
    }

    @Override
    public Mono<Void> execute(PipelineContext context) {
        log.info("Researcher agent executing for stock: {}", context.getStockCode());

        return Mono.fromCallable(() -> {
            StockQuery query = context.getQuery();
            String stockCode = query != null ? query.getStockCode() : context.getStockCode();

            ResearchResult result = ResearchResult.builder()
                    .stockCode(stockCode)
                    .stockName(context.getStockName())
                    .companyOverview("Company overview for " + stockCode + " (Research pending implementation)")
                    .industryAnalysis("Industry analysis for " + stockCode + " (Research pending implementation)")
                    .businessModel("Business model description (Research pending implementation)")
                    .financialHighlights("Financial highlights (Research pending implementation)")
                    .researchTime(LocalDateTime.now())
                    .confidenceScore(0.85)
                    .build();

            context.setResearchResult(result);
            context.setAgentResult(AgentType.RESEARCHER, result);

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
                context.getQuery().getAnalysisTypes().contains("RESEARCHER");
    }
}
