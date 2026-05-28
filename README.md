# JAgent4J - Java AI Agent 开源框架

> 基于 LangChain4j、LangGraph4j、LangSmith4j 的企业级 AI Agent 开发框架

## 项目定位

**框架 + Demo 应用**：既提供完整的 Agent 开发 SDK，也提供可直接运行的应用示例

**目标用户**：
- 企业开发者：开箱即用、低代码配置
- 开源社区：架构清晰、扩展性强、代码质量高

## 核心特性

### 基础能力
- ✅ Chat：多模型统一接口（OpenAI、Claude、Gemini、本地模型）
- ✅ Prompt：模板引擎、动态变量、版本管理
- ✅ Memory：短期记忆、长期记忆、向量记忆、摘要记忆
- ✅ Tools：工具注册、安全执行、自动发现

### 高级特性
- ✅ 状态持久化：多存储后端（Redis、PostgreSQL、MongoDB）
- ✅ 人机协作：断点暂停、人工审批、信号恢复
- ✅ 多智能体协作：角色分工、任务委派、结果汇总
- ✅ 循环与迭代：条件循环、反思迭代、自我优化

### RAG 能力（17种）
| 类型 | 技术名称 | 模块 |
|------|---------|------|
| 基础 | Simple RAG | rag |
| 分块 | Semantic Chunking | rag |
| 分块 | Small to Big Retrieval | rag |
| 增强 | 上下文增强检索 | rag |
| 增强 | Chunk 标题增强 | rag |
| 增强 | 文档增强 | rag-advanced |
| 查询 | 查询转换 | rag |
| 查询 | 重排序 | rag |
| 查询 | 连续片段检索 | rag |
| 查询 | 上下文压缩 | rag-advanced |
| 优化 | 用户反馈循环优化 | rag-advanced |
| 优化 | 自我检索增强（CFRAG） | rag-advanced |
| 高级 | 知识图谱 RAG | rag-advanced |
| 高级 | 层次化索引 | rag-advanced |
| 高级 | 假设性文档检索（HyDE） | rag-advanced |
| 高级 | 融合检索（Fusion） | rag-advanced |
| 高级 | 纠错相关查询（CRG） | rag-advanced |

## 技术栈

| 类别 | 技术选型 |
|------|---------|
| 核心框架 | LangChain4j 1.12+ |
| 工作流 | LangGraph4j |
| 监控追踪 | LangSmith4j |
| 构建工具 | Gradle (Kotlin DSL) + Maven |
| Spring集成 | Spring Boot 3.x Starter |
| 向量存储 | Milvus、Pinecone、PGVector、Chroma |
| 状态存储 | Redis、PostgreSQL、MongoDB |
| 测试框架 | JUnit 5、Testcontainers |

## 模块架构

```
jagent4j/
├── jagent4j-core                    # 核心：基础抽象、Chat、Prompt
├── jagent4j-memory                  # 记忆系统
├── jagent4j-tools                   # 工具系统
├── jagent4j-rag                     # RAG 核心（10种基础+中级）
├── jagent4j-rag-advanced            # 高级 RAG（7种高级技术）
├── jagent4j-agent                   # 单 Agent 框架
├── jagent4j-workflow                # 工作流编排
├── jagent4j-multi-agent             # 多 Agent 协作
├── jagent4j-spring-boot-starter     # Spring Boot 自动配置
├── jagent4j-examples                # 示例应用
│   ├── example-chat                 # 聊天机器人示例
│   ├── example-rag                  # RAG 问答示例
│   ├── example-agent                # 单 Agent 示例
│   ├── example-multi-agent          # 多 Agent 协作示例
│   └── example-workflow             # 工作流示例
├── docs/                            # 文档
│   ├── architecture.md              # 架构设计
│   ├── rag-guide.md                 # RAG 实现指南
│   └── api-reference.md             # API 参考
└── build.gradle.kts                 # 根构建配置
```

## 依赖关系

```
core (基础)
  ↓
memory, tools (依赖 core)
  ↓
rag (依赖 core, memory)
  ↓
rag-advanced (依赖 rag)
  ↓
agent (依赖 core, memory, tools)
  ↓
workflow (依赖 agent, rag)
  ↓
multi-agent (依赖 workflow)
  ↓
spring-boot-starter (聚合所有模块)
```

## 快速开始

```java
// 创建 Agent
Agent agent = Agent.builder()
    .name("智能助手")
    .llm(ChatLanguageModel.openAi("gpt-4"))
    .memory(new ConversationBufferMemory())
    .tools(new SearchTool(), new CalculatorTool())
    .build();

// 执行任务
String result = agent.execute("帮我分析今天的天气趋势");
```

## 开发路线

详见 [ROADMAP.md](./ROADMAP.md)

## 许可证

Apache License 2.0
