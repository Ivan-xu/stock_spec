# 多Agent股市分析系统 - 实施任务清单

## 阶段一：基础设施搭建

### 任务 1.1：项目骨架搭建
- [x] 1.1.1 创建Gradle多模块项目结构
  - 创建 stock-parent 父POM
  - 配置子模块：stock-common, stock-api, stock-agent, stock-llm, stock-data, stock-report, stock-infra
- [x] 1.1.2 配置 Java 21 环境
  - 设置 sourceCompatibility = 21
  - 配置 Gradle 8.x + Spring Boot 3.2.x 依赖
- [x] 1.1.3 配置代码规范工具
  - 集成 Checkstyle
  - 集成 SpotBugs
  - 配置 Git Hooks (pre-commit)

**验证方式**：成功执行 `./gradlew clean build` 无报错

### 任务 1.2：Docker环境配置
- [x] 1.2.1 创建 docker-compose.yml
  - 配置 PostgreSQL 15 服务
  - 配置 Redis 7 服务
  - 配置 Milvus 向量数据库
  - 配置 Nginx 反向代理
- [x] 1.2.2 编写 Dockerfile
  - 多阶段构建优化
  - 基础镜像：eclipse-temurin:21-jdk-alpine
  - 运行时镜像：eclipse-temurin:21-jre-alpine
- [x] 1.2.3 配置网络和安全
  - 设置 Docker Network
  - 配置数据卷持久化
  - 配置环境变量

**验证方式**：执行 `docker-compose up -d` 所有服务正常启动

## 阶段二：核心模块实现

### 任务 2.1：通用模块开发
- [x] 2.1.1 公共模型定义
  - 定义 PipelineContext 上下文对象
  - 定义 AgentType 枚举
  - 定义 TaskState 状态枚举
  - 定义 AnalysisResult 结果模型
- [ ] 2.1.2 异常体系构建
  - 创建业务异常基类 AgentException
  - 定义各Agent专用异常
  - 配置全局异常处理器
- [ ] 2.1.3 工具类开发
  - JSON序列化工具
  - 日期时间工具
  - 加密工具

**验证方式**：单测通过率 100%，无编译警告

### 任务 2.2：数据层实现
- [ ] 2.2.1 PostgreSQL集成
  - 配置 JPA/Hibernate
  - 创建 User/Stock/AnalysisTask/AnalysisResult 实体
  - 实现 Repository 接口
- [ ] 2.2.2 Redis缓存实现
  - 配置 RedisTemplate
  - 实现分布式限流器
  - 实现会话缓存服务
- [ ] 2.2.3 向量存储集成
  - Milvus 客户端配置
  - 向量索引管理
  - 相似度检索实现

**验证方式**：集成测试通过，数据正确持久化

### 任务 2.3：LLM网关层
- [x] 2.3.1 SpringAI 2.0 集成
  - 配置 OpenAI/ChatGLM/ERNIE/Qwen 客户端
  - 实现 ChatModel 统一接口
  - 配置多模型 Bean
- [x] 2.3.2 模型熔断器实现
  - Resilience4j 熔断配置
  - 失败率阈值配置
  - 自动降级逻辑
- [x] 2.3.3 模型选择器
  - 实现随机/轮询/优先级选择策略
  - 健康检查机制
  - 动态权重调整

**验证方式**：单元测试验证模型切换和熔断逻辑

### 任务 2.4：Agent核心开发

#### 任务 2.4.1：主Agent编排器
- [x] 实现 MasterAgentOrchestrator
  - 流水线执行引擎
  - 任务状态管理器
  - 异常捕获与重试
  - 结果聚合器
- [x] 实现 PipelineStateManager
  - 状态持久化
  - 断点续跑逻辑
  - 状态回调通知

**验证方式**：集成测试验证完整流水线执行

#### 任务 2.4.2：研究员Agent
- [x] 实现 ResearcherAgent
  - 行情数据采集
  - 股票信息查询
  - K线数据获取
- [ ] 实现 MarketDataClient
  - 对接东方财富/新浪财经API
  - 数据清洗转换
  - 限流控制

**验证方式**：使用真实股票代码测试数据采集

#### 任务 2.4.3：技术分析师Agent
- [x] 实现 TechnicalAnalystAgent
  - MACD指标计算
  - RSI指标计算
  - 布林带计算
  - 支撑压力位识别
  - 趋势分析
- [ ] 实现 TechnicalIndicatorsCalculator
  - K线数据解析
  - 数学公式实现
  - 结果可视化

**验证方式**：使用历史数据验证指标计算准确性

#### 任务 2.4.4：舆情分析师Agent
- [x] 实现 SentimentAnalystAgent
  - 财经新闻爬取
  - 文档解析
  - 情感评分
  - 市场情绪分析
- [ ] 实现 NewsCrawlerService
  - 多源爬取（东方财富、同花顺）
  - 反爬策略应对
  - 数据去重

**验证方式**：爬取真实新闻并验证情感评分

#### 任务 2.4.5：投资经理Agent
- [x] 实现 InvestmentManagerAgent
  - 决策引擎
  - 风险评估
  - 建议生成
- [ ] 实现 ReportGenerator
  - PDF报告模板
  - 动态内容填充
  - 图表生成

**验证方式**：生成完整分析报告并验证内容

### 任务 2.5：多模型辩论机制
- [ ] 2.5.1 实现 DebateCoordinator
  - 多模型并行调用
  - 观点收集与整理
  - 辩论轮次控制
- [ ] 2.5.2 实现 Arbitrator
  - 仲裁Prompt设计
  - 裁决结果解析
  - 置信度计算
- [ ] 2.5.3 辩论结果融合
  - 多数投票机制
  - 加权平均策略
  - 异常处理

**验证方式**：使用同一分析任务验证多模型辩论一致性

## 阶段三：接口与实时通信

### 任务 3.1：REST API开发
- [ ] 3.1.1 股票分析接口
  - POST /api/analysis/stock
  - 参数校验
  - 异步任务创建
- [ ] 3.1.2 任务管理接口
  - GET /api/tasks/{taskId}
  - DELETE /api/tasks/{taskId}
  - GET /api/tasks/{taskId}/report
- [ ] 3.1.3 用户接口
  - POST /api/auth/register
  - POST /api/auth/login
  - GET /api/users/profile

**验证方式**：Postman/curl测试所有接口

### 任务 3.2：SSE实时推送
- [x] 3.2.1 实现 SSEPushService
  - Sinks.multicast 配置
  - 进度推送
  - 结果推送
- [ ] 3.2.2 流式端点实现
  - GET /api/tasks/{taskId}/stream
  - 心跳保活
  - 异常重连
- [ ] 3.2.3 前端SSE集成
  - EventSource配置
  - 重连机制
  - UI状态更新

**验证方式**：浏览器控制台验证SSE消息接收

## 阶段四：高可用与监控

### 任务 4.1：限流与熔断
- [ ] 4.1.1 分布式限流器
  - Redis + Lua脚本实现
  - 用户级别限流
  - 接口级别限流
- [x] 4.1.2 接口熔断
  - Resilience4j配置
  - 降级策略
  - 监控告警
- [ ] 4.1.3 任务断点续跑
  - 失败任务重试
  - 检查点保存
  - 恢复机制

**验证方式**：压力测试验证限流熔断效果

### 任务 4.2：监控与日志
- [ ] 4.2.1 指标采集
  - Micrometer配置
  - 自定义指标
  - Prometheus端点
- [ ] 4.2.2 日志管理
  - Logback配置
  - 结构化日志
  - 日志聚合
- [ ] 4.2.3 健康检查
  - Actuator端点
  - 自定义健康指示器
  - 告警机制

**验证方式**：访问 /actuator/prometheus 验证指标暴露

## 阶段五：前端开发

### 任务 5.1：Vue3项目搭建
- [ ] 5.1.1 项目初始化
  - Vite + Vue3 + TypeScript
  - 组件库引入（Element Plus）
  - 路由配置
- [ ] 5.1.2 状态管理
  - Pinia配置
  - 用户状态
  - 任务状态

**验证方式**：项目成功启动，无编译错误

### 任务 5.2：核心功能开发
- [ ] 5.2.1 K线图模块
  - ECharts集成
  - 股票代码搜索
  - 技术指标叠加
- [ ] 5.2.2 Agent对话面板
  - 多Agent切换
  - 消息气泡
  - SSE实时消息
- [ ] 5.2.3 自选股管理
  - 添加/删除自选
  - 股票列表展示
  - 快速分析入口
- [ ] 5.2.4 报告导出
  - 报告预览
  - PDF下载
  - 分享功能

**验证方式**：浏览器手动测试所有功能

## 阶段六：系统集成测试

### 任务 6.1：端到端测试
- [ ] 6.1.1 完整流水线测试
  - 用户发起分析
  - 全流程执行
  - 结果验证
- [ ] 6.1.2 多模型辩论测试
  - 不同立场辩论
  - 仲裁结果准确性
- [ ] 6.1.3 并发测试
  - 100并发用户
  - 系统稳定性
  - 性能指标

**验证方式**：测试报告生成，缺陷率 < 1%

### 任务 6.2：安全测试
- [ ] 6.2.1 认证授权测试
  - JWT有效性
  - 权限越界
- [ ] 6.2.2 数据安全测试
  - SQL注入
  - XSS攻击
  - 敏感信息泄露

**验证方式**：安全扫描无高危漏洞

## 任务依赖关系

```
阶段一（基础设施）
├── 任务1.1 → 任务1.2
└── 任务1.2 → 阶段二所有任务

阶段二（核心模块）
├── 任务2.1 → 任务2.2
├── 任务2.2 → 任务2.3, 任务2.4
├── 任务2.3 → 任务2.4.5
└── 任务2.4 → 任务2.5

阶段三（接口通信）
├── 任务3.1 → 任务3.2
└── 任务3.2 → 阶段五前端开发

阶段四（高可用）
└── 独立进行，可与阶段二并行

阶段五（前端）
└── 依赖阶段三完成后开始

阶段六（集成测试）
└── 依赖所有阶段完成
```

## 并行执行建议

以下任务可以并行执行：
- 任务2.4.2（研究员Agent）和 任务2.4.3（技术分析师）
- 任务2.4.4（舆情分析师）和 任务2.4.5（投资经理）
- 任务3.1（REST API）和 任务4.1（限流熔断）
- 阶段五（前端）和 阶段四（监控）
