# 多Agent智能化股市分析系统 - 架构设计规范

## 1. 项目概述

### 1.1 项目定位
面向金融投资场景的多Agent智能化股市分析系统，以"专业化分工、客观化决策、工程化落地"为核心，实现从数据采集到报告生成的全流程自动化。

### 1.2 核心价值
- **全流程自动化**：行情采集→技术分析→舆情研判→投资决策→报告生成
- **客观化决策**：多模型辩论机制消除单模型偏见
- **高扩展性**：可灵活新增Agent、接入新模型、拓展分析维度

## 2. 系统架构设计

### 2.1 整体架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                        前端 (Vue3)                               │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐      │
│  │ K线图模块   │ Agent对话   │ 自选股管理  │ 报告导出    │      │
│  └─────────────┴─────────────┴─────────────┴─────────────┘      │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP/SSE
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     接入层 (Spring Cloud Gateway)                │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐      │
│  │ 限流器      │ 熔断器      │ 认证鉴权    │ 路由分发    │      │
│  └─────────────┴─────────────┴─────────────┴─────────────┘      │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      核心业务层 (Spring Boot)                     │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │              主Agent（流水线编排器）                      │   │
│  │  ┌─────────┬─────────┬─────────┬─────────┬─────────┐    │   │
│  │  │任务调度 │状态管控 │异常处理 │辩论统筹 │结果聚合 │    │   │
│  │  └─────────┴─────────┴─────────┴─────────┴─────────┘    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              │                                  │
│  ┌──────────────┬──────────────┬──────────────┬──────────────┐ │
│  │研究员Agent   │技术分析师    │舆情分析师    │投资经理     │ │
│  │(行情采集)    │Agent         │Agent         │Agent        │ │
│  └──────────────┴──────────────┴──────────────┴──────────────┘ │
│                              │                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │            LLM网关层 (SpringAI 2.0)                     │   │
│  │  ┌────────┬────────┬────────┬────────┬────────┐        │   │
│  │  │ChatGLM │ERNIE   │Qwen    │DeepSeek│仲裁器  │        │   │
│  │  └────────┴────────┴────────┴────────┴────────┘        │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      数据存储层                                   │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐      │
│  │ PostgreSQL  │ Redis       │ pgvector   │ 文件存储    │      │
│  │ (结构化)    │ (缓存/消息)  │ (向量检索)  │ (PDF/报告)  │      │
│  └─────────────┴─────────────┴─────────────┴─────────────┘      │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 三层架构详解

#### 2.2.1 接入层
- **限流器**：基于Redis的令牌桶算法，支持QPS限制
- **熔断器**：Hystrix/Resilience4j，防止级联故障
- **认证鉴权**：JWT Token + RBAC权限控制
- **路由分发**：Spring Cloud LoadBalancer实现负载均衡

#### 2.2.2 核心业务层
- **主Agent编排器**：负责任务调度、状态管控、异常处理
- **四个子Agent**：完全解耦，通过全局上下文对象互通数据
- **LLM网关**：统一管理多模型切换、熔断降级

#### 2.2.3 数据存储层
- **PostgreSQL**：用户数据、股票信息、分析结果、向量存储（pgvector扩展）
- **Redis**：会话缓存、任务队列、限流计数
- **pgvector**：历史分析向量检索（PostgreSQL扩展，无需额外服务）
- **文件存储**：PDF报告、临时文件

## 3. 核心模块设计

### 3.1 主Agent编排器 (MasterAgentOrchestrator)

#### 3.1.1 职责
- 任务调度与分发
- 子Agent状态管理
- 异常处理与重试
- 多模型辩论统筹
- 结果聚合与输出

#### 3.1.2 核心类设计

```java
// 流水线上下文（全局上下文对象）
public class PipelineContext {
    private String taskId;
    private String stockCode;
    private StockInfo stockInfo;
    private MarketData marketData;
    private TechnicalAnalysisResult technicalResult;
    private SentimentAnalysisResult sentimentResult;
    private DebateResult debateResult;
    private InvestmentDecision finalDecision;
    private Map<String, Object> metadata;

    // 上下文传播方法
    public void updateContext(String key, Object value);
    public Object getFromContext(String key);
    public boolean hasKey(String key);
}
```

```java
// 主Agent编排器
@Service
public class MasterAgentOrchestrator {
    private final Map<String, SubAgent> subAgents;
    private final PipelineStateManager stateManager;
    private final ContextPropagationService contextService;

    // 启动分析流水线
    public PipelineResult executeAnalysisPipeline(String stockCode, AnalysisConfig config);

    // 任务调度
    private Mono<PipelineResult> scheduleTasks(PipelineContext context);

    // 状态管理
    private void updateTaskState(String taskId, TaskState state);

    // 异常处理
    private Mono<PipelineResult> handleException(Throwable ex, PipelineContext context);
}
```

### 3.2 研究员Agent (ResearcherAgent)

#### 3.2.1 职责
- 对接实时行情接口
- 获取股票基础信息
- 采集历史K线数据
- 实时价格监控

#### 3.2.2 核心类设计

```java
// 研究员Agent
@Component
public class ResearcherAgent implements SubAgent {
    private final MarketDataClient marketDataClient;
    private final StockInfoRepository stockInfoRepository;

    // Agent类型标识
    @Override
    public AgentType getType() {
        return AgentType.RESEARCHER;
    }

    // 执行行情采集
    @Override
    public Mono<PipelineContext> execute(PipelineContext context) {
        String stockCode = context.getStockCode();

        return Flux.zip(
            fetchStockInfo(stockCode),
            fetchHistoricalKLine(stockCode),
            fetchRealTimeData(stockCode)
        ).map(tuple -> {
            context.setStockInfo(tuple.getT1());
            context.setMarketData(tuple.getT2());
            context.updateContext("realTimeData", tuple.getT3());
            return context;
        });
    }

    private Mono<StockInfo> fetchStockInfo(String stockCode);
    private Mono<KLineData> fetchHistoricalKLine(String stockCode);
    private Mono<RealTimeData> fetchRealTimeData(String stockCode);
}
```

### 3.3 技术分析师Agent (TechnicalAnalystAgent)

#### 3.3.1 职责
- 计算MACD指标
- 计算RSI指标
- 识别支撑压力位
- 趋势研判

#### 3.3.2 核心类设计

```java
@Component
public class TechnicalAnalystAgent implements SubAgent {
    private final TechnicalIndicatorsCalculator calculator;
    private final TrendAnalyzer trendAnalyzer;

    @Override
    public AgentType getType() {
        return AgentType.TECHNICAL_ANALYST;
    }

    @Override
    public Mono<PipelineContext> execute(PipelineContext context) {
        KLineData kLineData = context.getMarketData().getKLineData();

        return Flux.fromIterable(Arrays.asList(
            calculator.calculateMACD(kLineData),
            calculator.calculateRSI(kLineData),
            calculator.calculateBollingerBands(kLineData),
            trendAnalyzer.identifySupportResistance(kLineData),
            trendAnalyzer.analyzeTrend(kLineData)
        )).collectList().map(results -> {
            TechnicalAnalysisResult result = TechnicalAnalysisResult.builder()
                .macd(results.get(0))
                .rsi(results.get(1))
                .bollingerBands(results.get(2))
                .supportResistance(results.get(3))
                .trendAnalysis(results.get(4))
                .build();
            context.setTechnicalResult(result);
            return context;
        });
    }
}
```

### 3.4 舆情分析师Agent (SentimentAnalystAgent)

#### 3.4.1 职责
- 抓取财经资讯
- 文档解析
- 情感评分
- 市场情绪捕捉

#### 3.4.2 核心类设计

```java
@Component
public class SentimentAnalystAgent implements SubAgent {
    private final NewsCrawlerService newsCrawler;
    private final DocumentParser documentParser;
    private final SentimentScorer sentimentScorer;

    @Override
    public AgentType getType() {
        return AgentType.SENTIMENT_ANALYST;
    }

    @Override
    public Mono<PipelineContext> execute(PipelineContext context) {
        String stockCode = context.getStockCode();
        String stockName = context.getStockInfo().getName();

        return newsCrawler.crawlNews(stockCode, stockName)
            .flatMap(documentParser::parse)
            .flatMap(sentimentScorer::score)
            .collectList()
            .map(newsList -> {
                SentimentAnalysisResult result = SentimentAnalysisResult.builder()
                    .newsList(newsList)
                    .overallScore(calculateOverallScore(newsList))
                    .marketMood(analyzeMarketMood(newsList))
                    .keyEvents(extractKeyEvents(newsList))
                    .build();
                context.setSentimentResult(result);
                return context;
            });
    }
}
```

### 3.5 投资经理Agent (InvestmentManagerAgent)

#### 3.5.1 职责
- 整合所有分析结果
- 投资建议输出
- 风险等级评估
- PDF报告生成

#### 3.5.2 核心类设计

```java
@Component
public class InvestmentManagerAgent implements SubAgent {
    private final DecisionEngine decisionEngine;
    private final RiskAssessor riskAssessor;
    private final ReportGenerator reportGenerator;

    @Override
    public AgentType getType() {
        return AgentType.INVESTMENT_MANAGER;
    }

    @Override
    public Mono<PipelineContext> execute(PipelineContext context) {
        return decisionEngine.makeDecision(context)
            .flatMap(decision -> riskAssessor.assessRisk(decision, context))
            .flatMap(riskResult -> generateReport(context, riskResult))
            .map(reportPath -> {
                InvestmentDecision finalDecision = InvestmentDecision.builder()
                    .recommendation(decisionEngine.getLastDecision())
                    .riskLevel(riskResult.getLevel())
                    .riskFactors(riskResult.getFactors())
                    .reportPath(reportPath)
                    .timestamp(Instant.now())
                    .build();
                context.setFinalDecision(finalDecision);
                return context;
            });
    }
}
```

## 4. LLM网关层设计

### 4.1 多模型切换机制

```java
// LLM模型配置
@Configuration
public class LLMConfig {
    @Bean
    public Model[] chatModels(ClientProvider... providers) {
        return new Model[] {
            new ChatModel("chatglm", providers[0]),
            new ChatModel("ernie", providers[1]),
            new ChatModel("qwen", providers[2]),
            new ChatModel("deepseek", providers[3])
        };
    }
}

// LLM网关服务
@Service
public class LLMGateway {
    private final Map<String, ChatModel> models;
    private final CircuitBreakerRegistry circuitBreakers;
    private final ModelSelector modelSelector;

    // 统一调用接口
    public Mono<String> chat(String modelName, ChatRequest request) {
        ChatModel model = models.get(modelName);
        CircuitBreaker cb = circuitBreakers.circuitBreaker(modelName);

        return Mono.fromCallable(() -> model.chat(request))
            .transformDeferred(CircuitBreakerOperator.of(cb))
            .onErrorResume(ex -> fallbackToOtherModel(request));
    }

    // 模型选择策略
    private String selectModel(Strategy strategy) {
        return modelSelector.select(strategy);
    }

    // 熔断降级
    private Mono<String> fallbackToOtherModel(ChatRequest request) {
        return selectNextAvailableModel()
            .flatMap(model -> chat(model, request));
    }
}
```

### 4.2 多模型辩论机制

```java
// 辩论协调器
@Service
public class DebateCoordinator {
    private final LLMGateway llmGateway;
    private final Arbitrator arbitrator;

    // 发起多模型辩论
    public Mono<DebateResult> conductDebate(DebateTopic topic, PipelineContext context) {
        List<ModelOpinion> opinions = new ArrayList<>();

        return Flux.fromIterable(Arrays.asList("bullish", "bearish", "neutral"))
            .flatMapStance -> debateStance(topic, context, stance)
            .collectList()
            .flatMap(allOpinions -> arbitrator.arbitrate(allOpinions, context))
            .map(verdict -> DebateResult.builder()
                .opinions(allOpinions)
                .verdict(verdict)
                .confidence(calculateConfidence(allOpinions))
                .build());
    }

    // 各立场辩论
    private Mono<ModelOpinion> debateStance(DebateTopic topic, PipelineContext context, String stance) {
        String prompt = buildDebatePrompt(topic, context, stance);
        return llmGateway.chat("chatglm", ChatRequest.of(prompt))
            .map(response -> ModelOpinion.builder()
                .stance(stance)
                .model("chatglm")
                .argument(response)
                .build());
    }
}

// 仲裁器
@Component
public class Arbitrator {
    public Mono<Verdict> arbitrate(List<ModelOpinion> opinions, PipelineContext context) {
        String prompt = buildArbitrationPrompt(opinions, context);
        return llmGateway.chat("ernie", ChatRequest.of(prompt))
            .map(this::parseVerdict);
    }
}
```

## 5. 数据流设计

### 5.1 分析流水线数据流

```
用户请求
    │
    ▼
┌─────────────────┐
│  任务创建       │
│  生成taskId     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐      ┌─────────────────┐
│ 研究员Agent     │      │ 状态更新        │
│ 行情采集        │─────▶│ (进行中)        │
└────────┬────────┘      └─────────────────┘
         │
         ▼
┌─────────────────┐      ┌─────────────────┐
│ 技术分析师Agent │      │ 状态更新        │
│ 技术指标计算    │─────▶│ (进行中)        │
└────────┬────────┘      └─────────────────┘
         │
         ▼
┌─────────────────┐      ┌─────────────────┐
│ 舆情分析师Agent │      │ 状态更新        │
│ 舆情分析       │─────▶│ (进行中)        │
└────────┬────────┘      └─────────────────┘
         │
         ▼
┌─────────────────┐
│ 多模型辩论      │
│ (并行3个模型)   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐      ┌─────────────────┐
│ 投资经理Agent   │      │ 状态更新        │
│ 决策+报告       │─────▶│ (已完成)        │
└────────┬────────┘      └─────────────────┘
         │
         ▼
    SSE流式推送
         │
         ▼
    结果返回
```

### 5.2 SSE实时推送

```java
// SSE服务
@Service
public class SSEPushService {
    private final Sinks.Many<TaskProgress> sink = Sinks.many().multicast().onBackpressureBuffer();

    // 推送进度
    public void pushProgress(TaskProgress progress) {
        sink.tryEmitNext(progress);
    }

    // SSE端点
    @GetMapping(value = "/api/tasks/{taskId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TaskProgress> streamProgress(@PathVariable String taskId) {
        return sink.asFlux()
            .filter(p -> p.getTaskId().equals(taskId));
    }
}

// 任务进度模型
public class TaskProgress {
    private String taskId;
    private String currentStep;
    private int progress;  // 0-100
    private String message;
    private Object data;
    private Instant timestamp;
}
```

## 6. 接口设计

### 6.1 REST API

#### 6.1.1 股票分析接口

```yaml
POST /api/analysis/stock
Request:
  {
    "stockCode": "600519",
    "analysisType": "FULL",  # FULL/QUICK/TECHNICAL
    "models": ["chatglm", "ernie", "qwen"],
    "notifyEmail": "user@example.com"
  }

Response:
  {
    "taskId": "uuid-xxx",
    "status": "QUEUED",
    "estimatedTime": 120,
    "streamUrl": "/api/tasks/uuid-xxx/stream"
  }
```

#### 6.1.2 任务状态查询

```yaml
GET /api/tasks/{taskId}
Response:
  {
    "taskId": "uuid-xxx",
    "status": "PROCESSING",
    "currentStep": "TECHNICAL_ANALYSIS",
    "progress": 50,
    "result": null
  }
```

#### 6.1.3 报告下载

```yaml
GET /api/tasks/{taskId}/report
Response: PDF文件流
```

### 6.2 WebSocket/SSE接口

```yaml
# 实时进度推送
GET /api/tasks/{taskId}/stream
Event: progress
Data: {"step": "RESEARCHER", "progress": 25, "message": "正在采集行情数据..."}

Event: result
Data: {"type": "STOCK_INFO", "data": {...}}

Event: complete
Data: {"taskId": "xxx", "reportUrl": "/api/tasks/xxx/report"}
```

## 7. 数据库设计

### 7.1 核心表结构

```sql
-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 股票信息表
CREATE TABLE stocks (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    industry VARCHAR(50),
    market VARCHAR(20),
    last_updated TIMESTAMP
);

-- 分析任务表
CREATE TABLE analysis_tasks (
    id BIGSERIAL PRIMARY KEY,
    task_id VARCHAR(50) UNIQUE NOT NULL,
    user_id BIGINT REFERENCES users(id),
    stock_code VARCHAR(20) REFERENCES stocks(code),
    status VARCHAR(20) NOT NULL,
    progress INT DEFAULT 0,
    current_step VARCHAR(50),
    result JSONB,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- 分析结果表
CREATE TABLE analysis_results (
    id BIGSERIAL PRIMARY KEY,
    task_id VARCHAR(50) REFERENCES analysis_tasks(task_id),
    stock_info JSONB,
    market_data JSONB,
    technical_analysis JSONB,
    sentiment_analysis JSONB,
    debate_result JSONB,
    final_decision JSONB,
    report_path VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 向量索引表（用于历史相似分析检索）
CREATE TABLE analysis_vectors (
    id BIGSERIAL PRIMARY KEY,
    stock_code VARCHAR(20),
    analysis_summary TEXT,
    embedding VECTOR(1536),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 7.2 Redis数据结构

```
# 任务状态缓存
task:{taskId}:state -> Hash {
    status: "PROCESSING",
    currentStep: "RESEARCHER",
    progress: 25,
    startTime: "timestamp"
}

# 限流器
rate_limit:{userId}:analysis -> String (计数器)

# 会话上下文
session:{sessionId}:context -> Hash {
    stockCode: "600519",
    lastAnalysis: "timestamp",
    preferences: "json"
}

# 任务队列
task_queue:analysis -> List [taskId1, taskId2, ...]
```

## 8. Docker部署架构

### 8.1 容器编排

```yaml
# docker-compose.yml
version: '3.8'

services:
  # 后端服务
  stock-analysis-backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_REDIS_HOST=redis
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/stock_analysis
    depends_on:
      - redis
      - postgres
    networks:
      - stock-network
    deploy:
      replicas: 2
      resources:
        limits:
          memory: 2G
        reservations:
          memory: 1G

  # Redis缓存
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
    command: redis-server --appendonly yes
    networks:
      - stock-network

  # PostgreSQL数据库
  postgres:
    image: postgres:15-alpine
    ports:
      - "5432:5432"
    environment:
      - POSTGRES_DB=stock_analysis
      - POSTGRES_USER=stock_user
      - POSTGRES_PASSWORD=stock_pass
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - stock-network

  # Milvus向量数据库
  milvus-etcd:
    image: quay.io/coreos/etcd:v3.5.5
    ...

  milvus-minio:
    image: minio/minio:RELEASE.2023-03-20T20-16-18Z
    ...

  milvus:
    image: milvusdb/milvus:v2.3.3
    ...

  # Nginx反向代理
  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - stock-analysis-backend
    networks:
      - stock-network

volumes:
  redis-data:
  postgres-data:

networks:
  stock-network:
    driver: bridge
```

### 8.2 后端Dockerfile

```dockerfile
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app
COPY . .

# Gradle构建
RUN ./gradlew bootJar

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "-Xms512m", "-Xmx1g", "app.jar"]
```

## 9. 高可用设计

### 9.1 限流策略

```java
// 分布式限流器
@Component
public class DistributedRateLimiter {
    private final StringRedisTemplate redisTemplate;

    public boolean tryAcquire(String key, int permits, Duration window) {
        String luaScript = """
            local current = redis.call('GET', KEYS[1])
            if current and tonumber(current) >= tonumber(ARGV[1]) then
                return 0
            end
            current = redis.call('INCR', KEYS[1])
            if tonumber(current) == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[2])
            end
            return 1
            """;

        return Boolean.TRUE.equals(
            redisTemplate.execute(
                new DefaultRedisScript<>(luaScript, Long.class),
                List.of(key),
                permits,
                window.getSeconds()
            )
        );
    }
}
```

### 9.2 熔断降级

```java
// 模型熔断器
@Configuration
public class ModelCircuitBreakerConfig {
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.of(
            Config.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .slidingWindowSize(10)
                .permittedNumberOfCallsInHalfOpenState(3)
                .build()
        );
    }
}
```

### 9.3 断点续跑

```java
// 任务恢复机制
@Service
public class TaskRecoveryService {
    private final AnalysisTaskRepository taskRepository;
    private final MasterAgentOrchestrator orchestrator;

    @Scheduled(fixedDelay = 60000)
    public void recoverFailedTasks() {
        List<AnalysisTask> failedTasks = taskRepository
            .findByStatusAndRetryCountLessThan(
                TaskStatus.FAILED,
                MAX_RETRY_COUNT
            );

        failedTasks.forEach(task -> {
            if (shouldRetry(task)) {
                task.setStatus(TaskStatus.RETRYING);
                task.setRetryCount(task.getRetryCount() + 1);
                taskRepository.save(task);

                orchestrator.resumeFromCheckpoint(task.getTaskId());
            }
        });
    }
}
```

## 10. 项目模块划分

```
stock-analysis/
├── stock-common/              # 公共模块
│   ├── model/                 # 通用模型
│   ├── exception/             # 异常定义
│   ├── constants/             # 常量定义
│   └── utils/                 # 工具类
│
├── stock-api/                 # API模块
│   ├── controller/            # REST控制器
│   ├── dto/                   # 数据传输对象
│   ├── config/                # 配置类
│   └── interceptor/           # 拦截器
│
├── stock-agent/               # Agent核心模块
│   ├── orchestrator/          # 编排器
│   ├── researcher/            # 研究员Agent
│   ├── technical/             # 技术分析师Agent
│   ├── sentiment/             # 舆情分析师Agent
│   ├── investment/            # 投资经理Agent
│   └── debate/                # 辩论协调器
│
├── stock-llm/                 # LLM网关模块
│   ├── gateway/               # 模型网关
│   ├── selector/              # 模型选择器
│   ├── circuitbreaker/        # 熔断器
│   └── prompt/                # 提示词管理
│
├── stock-data/                # 数据层模块
│   ├── repository/            # 数据仓库
│   ├── cache/                # 缓存服务
│   ├── vector/                # 向量存储
│   └── crawler/               # 数据采集
│
├── stock-report/              # 报告生成模块
│   ├── template/              # 报告模板
│   ├── generator/             # PDF生成器
│   └── exporter/             # 导出服务
│
└── stock-infra/               # 基础设施模块
    ├── sse/                   # SSE推送服务
    ├── schedule/              # 任务调度
    └── monitor/               # 监控指标
```

## 11. 部署架构图

```
                    ┌─────────────────┐
                    │   用户浏览器    │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │   Nginx网关     │
                    │  (SSL + 限流)   │
                    └────────┬────────┘
                             │
              ┌──────────────┼──────────────┐
              │              │              │
              ▼              ▼              ▼
    ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
    │  Backend实例1   │ │  Backend实例2   │ │  Backend实例3   │
    │  (Docker容器)   │ │  (Docker容器)   │ │  (Docker容器)   │
    └────────┬────────┘ └────────┬────────┘ └────────┬────────┘
             │                   │                   │
             └───────────────────┼───────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐   ┌─────────────────┐   ┌─────────────────┐
│     Redis       │   │   PostgreSQL    │   │     Milvus      │
│   (缓存/队列)    │   │   (主数据库)     │   │   (向量检索)     │
└─────────────────┘   └─────────────────┘   └─────────────────┘
```

## 12. 开发规范

### 12.1 代码规范
- 遵循Google Java Style Guide
- 使用Lombok减少样板代码
- 所有公共API必须文档注释
- 单测覆盖率 >= 80%

### 12.2 Git分支策略
- `main`: 主分支，生产环境
- `develop`: 开发分支
- `feature/*`: 功能分支
- `hotfix/*`: 热修复分支

### 12.3 CI/CD流程
1. PR合并到develop → 自动执行单测+构建
2. 合并到main → 自动部署到预生产环境
3. 手动触发 → 部署到生产环境

## 13. 安全考虑

### 13.1 认证授权
- JWT Token认证
- RBAC角色权限控制
- API密钥管理

### 13.2 数据安全
- 敏感数据加密存储
- 数据库连接加密
- 日志脱敏处理

### 13.3 金融合规
- 分析结果风险提示
- 禁止真实交易对接
- 数据来源合规声明

## 14. 性能指标目标

| 指标 | 目标值 |
|------|--------|
| API响应时间 (P99) | < 500ms |
| 分析任务完成时间 | < 2分钟 |
| 系统可用性 | 99.9% |
| 并发用户数 | 1000+ |
| SSE推送延迟 | < 100ms |
