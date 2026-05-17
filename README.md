# 多Agent智能化股市分析系统

## 📋 项目简介

这是一个面向金融投资场景的多Agent智能化股市分析系统，采用"专业化分工、客观化决策、工程化落地"的设计理念，实现从数据采集到报告生成的全流程自动化。

## 🏗️ 系统架构

### 核心组件

- **主Agent编排器 (MasterAgentOrchestrator)**: 负责任务调度、状态管控、异常处理
- **研究员Agent (ResearcherAgent)**: 行情数据采集、股票信息查询
- **技术分析师Agent (TechnicalAnalystAgent)**: MACD、RSI等技术指标计算
- **舆情分析师Agent (SentimentAnalystAgent)**: 财经新闻爬取、情感分析
- **投资经理Agent (InvestmentManagerAgent)**: 投资决策、报告生成
- **LLM网关层**: 多模型统一管理、熔断降级

### 技术栈

- Java 21
- Spring Boot 3.2.0
- Spring Cloud LoadBalancer
- Redis (缓存/消息队列)
- PostgreSQL (主数据库)
- Milvus (向量数据库)
- SpringAI 2.0
- Resilience4j (熔断/限流)
- Reactor (响应式编程)
- Docker / Docker Compose

## 📁 项目结构

```
stock-analysis/
├── stock-common/          # 公共模块：模型、枚举、异常、工具类
├── stock-api/             # API层：REST控制器、DTO、配置
├── stock-agent/           # Agent核心模块
│   ├── orchestrator/      # 主编排器
│   ├── agent/             # 四个子Agent
│   ├── core/              # Agent核心接口
│   └── state/             # 状态管理
├── stock-llm/             # LLM网关模块
│   ├── gateway/            # 模型网关
│   ├── selector/          # 模型选择器
│   └── circuitbreaker/    # 熔断配置
├── stock-data/            # 数据层模块
│   └── repository/         # 数据仓库
├── stock-report/          # 报告生成模块
└── stock-infra/           # 基础设施模块
    ├── sse/               # SSE实时推送
    ├── config/            # 配置类
    └── resilience/         # 弹性配置
```

## 🚀 快速开始

### 前置要求

- JDK 21+
- Docker 和 Docker Compose
- Gradle 8.x

### 1. 构建项目

```bash
# 生成Gradle Wrapper
gradle wrapper --gradle-version 8.5

# 构建项目
./gradlew clean build

# 运行Checkstyle检查
./gradlew checkstyleMain
```

### 2. 启动Docker服务

```bash
# 启动所有基础设施服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 3. 访问服务

| 服务 | 地址 | 说明 |
|------|------|------|
| API入口 | http://localhost:80 | Nginx反向代理 |
| 健康检查 | http://localhost:8081/actuator/health | 后端实例1 |
| Prometheus | http://localhost:9090 | 指标监控 |
| MinIO Console | http://localhost:9001 | 对象存储管理 |

## 📡 API接口

### 股票分析

```bash
# 创建分析任务
POST /api/analysis/stock
{
  "stockCode": "600519",
  "analysisType": "FULL"
}

# 查询任务状态
GET /api/tasks/{taskId}

# SSE实时进度
GET /api/tasks/{taskId}/stream

# 下载报告
GET /api/tasks/{taskId}/report
```

### 认证

```bash
# 用户注册
POST /api/auth/register

# 用户登录
POST /api/auth/login
```

## 🧪 测试

```bash
# 运行所有测试
./gradlew test

# 运行集成测试
./gradlew integrationTest

# 生成测试报告
./gradlew test jacocoTestReport
```

## 🐳 Docker部署

### 开发环境

```bash
docker-compose up -d
```

### 生产环境

```bash
# 构建镜像
docker build -t stock-analysis-backend ./backend

# 使用多实例部署
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## 📊 核心流程

```
用户请求 → 主Agent编排器
    ↓
研究员Agent → 采集行情数据
    ↓
技术分析师Agent → 计算技术指标
    ↓
舆情分析师Agent → 分析市场情绪
    ↓
多模型辩论 → 交叉验证观点
    ↓
投资经理Agent → 生成决策和报告
    ↓
SSE推送 → 实时返回结果
```

## 🔧 配置说明

### 环境变量

在 `.env` 文件中配置：

```bash
# 数据库
POSTGRES_DB=stock_analysis
POSTGRES_USER=stock_user
POSTGRES_PASSWORD=your_password

# Redis
REDIS_PASSWORD=your_redis_password

# JWT
JWT_SECRET=your_jwt_secret_key_min_32_chars

# LLM API Keys
CHATGLM_API_KEY=your_api_key
ERNIE_API_KEY=your_api_key
QWEN_API_KEY=your_api_key
DEEPSEEK_API_KEY=your_api_key
```

### 应用配置

在 `stock-api/src/main/resources/application.yml` 中配置：

```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}

  redis:
    host: ${SPRING_REDIS_HOST}
    password: ${SPRING_REDIS_PASSWORD}
    port: ${SPRING_REDIS_PORT}

llm:
  chatglm:
    api-key: ${CHATGLM_API_KEY}
    endpoint: ${CHATGLM_ENDPOINT}
  ernie:
    api-key: ${ERNIE_API_KEY}
    endpoint: ${ERNIE_ENDPOINT}
```

## 🎯 性能指标

| 指标 | 目标值 |
|------|--------|
| API响应时间 (P99) | < 500ms |
| 分析任务完成时间 | < 2分钟 |
| 系统可用性 | 99.9% |
| 并发用户数 | 1000+ |
| SSE推送延迟 | < 100ms |

## 🔒 安全措施

- JWT Token 认证
- RBAC 权限控制
- 分布式限流
- 接口熔断降级
- SQL注入防护
- XSS攻击防护
- 敏感数据加密

## 📈 监控告警

- Prometheus 指标采集
- Grafana 可视化仪表盘
- Actuator 健康检查
- ELK 日志聚合
- 异常告警通知

## 🤝 贡献指南

1. Fork 本仓库
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 📞 联系方式

- 项目Issues: [GitHub Issues](https://github.com/your-repo/issues)
- 邮箱: support@stock-analysis.com

## 🙏 致谢

- Spring Boot Team
- Spring Cloud Team
- Milvus Community
- 所有开源贡献者
