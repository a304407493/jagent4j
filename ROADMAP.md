# JAgent4J 开发路线图

## 总体规划

**开发周期**：约 6-8 个月（全职开发）

**里程碑**：
- Phase 1：核心基础（1.5月）
- Phase 2：RAG 能力（1.5月）
- Phase 3：Agent 框架（1月）
- Phase 4：工作流与多 Agent（1.5月）
- Phase 5：生态完善（1月）
- Phase 6：文档与示例（0.5月）

---

## Phase 1: 核心基础（Week 1-6）

### Week 1-2: 项目初始化

**目标**：搭建项目骨架，建立开发规范

**任务**：
- [ ] 创建多模块 Gradle 项目结构
- [ ] 配置 Gradle Kotlin DSL + Maven 双构建
- [ ] 设置代码规范（Checkstyle、SpotBugs）
- [ ] 配置 CI/CD（GitHub Actions）
- [ ] 创建基础包结构

**产出**：
```
jagent4j/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
├── jagent4j-core/
├── jagent4j-memory/
├── jagent4j-tools/
├── .github/
│   └── workflows/
│       ├── ci.yml
│       └── release.yml
└── checkstyle.xml
```

---

### Week 3-4: jagent4j-core 模块

**目标**：实现 Chat、Prompt 核心抽象

**任务**：
- [ ] `ChatLanguageModel` 统一接口
- [ ] OpenAI、Anthropic、Gemini 适配器
- [ ] Ollama 本地模型支持
- [ ] `PromptTemplate` 模板引擎
- [ ] `Message` 消息抽象（System、User、Assistant）
- [ ] SPI 扩展机制
- [ ] 单元测试（覆盖率 > 80%）

**核心类**：
```java
dev.jagent4j.core/
├── chat/
│   ├── ChatLanguageModel.java
│   ├── StreamingChatModel.java
│   └── ChatModelBuilder.java
├── prompt/
│   ├── PromptTemplate.java
│   └── PromptVariable.java
├── message/
│   ├── Message.java
│   ├── SystemMessage.java
│   ├── UserMessage.java
│   └── AssistantMessage.java
└── spi/
    └── ModelProvider.java
```

---

### Week 5-6: jagent4j-memory + jagent4j-tools

**目标**：实现记忆系统和工具框架

**jagent4j-memory 任务**：
- [ ] `Memory` 接口定义
- [ ] `ConversationBufferMemory`
- [ ] `ConversationSummaryMemory`
- [ ] `VectorMemory`
- [ ] `MemoryStore` SPI（Redis、PostgreSQL）

**jagent4j-tools 任务**：
- [ ] `Tool` 接口定义
- [ ] `ToolRegistry` 注册中心
- [ ] `ToolExecutor` 执行器
- [ ] `ToolSandbox` 安全沙箱
- [ ] 内置工具：WebSearch、Calculator、FileSystem

---

## Phase 2: RAG 能力（Week 7-12）

### Week 7-8: jagent4j-rag 基础

**目标**：实现 10 种基础 RAG 技术

**任务**：
- [ ] RAG 核心抽象（Document、Chunker、Retriever）
- [ ] Simple RAG
- [ ] Semantic Chunking
- [ ] Small to Big Retrieval
- [ ] 上下文增强检索
- [ ] Chunk 标题增强
- [ ] 文档增强
- [ ] 查询转换
- [ ] 重排序
- [ ] 连续片段检索

---

### Week 9-10: jagent4j-rag-advanced

**目标**：实现 7 种高级 RAG 技术

**任务**：
- [ ] 上下文压缩
- [ ] 用户反馈循环优化
- [ ] 自我检索增强（CFRAG）
- [ ] 知识图谱 RAG
- [ ] 层次化索引
- [ ] 假设性文档检索（HyDE）
- [ ] 融合检索（Fusion）
- [ ] 纠错相关查询（CRG）

---

### Week 11-12: 向量存储集成

**目标**：集成主流向量数据库

**任务**：
- [ ] Milvus 集成
- [ ] Pinecone 集成
- [ ] PGVector 集成
- [ ] Chroma 集成
- [ ] Weaviate 集成
- [ ] 统一 `EmbeddingStore` SPI

---

## Phase 3: Agent 框架（Week 13-16）

### Week 13-14: jagent4j-agent 核心

**目标**：实现单 Agent 框架

**任务**：
- [ ] `Agent` 核心类
- [ ] `Planner` 规划器（ReAct、CoT）
- [ ] `Executor` 执行器
- [ ] `Reflector` 反思器
- [ ] 工具调用机制
- [ ] 错误处理与重试

---

### Week 15-16: Agent 高级能力

**目标**：增强 Agent 能力

**任务**：
- [ ] 多轮对话 Agent
- [ ] RAG Agent
- [ ] 代码执行 Agent
- [ ] 自主规划 Agent
- [ ] Agent 配置 DSL

---

## Phase 4: 工作流与多 Agent（Week 17-22）

### Week 17-18: jagent4j-workflow 核心

**目标**：基于 LangGraph4j 实现工作流

**任务**：
- [ ] `StateGraph` 状态图
- [ ] `Node` 节点抽象
- [ ] `Edge` 边（普通边、条件边）
- [ ] `Checkpoint` 检查点
- [ ] 状态持久化（Redis、PostgreSQL）

---

### Week 19-20: 人机协作与循环

**目标**：实现人机协作和循环迭代

**任务**：
- [ ] 断点暂停机制
- [ ] 人工审批节点
- [ ] 信号恢复
- [ ] 条件循环节点
- [ ] 反思迭代循环
- [ ] 最大迭代限制

---

### Week 21-22: jagent4j-multi-agent

**目标**：实现多 Agent 协作

**任务**：
- [ ] `AgentTeam` 团队
- [ ] `Coordinator` 协调器
  - RouterCoordinator
  - DecomposeCoordinator
  - HierarchicalCoordinator
- [ ] `Aggregator` 聚合器
  - VotingAggregator
  - LlmAggregator
  - WeightedAggregator
- [ ] Agent 通信机制
- [ ] 并行执行

---

## Phase 5: 生态完善（Week 23-26）

### Week 23-24: Spring Boot Starter

**目标**：提供 Spring Boot 集成

**任务**：
- [ ] `jagent4j-spring-boot-starter` 模块
- [ ] 自动配置类
- [ ] Properties 配置
- [ ] 条件装配
- [ ] Actuator 端点
- [ ] Spring AI 兼容

---

### Week 25-26: 监控与追踪

**目标**：集成 LangSmith4j 监控

**任务**：
- [ ] Trace 注解
- [ ] Span 管理
- [ ] 指标收集
- [ ] 日志集成
- [ ] 可视化仪表板

---

## Phase 6: 文档与示例（Week 27-28）

### Week 27: 文档完善

**目标**：完善项目文档

**任务**：
- [ ] README 完善（徽章、快速开始）
- [ ] CONTRIBUTING.md
- [ ] CHANGELOG.md
- [ ] API 文档（Javadoc）
- [ ] 架构图（Mermaid）
- [ ] 中英文档

---

### Week 28: 示例应用

**目标**：提供完整示例

**任务**：
- [ ] example-chat：聊天机器人
- [ ] example-rag：文档问答
- [ ] example-agent：自主 Agent
- [ ] example-multi-agent：多 Agent 协作
- [ ] example-workflow：工作流编排
- [ ] 部署示例（Docker、K8s）

---

## 发布计划

| 版本 | 时间 | 内容 |
|------|------|------|
| v0.1.0 | Week 6 | core + memory + tools |
| v0.2.0 | Week 12 | RAG 完整实现 |
| v0.3.0 | Week 16 | Agent 框架 |
| v0.4.0 | Week 22 | Workflow + Multi-Agent |
| v0.5.0 | Week 26 | Spring Boot Starter |
| v1.0.0 | Week 28 | 正式版发布 |

---

## 技术债务管理

**每个 Sprint 结束时**：
1. 代码审查
2. 测试覆盖率检查（目标 > 80%）
3. 性能基准测试
4. 文档更新
5. Issue 清理

---

## 面试展示重点

### 核心亮点
1. **架构设计**：模块化、SPI 扩展、分层清晰
2. **RAG 实现**：17 种技术完整实现
3. **多 Agent**：协作模式、状态管理
4. **工程实践**：CI/CD、测试、文档

### 讲解顺序
1. 项目背景与目标
2. 整体架构设计
3. 核心模块实现（选 2-3 个深入讲解）
4. RAG 技术实现（选 3-5 种讲解）
5. 多 Agent 协作设计
6. 工程实践与开源规范

### 对比分析
- vs LangChain4j：更完整的 RAG 实现、多 Agent 支持
- vs LangGraph4j：更高层的抽象、开箱即用
- vs Spring AI：独立于 Spring、更灵活
