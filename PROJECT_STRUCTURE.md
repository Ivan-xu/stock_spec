# 多Agent股市分析系统 - Gradle多模块项目

## 项目概述
这是一个基于Java 21 + Spring Boot 3.2.x + Gradle 8.x 构建的多Agent股市分析系统。

## 技术栈
- **Java版本**: 21
- **Spring Boot版本**: 3.2.0
- **构建工具**: Gradle 8.5
- **响应式编程**: Project Reactor
- **数据库**: PostgreSQL + R2DBC
- **缓存**: Redis
- **AI集成**: SpringAI
- **熔断器**: Resilience4j
- **代码规范**: Checkstyle

## 模块结构

### 1. stock-common（公共模块）
**功能**：提供公共基础类、工具类和通用组件
- `ApiResponse`: 统一API响应格式
- `ErrorCode`: 错误码定义
- `BaseEntity`: 实体基类
- `PageRequest`: 分页请求

**依赖配置**：
- Spring WebFlux
- Spring Data JPA
- Spring Data Redis Reactive
- Reactor Core
- Resilience4j

### 2. stock-api（API模块）
**功能**：提供REST API接口层
- `StockAgentController`: 代理控制器
  - `/api/v1/agents/health`: 健康检查
  - `/api/v1/agents/analyze`: 股票分析
  - `/api/v1/agents/recommend`: 股票推荐
  - `/api/v1/agents/status/{agentId}`: 代理状态查询
  - `/api/v1/agents/execute`: 任务执行

**依赖配置**：
- stock-common
- stock-agent
- stock-data
- Spring WebFlux/Web MVC
- Validation

### 3. stock-agent（Agent核心模块）
**功能**：实现多Agent协作框架
- `Agent`: Agent接口
- `AgentRequest/Response`: 请求响应模型
- `AgentType`: 代理类型枚举（分析、交易、研究、风险、报告、编排）
- `AbstractAgent`: Agent抽象基类（提供超时、错误处理机制）

**依赖配置**：
- stock-common
- stock-llm
- stock-data
- Reactor Core
- Resilience4j（熔断、限流）

### 4. stock-llm（LLM网关模块）
**功能**：封装大语言模型调用
- `LlmGateway`: LLM网关接口
- `LlmConfig`: LLM配置
- `LlmProvider`: 支持的LLM提供商（OpenAI, Anthropic, Bedrock等）

**依赖配置**：
- stock-common
- SpringAI OpenAI/Anthropic/Bedrock
- Reactor Core
- Resilience4j

### 5. stock-data（数据层模块）
**功能**：数据访问层
- `StockEntity`: 股票数据实体
- `StockRepository`: 股票数据仓库接口（响应式）

**依赖配置**：
- stock-common
- Spring Data JPA
- Spring Data R2DBC
- Reactor Core
- PostgreSQL Driver

### 6. stock-report（报告生成模块）
**功能**：生成各种分析报告
- `ReportGenerator`: 报告生成器接口
- `Report`: 报告模型
- `ReportRequest`: 报告请求
- `ReportType`: 报告类型枚举
- `ReportStatus`: 报告状态枚举

**依赖配置**：
- stock-common
- stock-llm
- stock-data
- iText7（PDF生成）

### 7. stock-infra（基础设施模块）
**功能**：提供基础设施配置和服务
- `InfraProperties`: 基础设施配置属性
- `ResilienceConfig`: 弹性配置（熔断器、限流器）

**依赖配置**：
- stock-common
- Spring Cloud Gateway
- Resilience4j全家桶
- Redis
- Kafka

## 项目结构

```
stock_spec/
├── build.gradle.kts                    # 根构建配置
├── settings.gradle.kts                 # 模块配置
├── config/
│   └── checkstyle/                     # 代码规范配置
│       ├── checkstyle.xml
│       ├── import-control.xml
│       └── suppressions.xml
├── gradle/wrapper/                     # Gradle包装器
│   └── gradle-wrapper.properties
├── buildSrc/                           # 构建源配置
│   └── src/main/kotlin/
│       └── CommonConventionPlugin.kt   # 公共约定插件
├── stock-common/                       # 公共模块
│   └── build.gradle.kts
├── stock-api/                          # API模块
│   ├── build.gradle.kts
│   └── src/main/
│       ├── java/.../controller/
│       └── resources/
│           └── application.yml
├── stock-agent/                        # Agent模块
│   └── build.gradle.kts
├── stock-llm/                          # LLM模块
│   └── build.gradle.kts
├── stock-data/                         # 数据模块
│   └── build.gradle.kts
├── stock-report/                       # 报告模块
│   └── build.gradle.kts
└── stock-infra/                        # 基础设施模块
    └── build.gradle.kts
```

## 关键配置

### Java版本
```kotlin
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
```

### Spring Boot版本
```kotlin
id("org.springframework.boot") version "3.2.0"
```

### Checkstyle代码规范
- 配置文件位置: `config/checkstyle/`
- 方法长度限制: 150行
- 类长度限制: 2000行
- 循环复杂度限制: 15

## 使用说明

### 编译项目
```bash
./gradlew build
```

### 运行Checkstyle
```bash
./gradlew checkstyleMain
```

### 运行测试
```bash
./gradlew test
```

### 构建所有模块
```bash
./gradlew assemble
```

## 依赖关系图

```
stock-api
  ├── stock-common
  ├── stock-agent
  └── stock-data

stock-agent
  ├── stock-common
  ├── stock-llm
  └── stock-data

stock-llm
  └── stock-common

stock-data
  └── stock-common

stock-report
  ├── stock-common
  ├── stock-llm
  └── stock-data

stock-infra
  └── stock-common
```

## 特性

1. **响应式编程**：全面采用Project Reactor实现响应式编程
2. **弹性设计**：集成Resilience4j实现熔断、限流、重试机制
3. **多Agent协作**：支持多种类型的Agent协同工作
4. **代码质量**：严格的Checkstyle代码规范检查
5. **配置分离**：不同环境使用不同配置文件
6. **模块化设计**：清晰的模块职责划分，低耦合高内聚
