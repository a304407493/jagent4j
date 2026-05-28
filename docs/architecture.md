# JAgent4J 架构设计文档

## 一、整体架构

### 1.1 分层架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                    Application Layer                             │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │              jagent4j-spring-boot-starter               │   │
│  └─────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│                    Orchestration Layer                           │
│  ┌──────────────────┐  ┌───────────────────────────────────┐   │
│  │  jagent4j-multi- │  │      jagent4j-workflow            │   │
│  │      agent       │  │  (状态机、循环、人机协作)          │   │
│  └──────────────────┘  └───────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│                      Agent Layer                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    jagent4j-agent                        │  │
│  │        (规划、执行、反思、工具调用)                       │  │
│  └──────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────┤
│                      RAG Layer                                   │
│  ┌──────────────────┐  ┌───────────────────────────────────┐   │
│  │  jagent4j-rag    │  │    jagent4j-rag-advanced          │   │
│  │  (10种基础技术)   │  │      (7种高级技术)                │   │
│  └──────────────────┘  └───────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│                    Capability Layer                              │
│  ┌────────────────┐  ┌──────────────┐  ┌──────────────────┐   │
│  │ jagent4j-memory│  │jagent4j-tools│  │                  │   │
│  └────────────────┘  └──────────────┘  │                  │   │
├─────────────────────────────────────────────────────────────────┤
│                      Core Layer                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    jagent4j-core                         │  │
│  │    (Chat、Prompt、基础抽象、SPI)                          │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 模块职责

| 模块 | 职责 | 核心类 |
|------|------|--------|
| **core** | 基础抽象、Chat 统一接口、Prompt 模板 | `ChatLanguageModel`, `PromptTemplate`, `Message` |
| **memory** | 记忆管理、上下文保持 | `Memory`, `ConversationBufferMemory`, `VectorMemory` |
| **tools** | 工具定义、执行、安全沙箱 | `Tool`, `ToolExecutor`, `ToolRegistry` |
| **rag** | 基础 RAG 实现 | `RagEngine`, `DocumentLoader`, `Retriever` |
| **rag-advanced** | 高级 RAG 技术 | `KnowledgeGraphRag`, `HyDERetriever`, `FusionRetriever` |
| **agent** | 单 Agent 框架 | `Agent`, `Planner`, `Executor`, `Reflector` |
| **workflow** | 工作流编排 | `StateGraph`, `Node`, `Edge`, `Checkpoint` |
| **multi-agent** | 多 Agent 协作 | `AgentTeam`, `Coordinator`, `VotingStrategy` |

---

## 二、核心模块设计

### 2.1 jagent4j-core

#### 2.1.1 Chat 统一接口

```java
/**
 * 统一的聊天模型接口
 */
public interface ChatLanguageModel {

    /**
     * 同步生成
     */
    String generate(String prompt);

    /**
     * 带消息列表生成
     */
    String generate(List<Message> messages);

    /**
     * 流式生成
     */
    Flux<String> stream(String prompt);

    /**
     * 带工具调用生成
     */
    Result<Answer> generate(List<Message> messages, List<ToolSpecification> tools);
}

/**
 * 模型构建器 - 支持多种模型
 */
public class ChatModelBuilder {
    public static ChatLanguageModel openAi(String modelName);
    public static ChatLanguageModel anthropic(String modelName);
    public static ChatLanguageModel gemini(String modelName);
    public static ChatLanguageModel ollama(String modelName);
    public static ChatLanguageModel custom(ChatLanguageModel model);
}
```

#### 2.1.2 Prompt 模板系统

```java
/**
 * 提示词模板
 */
public class PromptTemplate {
    private String template;
    private Map<String, Object> variables;

    public PromptTemplate from(String template);
    public PromptTemplate with(String key, Object value);
    public PromptTemplate withAll(Map<String, Object> variables);
    public String render();
}

// 使用示例
String prompt = PromptTemplate.from("""
    你是一个{{role}}，请分析以下内容：
    {{content}}

    分析要求：{{requirements}}
    """)
    .with("role", "数据分析师")
    .with("content", document)
    .with("requirements", "找出关键趋势")
    .render();
```

#### 2.1.3 SPI 扩展机制

```java
/**
 * 模型提供者 SPI
 */
public interface ModelProvider {
    String name();
    ChatLanguageModel create(ModelConfig config);
    boolean supports(String modelName);
}

// 通过 ServiceLoader 自动发现
ServiceLoader<ModelProvider> providers = ServiceLoader.load(ModelProvider.class);
```

---

### 2.2 jagent4j-memory

#### 2.2.1 记忆接口设计

```java
/**
 * 记忆系统接口
 */
public interface Memory {
    void add(Message message);
    List<Message> getMessages();
    void clear();
    Optional<Message> getLast();
}

/**
 * 对话缓冲记忆
 */
public class ConversationBufferMemory implements Memory {
    private final int maxMessages;
    private final List<Message> messages = new ArrayList<>();
}

/**
 * 对话摘要记忆 - 自动压缩历史
 */
public class ConversationSummaryMemory implements Memory {
    private final ChatLanguageModel summarizer;
    private String summary;
    private final List<Message> recentMessages;
}

/**
 * 向量记忆 - 语义检索历史
 */
public class VectorMemory implements Memory {
    private final EmbeddingStore store;
    private final EmbeddingModel embeddingModel;

    List<Message> search(String query, int maxResults);
}
```

#### 2.2.2 记忆存储后端

```java
/**
 * 记忆存储接口
 */
public interface MemoryStore {
    void save(String sessionId, List<Message> messages);
    List<Message> load(String sessionId);
    void delete(String sessionId);
}

// 实现
public class RedisMemoryStore implements MemoryStore { }
public class PostgresMemoryStore implements MemoryStore { }
public class MongoMemoryStore implements MemoryStore { }
```

---

### 2.3 jagent4j-tools

#### 2.3.1 工具定义

```java
/**
 * 工具接口
 */
@FunctionalInterface
public interface Tool {
    String name();
    String description();
    ToolResult execute(ToolInput input);
}

/**
 * 工具输入/输出
 */
public record ToolInput(Map<String, Object> params) {}
public record ToolResult(boolean success, String output, Object data) {}

/**
 * 工具注册表
 */
public class ToolRegistry {
    private final Map<String, Tool> tools = new ConcurrentHashMap<>();

    void register(Tool tool);
    void registerAll(List<Tool> tools);
    Optional<Tool> get(String name);
    List<Tool> getAll();
}
```

#### 2.3.2 内置工具

```java
// 搜索工具
public class WebSearchTool implements Tool {
    public ToolResult execute(ToolInput input) {
        String query = input.get("query");
        // 调用搜索 API
    }
}

// 计算器工具
public class CalculatorTool implements Tool { }

// 代码执行工具（沙箱）
public class CodeExecutionTool implements Tool {
    private final Sandbox sandbox;
}

// 文件操作工具
public class FileSystemTool implements Tool { }
```

#### 2.3.3 安全沙箱

```java
/**
 * 工具执行沙箱
 */
public class ToolSandbox {
    private final Duration timeout;
    private final Set<String> allowedTools;
    private final ResourceLimit resourceLimit;

    public <T> T execute(Callable<T> task) {
        // 在受限环境中执行
    }
}
```

---

## 三、RAG 模块设计

### 3.1 RAG 核心流程

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  Document   │───▶│   Chunker   │───▶│  Embedder   │
│   Loader    │    │             │    │             │
└─────────────┘    └─────────────┘    └─────────────┘
                                              │
                                              ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  Generator  │◀───│   Retriever │◀───│   Vector    │
│             │    │             │    │   Store     │
└─────────────┘    └─────────────┘    └─────────────┘
```

### 3.2 17 种 RAG 技术实现

#### 基础 RAG（Simple RAG）

```java
public class SimpleRagEngine {
    public String query(String question) {
        List<Document> docs = retriever.retrieve(question, topK);
        String context = docs.stream().map(Document::content).join("\n");
        return llm.generate(prompt(context, question));
    }
}
```

#### 语义分块（Semantic Chunking）

```java
public class SemanticChunker implements Chunker {
    private final EmbeddingModel embeddingModel;
    private final double similarityThreshold;

    public List<Chunk> chunk(Document document) {
        // 基于语义相似度动态分割
        // 相似段落合并，不相似段落分割
    }
}
```

#### Small to Big Retrieval

```java
public class SmallToBigRetriever implements Retriever {
    // 检索小块，返回大块上下文
    public List<Document> retrieve(String query, int k) {
        List<Chunk> smallChunks = searchSmall(query, k);
        return smallChunks.stream()
            .map(this::expandToParent)
            .toList();
    }
}
```

#### 上下文增强检索

```java
public class ContextEnhancedRetriever implements Retriever {
    public List<Document> retrieve(String query, int k) {
        // 检索目标块
        List<Document> docs = baseRetriever.retrieve(query, k);
        // 添加前后文
        return docs.stream()
            .flatMap(d -> expandWithContext(d, beforeN, afterN))
            .toList();
    }
}
```

#### 查询转换

```java
public class QueryTransformer {
    // 多查询生成
    public List<String> multiQuery(String original) {
        return llm.generate("生成3个语义相同但表述不同的查询: " + original);
    }

    // HyDE（假设性文档嵌入）
    public String hyde(String query) {
        String hypotheticalDoc = llm.generate("生成假设性答案: " + query);
        return hypotheticalDoc;
    }
}
```

#### 重排序

```java
public class Reranker {
    private final CrossEncoderModel crossEncoder;

    public List<Document> rerank(String query, List<Document> docs, int topK) {
        return docs.stream()
            .map(d -> score(query, d))
            .sorted(descending())
            .limit(topK)
            .toList();
    }
}
```

#### 知询融合（Fusion）

```java
public class FusionRetriever implements Retriever {
    public List<Document> retrieve(String query, int k) {
        // 生成多查询
        List<String> queries = queryExpander.expand(query);
        // 并行检索
        List<List<Document>> results = queries.parallelStream()
            .map(baseRetriever::retrieve)
            .toList();
        // Reciprocal Rank Fusion 合并
        return rrfMerge(results, k);
    }
}
```

#### 知询纠错（CRG - Corrective RAG）

```java
public class CorrectiveRag {
    public String query(String question) {
        List<Document> docs = retriever.retrieve(question);

        // 相关性评估
        for (Document doc : docs) {
            String assessment = llm.generate(
                "文档是否相关？(yes/no): " + doc.content()
            );
            if (assessment.equals("no")) {
                // 网络搜索补充
                docs.addAll(webSearch(question));
            }
        }

        return generate(question, docs);
    }
}
```

#### 知询反馈循环（CFRAG）

```java
public class FeedbackLoopRag {
    public String query(String question) {
        int iterations = 0;
        String answer;
        do {
            answer = baseRag.query(question);
            String feedback = llm.generate(
                "答案是否充分？需要补充什么？: " + answer
            );
            if (feedback.equals("complete")) break;
            question = refineQuery(question, feedback);
        } while (iterations++ < maxIterations);

        return answer;
    }
}
```

#### 知识图谱 RAG

```java
public class KnowledgeGraphRag {
    private final GraphStore graphStore;

    public String query(String question) {
        // 实体抽取
        List<Entity> entities = extractor.extract(question);
        // 图谱检索
        List<Triple> triples = graphStore.query(entities);
        // 路径推理
        List<Path> paths = graphStore.findPaths(entities);
        // 组合生成
        return generate(question, triples, paths);
    }
}
```

#### 层次化索引

```java
public class HierarchicalIndex {
    // 两层索引：摘要层 + 详情层
    public List<Document> retrieve(String query, int k) {
        // 先检索摘要
        List<Summary> summaries = summaryIndex.search(query, k);
        // 再检索详情
        return summaries.stream()
            .flatMap(s -> detailIndex.search(s.id(), k))
            .toList();
    }
}
```

---

## 四、Agent 模块设计

### 4.1 单 Agent 架构

```java
/**
 * Agent 核心接口
 */
public class Agent {
    private final ChatLanguageModel llm;
    private final Memory memory;
    private final ToolRegistry tools;
    private final Planner planner;
    private final Executor executor;

    public String execute(String task) {
        // 1. 规划
        Plan plan = planner.plan(task);

        // 2. 执行
        Result result = executor.execute(plan);

        // 3. 反思（可选）
        if (needsReflection(result)) {
            result = reflect(task, result);
        }

        return result.output();
    }
}
```

### 4.2 规划器

```java
public interface Planner {
    Plan plan(String task);
}

public class ReActPlanner implements Planner {
    // Reasoning + Acting 交替
    public Plan plan(String task) {
        return Plan.builder()
            .addStep("思考: 分析任务")
            .addStep("行动: 选择工具")
            .addStep("观察: 获取结果")
            .addStep("思考: 下一步")
            .build();
    }
}
```

### 4.3 执行器

```java
public class AgentExecutor {
    public Result execute(Plan plan) {
        Result result = null;
        for (Step step : plan.steps()) {
            result = switch (step.type()) {
                case THINK -> think(step);
                case ACT -> act(step);
                case OBSERVE -> observe(step);
            };
        }
        return result;
    }
}
```

---

## 五、Workflow 模块设计

### 5.1 状态图工作流

```java
/**
 * 基于 LangGraph4j 的状态工作流
 */
public class StateGraph<S extends AgentState> {
    private final Map<String, Node<S>> nodes;
    private final Map<String, List<Edge<S>>> edges;
    private final S initialState;

    public StateGraph<S> addNode(String name, NodeAction<S> action);
    public StateGraph<S> addEdge(String from, String to);
    public StateGraph<S> addConditionalEdge(String from, ConditionalEdge<S> edge);
    public CompiledGraph<S> compile();
}
```

### 5.2 状态持久化

```java
/**
 * 检查点管理器
 */
public interface CheckpointManager {
    void save(String threadId, AgentState state);
    Optional<AgentState> load(String threadId);
    List<Checkpoint> list(String threadId);
}

// 实现
public class RedisCheckpointManager implements CheckpointManager { }
public class PostgresCheckpointManager implements CheckpointManager { }
```

### 5.3 人机协作

```java
/**
 * 断点与人工审批
 */
public class HumanApprovalNode implements NodeAction<AgentState> {
    public Map<String, Object> apply(AgentState state) {
        // 设置断点，等待人工输入
        state.setBreakpoint(true);
        return Map.of("status", "waiting_approval");
    }
}

// 恢复执行
public void resume(String threadId, ApprovalDecision decision) {
    AgentState state = checkpointManager.load(threadId);
    state.setApproval(decision);
    workflow.resume(state);
}
```

### 5.4 循环与迭代

```java
/**
 * 条件循环节点
 */
public class LoopNode implements NodeAction<AgentState> {
    private final Predicate<AgentState> condition;
    private final NodeAction<AgentState> body;

    public Map<String, Object> apply(AgentState state) {
        while (condition.test(state)) {
            body.apply(state);
        }
        return state.toMap();
    }
}

/**
 * 反思迭代
 */
public class ReflectionLoop implements NodeAction<AgentState> {
    public Map<String, Object> apply(AgentState state) {
        String output = state.get("output");
        String critique = llm.generate("批评并改进: " + output);

        if (isGoodEnough(critique)) {
            return Map.of("output", output);
        }

        // 继续迭代改进
        return apply(state.with("feedback", critique));
    }
}
```

---

## 六、Multi-Agent 模块设计

### 6.1 多 Agent 协作模式

```java
/**
 * Agent 团队
 */
public class AgentTeam {
    private final List<Agent> agents;
    private final Coordinator coordinator;
    private final Aggregator aggregator;

    public String execute(String task) {
        // 1. 任务分配
        Map<Agent, SubTask> assignments = coordinator.assign(task, agents);

        // 2. 并行执行
        Map<Agent, Result> results = assignments.entrySet().parallelStream()
            .collect(toMap(
                Map.Entry::getKey,
                e -> e.getKey().execute(e.getValue())
            ));

        // 3. 结果聚合
        return aggregator.aggregate(results);
    }
}
```

### 6.2 协调器

```java
public interface Coordinator {
    Map<Agent, SubTask> assign(String task, List<Agent> agents);
}

// 路由协调器
public class RouterCoordinator implements Coordinator {
    public Map<Agent, SubTask> assign(String task, List<Agent> agents) {
        Agent best = selectBestAgent(task, agents);
        return Map.of(best, new SubTask(task));
    }
}

// 分解协调器
public class DecomposeCoordinator implements Coordinator {
    public Map<Agent, SubTask> assign(String task, List<Agent> agents) {
        List<SubTask> subTasks = decompose(task);
        return assignToAgents(subTasks, agents);
    }
}
```

### 6.3 聚合策略

```java
public interface Aggregator {
    String aggregate(Map<Agent, Result> results);
}

// 投票聚合
public class VotingAggregator implements Aggregator {
    public String aggregate(Map<Agent, Result> results) {
        return results.values().stream()
            .collect(groupingBy(Result::output, counting()))
            .entrySet().stream()
            .max(comparingByValue())
            .map(Map.Entry::getKey)
            .orElseThrow();
    }
}

// LLM 聚合
public class LlmAggregator implements Aggregator {
    public String aggregate(Map<Agent, Result> results) {
        return llm.generate("综合以下答案: " + results.values());
    }
}
```

---

## 七、扩展点设计

### 7.1 核心扩展点

| 扩展点 | 接口 | 默认实现 |
|--------|------|---------|
| 模型提供者 | `ModelProvider` | OpenAI, Anthropic, Gemini |
| 记忆存储 | `MemoryStore` | InMemory, Redis, PostgreSQL |
| 向量存储 | `EmbeddingStore` | Milvus, Pinecone, PGVector |
| 工具 | `Tool` | 内置工具集 |
| 分块器 | `Chunker` | 语义分块、固定分块 |
| 检索器 | `Retriever` | 向量检索、混合检索 |
| 协调器 | `Coordinator` | 路由、分解 |

### 7.2 自定义扩展示例

```java
// 自定义工具
@ToolDefinition(
    name = "database_query",
    description = "执行数据库查询"
)
public class DatabaseQueryTool implements Tool {
    public ToolResult execute(ToolInput input) {
        String sql = input.get("sql");
        return executeQuery(sql);
    }
}

// 自定义 RAG 策略
public class CustomRagStrategy implements RagStrategy {
    public List<Document> retrieve(String query) {
        // 自定义检索逻辑
    }
}
```

---

## 八、性能与可靠性

### 8.1 异步与流式

```java
// 异步执行
CompletableFuture<String> future = agent.executeAsync(task);

// 流式输出
Flux<String> stream = agent.stream(task);
stream.subscribe(System.out::println);
```

### 8.2 重试与容错

```java
public class ResilientAgent {
    private final RetryPolicy retryPolicy;
    private final CircuitBreaker circuitBreaker;

    public String execute(String task) {
        return circuitBreaker.execute(() ->
            retryPolicy.execute(() -> agent.execute(task))
        );
    }
}
```

### 8.3 监控与追踪

```java
// 集成 LangSmith4j
@Traced
public String execute(String task) {
    Span span = tracer.spanBuilder("agent.execute").startSpan();
    try {
        return doExecute(task);
    } finally {
        span.end();
    }
}
```
