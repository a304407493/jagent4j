# RAG 实现指南 - 17 种技术详解

## 概述

本文档详细说明 JAgent4J 中 17 种 RAG 技术的实现方案，按难度和依赖关系分类。

---

## 一、基础 RAG（jagent4j-rag 模块）

### 1. Simple RAG（基础 RAG）

**原理**：最简单的检索增强生成流程

**流程**：
```
Query → Embedding → Vector Search → Context → LLM → Answer
```

**实现**：

```java
public class SimpleRagEngine implements RagEngine {
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore store;
    private final ChatLanguageModel llm;
    private final int topK;

    @Override
    public String query(String question) {
        // 1. 查询向量化
        Embedding queryEmbedding = embeddingModel.embed(question);

        // 2. 向量检索
        List<EmbeddingMatch> matches = store.findRelevant(queryEmbedding, topK);

        // 3. 构建上下文
        String context = matches.stream()
            .map(m -> m.embedded().text())
            .collect(Collectors.joining("\n\n"));

        // 4. 生成答案
        String prompt = """
            基于以下上下文回答问题：
            
            上下文：
            {{context}}
            
            问题：{{question}}
            """;

        return llm.generate(PromptTemplate.from(prompt)
            .with("context", context)
            .with("question", question)
            .render());
    }
}
```

**配置**：

```yaml
rag:
  simple:
    top-k: 5
    embedding-model: text-embedding-3-small
    vector-store: milvus
```

---

### 2. Semantic Chunking（语义分块）

**原理**：基于语义相似度动态分割文档，保持语义完整性

**流程**：
```
Document → Sentences → Similarity Calc → Merge/Split → Chunks
```

**实现**：

```java
public class SemanticChunker implements Chunker {
    private final EmbeddingModel embeddingModel;
    private final double similarityThreshold;  // 默认 0.7
    private final int minChunkSize;            // 最小块大小
    private final int maxChunkSize;            // 最大块大小

    @Override
    public List<Chunk> chunk(Document document) {
        // 1. 句子分割
        List<Sentence> sentences = splitSentences(document.content());

        // 2. 计算相邻句子相似度
        List<Double> similarities = new ArrayList<>();
        for (int i = 0; i < sentences.size() - 1; i++) {
            Embedding e1 = embeddingModel.embed(sentences.get(i).text());
            Embedding e2 = embeddingModel.embed(sentences.get(i + 1).text());
            similarities.add(cosineSimilarity(e1, e2));
        }

        // 3. 根据相似度分割
        List<Chunk> chunks = new ArrayList<>();
        StringBuilder currentChunk = new StringBuilder();

        for (int i = 0; i < sentences.size(); i++) {
            currentChunk.append(sentences.get(i).text()).append(" ");

            // 相似度低于阈值，分割点
            if (i < similarities.size() && similarities.get(i) < similarityThreshold) {
                if (currentChunk.length() >= minChunkSize) {
                    chunks.add(new Chunk(currentChunk.toString().trim()));
                    currentChunk = new StringBuilder();
                }
            }

            // 超过最大大小，强制分割
            if (currentChunk.length() >= maxChunkSize) {
                chunks.add(new Chunk(currentChunk.toString().trim()));
                currentChunk = new StringBuilder();
            }
        }

        // 添加最后一块
        if (currentChunk.length() > 0) {
            chunks.add(new Chunk(currentChunk.toString().trim()));
        }

        return chunks;
    }

    private double cosineSimilarity(Embedding e1, Embedding e2) {
        double dotProduct = 0, norm1 = 0, norm2 = 0;
        for (int i = 0; i < e1.vector().length; i++) {
            dotProduct += e1.vector()[i] * e2.vector()[i];
            norm1 += e1.vector()[i] * e1.vector()[i];
            norm2 += e2.vector()[i] * e2.vector()[i];
        }
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
```

**配置**：

```yaml
rag:
  chunking:
    type: semantic
    similarity-threshold: 0.7
    min-chunk-size: 200
    max-chunk-size: 1000
```

---

### 3. Small to Big Retrieval（小到大检索）

**原理**：索引小块，检索时返回包含小块的大块上下文

**数据结构**：

```java
public class HierarchicalChunk {
    private String smallChunk;      // 用于检索的小块
    private String bigChunk;        // 返回的大块上下文
    private String parentDocId;     // 父文档 ID
    private int startIndex;         // 在父文档中的位置
}
```

**实现**：

```java
public class SmallToBigRetriever implements Retriever {
    private final EmbeddingStore store;          // 存储小块
    private final DocumentStore documentStore;   // 存储原文
    private final int smallChunkSize;            // 小块大小（如 200 字符）
    private final int bigChunkSize;              // 大块大小（如 1000 字符）
    private final int topK;

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 检索小块
        Embedding queryEmbedding = embeddingModel.embed(query);
        List<EmbeddingMatch> smallMatches = store.findRelevant(queryEmbedding, k);

        // 2. 扩展为大块
        return smallMatches.stream()
            .map(match -> {
                HierarchicalChunk chunk = (HierarchicalChunk) match.embedded();
                // 返回大块上下文
                return new Document(chunk.bigChunk(), chunk.metadata());
            })
            .collect(Collectors.toList());
    }

    // 索引时处理
    public void index(Document document) {
        List<HierarchicalChunk> chunks = createHierarchicalChunks(document);
        for (HierarchicalChunk chunk : chunks) {
            Embedding embedding = embeddingModel.embed(chunk.smallChunk());
            store.add(embedding, chunk);
        }
    }

    private List<HierarchicalChunk> createHierarchicalChunks(Document doc) {
        List<HierarchicalChunk> chunks = new ArrayList<>();
        String content = doc.content();

        // 滑动窗口创建小块
        for (int i = 0; i < content.length(); i += smallChunkSize / 2) {
            int smallEnd = Math.min(i + smallChunkSize, content.length());
            int bigStart = Math.max(0, i - (bigChunkSize - smallChunkSize) / 2);
            int bigEnd = Math.min(bigStart + bigChunkSize, content.length());

            chunks.add(new HierarchicalChunk(
                content.substring(i, smallEnd),      // 小块
                content.substring(bigStart, bigEnd), // 大块
                doc.id(),
                i
            ));
        }

        return chunks;
    }
}
```

---

### 4. 上下文增强检索

**原理**：检索目标块后，自动添加前后文块

**实现**：

```java
public class ContextEnhancedRetriever implements Retriever {
    private final Retriever baseRetriever;
    private final ChunkStore chunkStore;      // 按顺序存储块
    private final int beforeContext;          // 前文块数
    private final int afterContext;           // 后文块数

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 基础检索
        List<Document> baseResults = baseRetriever.retrieve(query, k);

        // 2. 扩展上下文
        return baseResults.stream()
            .flatMap(doc -> {
                List<Document> expanded = new ArrayList<>();

                // 添加前文
                for (int i = 1; i <= beforeContext; i++) {
                    chunkStore.getPrevious(doc.chunkId(), i)
                        .ifPresent(expanded::add);
                }

                // 添加当前块
                expanded.add(doc);

                // 添加后文
                for (int i = 1; i <= afterContext; i++) {
                    chunkStore.getNext(doc.chunkId(), i)
                        .ifPresent(expanded::add);
                }

                return expanded.stream();
            })
            .distinct()
            .collect(Collectors.toList());
    }
}
```

---

### 5. Chunk 标题增强

**原理**：为每个块生成标题，检索时包含标题信息

**实现**：

```java
public class TitleEnhancedChunker implements Chunker {
    private final ChatLanguageModel llm;

    @Override
    public List<Chunk> chunk(Document document) {
        List<Chunk> baseChunks = baseChunker.chunk(document);

        return baseChunks.stream()
            .map(chunk -> {
                // 为每个块生成标题
                String title = llm.generate("""
                    为以下文本生成一个简短的标题（不超过10个字）：
                    {{text}}
                    """.replace("{{text}}", chunk.text()));

                // 增强块内容
                String enhancedText = "【" + title + "】\n" + chunk.text();

                return new Chunk(enhancedText, chunk.metadata()
                    .with("title", title));
            })
            .collect(Collectors.toList());
    }
}
```

---

### 6. 查询转换

**原理**：将用户查询转换为更利于检索的形式

**实现**：

```java
public class QueryTransformer {
    private final ChatLanguageModel llm;

    // 多查询扩展
    public List<String> multiQuery(String original) {
        String prompt = """
            用户问题：{{question}}
            
            请生成3个语义相同但表述不同的问题，用于提高检索召回率。
            每行一个问题，不要编号。
            """;

        String response = llm.generate(
            PromptTemplate.from(prompt).with("question", original).render()
        );

        List<String> queries = new ArrayList<>();
        queries.add(original);
        queries.addAll(Arrays.asList(response.split("\n")));
        return queries;
    }

    // 查询改写
    public String rewrite(String original, List<Message> history) {
        String prompt = """
            对话历史：
            {{history}}
            
            用户最新问题：{{question}}
            
            请将问题改写为独立的、包含完整上下文的问题。
            """;

        return llm.generate(
            PromptTemplate.from(prompt)
                .with("history", formatHistory(history))
                .with("question", original)
                .render()
        );
    }

    // 查询分解
    public List<String> decompose(String complexQuery) {
        String prompt = """
            复杂问题：{{question}}
            
            请将这个复杂问题分解为多个简单的子问题，每个子问题独立可检索。
            每行一个子问题。
            """;

        String response = llm.generate(
            PromptTemplate.from(prompt).with("question", complexQuery).render()
        );

        return Arrays.asList(response.split("\n"));
    }
}
```

---

### 7. 重排序

**原理**：使用 Cross-Encoder 对检索结果进行精确重排

**实现**：

```java
public class Reranker {
    private final CrossEncoderModel crossEncoder;  // 如 BGE-Reranker
    private final int topK;

    public List<ScoredDocument> rerank(String query, List<Document> documents, int k) {
        // 1. 计算精确相关性分数
        List<ScoredDocument> scored = documents.stream()
            .map(doc -> {
                double score = crossEncoder.score(query, doc.content());
                return new ScoredDocument(doc, score);
            })
            .collect(Collectors.toList());

        // 2. 按分数排序
        scored.sort(Comparator.comparingDouble(ScoredDocument::score).reversed());

        // 3. 返回 Top-K
        return scored.stream()
            .limit(k)
            .collect(Collectors.toList());
    }
}

// 带重排序的检索器
public class RerankingRetriever implements Retriever {
    private final Retriever baseRetriever;
    private final Reranker reranker;
    private final int retrieveK;  // 初始检索数量
    private final int finalK;     // 最终返回数量

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 过量检索
        List<Document> candidates = baseRetriever.retrieve(query, retrieveK);

        // 2. 重排序
        List<ScoredDocument> reranked = reranker.rerank(query, candidates, finalK);

        return reranked.stream()
            .map(ScoredDocument::document)
            .collect(Collectors.toList());
    }
}
```

---

### 8. 连续片段检索

**原理**：检索连续的文本片段，而非分散的块

**实现**：

```java
public class ConsecutiveRetriever implements Retriever {
    private final EmbeddingStore store;
    private final ChunkIndex chunkIndex;  // 块顺序索引
    private final int maxConsecutive;     // 最大连续块数

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 初始检索
        List<EmbeddingMatch> matches = store.findRelevant(
            embeddingModel.embed(query), k * 2
        );

        // 2. 合并连续块
        List<Document> merged = new ArrayList<>();
        List<Integer> matchedIndices = matches.stream()
            .map(m -> ((IndexedChunk) m.embedded()).index())
            .sorted()
            .collect(Collectors.toList());

        // 找连续区间
        List<Range> ranges = findConsecutiveRanges(matchedIndices);

        for (Range range : ranges) {
            StringBuilder sb = new StringBuilder();
            for (int i = range.start(); i <= range.end(); i++) {
                sb.append(chunkIndex.get(i).text()).append("\n");
            }
            merged.add(new Document(sb.toString()));
        }

        return merged;
    }

    private List<Range> findConsecutiveRanges(List<Integer> indices) {
        List<Range> ranges = new ArrayList<>();
        int start = indices.get(0);
        int prev = start;

        for (int i = 1; i < indices.size(); i++) {
            int curr = indices.get(i);
            if (curr - prev > 1 || curr - start >= maxConsecutive) {
                ranges.add(new Range(start, prev));
                start = curr;
            }
            prev = curr;
        }
        ranges.add(new Range(start, prev));

        return ranges;
    }
}
```

---

### 9. 文档增强

**原理**：为文档添加额外信息（摘要、关键词、问答对）提升检索效果

**实现**：

```java
public class DocumentEnhancer {
    private final ChatLanguageModel llm;

    public Document enhance(Document document) {
        // 1. 生成摘要
        String summary = llm.generate("总结以下文档（100字以内）：\n" + document.content());

        // 2. 提取关键词
        String keywords = llm.generate("""
            从以下文档中提取5-10个关键词，用逗号分隔：
            {{content}}
            """.replace("{{content}}", document.content()));

        // 3. 生成问答对
        String qaPairs = llm.generate("""
            基于以下文档生成3个可能的问答对：
            格式：Q: 问题
                  A: 答案
            
            文档：{{content}}
            """.replace("{{content}}", document.content()));

        // 4. 构建增强内容
        String enhancedContent = """
            [摘要] {{summary}}
            
            [关键词] {{keywords}}
            
            [原文] {{content}}
            
            [相关问答]
            {{qaPairs}}
            """;

        return new Document(
            PromptTemplate.from(enhancedContent)
                .with("summary", summary)
                .with("keywords", keywords)
                .with("content", document.content())
                .with("qaPairs", qaPairs)
                .render(),
            document.metadata()
                .with("summary", summary)
                .with("keywords", keywords)
        );
    }
}
```

---

## 二、高级 RAG（jagent4j-rag-advanced 模块）

### 10. 上下文压缩

**原理**：压缩检索到的上下文，去除无关信息

**实现**：

```java
public class ContextCompressor {
    private final ChatLanguageModel llm;

    public String compress(String query, String context, int maxTokens) {
        String prompt = """
            用户问题：{{query}}
            
            以下是从知识库检索到的内容：
            {{context}}
            
            请提取与问题直接相关的内容，去除无关信息。
            保持原文表述，不要改写。
            输出不超过{{maxTokens}}个token。
            """;

        return llm.generate(
            PromptTemplate.from(prompt)
                .with("query", query)
                .with("context", context)
                .with("maxTokens", String.valueOf(maxTokens))
                .render()
        );
    }
}

public class CompressedRetriever implements Retriever {
    private final Retriever baseRetriever;
    private final ContextCompressor compressor;

    @Override
    public List<Document> retrieve(String query, int k) {
        List<Document> docs = baseRetriever.retrieve(query, k);

        String combinedContext = docs.stream()
            .map(Document::content)
            .collect(Collectors.joining("\n\n"));

        String compressed = compressor.compress(query, combinedContext, maxTokens);

        return List.of(new Document(compressed));
    }
}
```

---

### 11. 用户反馈循环优化

**原理**：根据用户反馈持续优化检索和生成

**实现**：

```java
public class FeedbackOptimizedRag {
    private final RagEngine baseRag;
    private final FeedbackStore feedbackStore;
    private final ChatLanguageModel llm;

    public String query(String question) {
        // 1. 检查历史反馈
        List<Feedback> feedbacks = feedbackStore.getSimilarFeedbacks(question);

        // 2. 根据反馈调整检索
        RetrievalConfig config = adjustConfig(feedbacks);

        // 3. 执行 RAG
        String answer = baseRag.query(question, config);

        return answer;
    }

    public void recordFeedback(String question, String answer, Feedback feedback) {
        feedbackStore.save(new FeedbackRecord(question, answer, feedback));

        // 如果是负反馈，分析原因
        if (feedback.isNegative()) {
            String analysis = llm.generate("""
                问题：{{question}}
                回答：{{answer}}
                用户反馈：{{feedback}}
                
                分析检索失败的原因，并给出改进建议。
                """);

            // 更新检索策略
            updateStrategy(analysis);
        }
    }

    private RetrievalConfig adjustConfig(List<Feedback> feedbacks) {
        RetrievalConfig config = defaultConfig();

        for (Feedback f : feedbacks) {
            if (f.type() == FeedbackType.TOO_FEW_RESULTS) {
                config = config.withTopK(config.topK() * 2);
            }
            if (f.type() == FeedbackType.IRRELEVANT) {
                config = config.withRerankEnabled(true);
            }
        }

        return config;
    }
}
```

---

### 12. 自我检索增强（CFRAG - Corrective Feedback RAG）

**原理**：自我评估检索结果，必要时纠正和补充

**实现**：

```java
public class CorrectiveFeedbackRag {
    private final Retriever retriever;
    private final ChatLanguageModel llm;
    private final WebSearchTool webSearch;
    private final int maxIterations;

    public String query(String question) {
        List<Document> docs = retriever.retrieve(question, 5);
        String answer = null;

        for (int i = 0; i < maxIterations; i++) {
            // 1. 生成答案
            answer = generateAnswer(question, docs);

            // 2. 自我评估
            Evaluation eval = selfEvaluate(question, docs, answer);

            if (eval.isSatisfactory()) {
                return answer;
            }

            // 3. 根据评估结果纠正
            if (eval.needsMoreContext()) {
                // 扩展检索
                docs.addAll(retriever.retrieve(eval.suggestedQuery(), 3));
            }

            if (eval.needsExternalKnowledge()) {
                // 网络搜索补充
                docs.addAll(webSearch.search(question, 3));
            }

            if (eval.hasHallucination()) {
                // 移除幻觉内容，重新生成
                docs = filterUnreliable(docs, eval.unreliableParts());
            }
        }

        return answer;
    }

    private Evaluation selfEvaluate(String question, List<Document> docs, String answer) {
        String prompt = """
            问题：{{question}}
            
            检索到的文档：
            {{docs}}
            
            生成的答案：
            {{answer}}
            
            请评估：
            1. 答案是否充分回答了问题？
            2. 是否需要更多上下文？
            3. 是否需要外部知识（检索文档未覆盖）？
            4. 答案是否包含可能的幻觉？
            
            以JSON格式返回评估结果。
            """;

        String eval = llm.generate(
            PromptTemplate.from(prompt)
                .with("question", question)
                .with("docs", formatDocs(docs))
                .with("answer", answer)
                .render()
        );

        return parseEvaluation(eval);
    }
}
```

---

### 13. 知识图谱 RAG

**原理**：结合知识图谱进行结构化检索和推理

**实现**：

```java
public class KnowledgeGraphRag {
    private final GraphStore graphStore;      // 图数据库（Neo4j）
    private final EmbeddingStore vectorStore; // 向量存储
    private final ChatLanguageModel llm;
    private final EntityExtractor extractor;

    public String query(String question) {
        // 1. 实体抽取
        List<Entity> entities = extractor.extract(question);

        // 2. 图谱检索
        List<Triple> triples = graphStore.queryByEntities(entities, 2);  // 2跳

        // 3. 路径推理
        List<Path> paths = findReasoningPaths(entities, triples);

        // 4. 向量检索补充
        List<Document> vectorDocs = vectorStore.findRelevant(
            embeddingModel.embed(question), 3
        );

        // 5. 组合生成
        String graphContext = formatGraphContext(triples, paths);
        String vectorContext = formatVectorContext(vectorDocs);

        return llm.generate("""
            问题：{{question}}
            
            知识图谱信息：
            {{graphContext}}
            
            相关文档：
            {{vectorContext}}
            
            请综合以上信息回答问题。
            """);
    }

    private List<Path> findReasoningPaths(List<Entity> entities, List<Triple> triples) {
        // 在图谱中查找实体间的推理路径
        List<Path> paths = new ArrayList<>();

        for (int i = 0; i < entities.size() - 1; i++) {
            for (int j = i + 1; j < entities.size(); j++) {
                paths.addAll(graphStore.findPath(
                    entities.get(i),
                    entities.get(j),
                    maxPathLength
                ));
            }
        }

        return paths;
    }
}
```

---

### 14. 层次化索引

**原理**：构建多层级索引（摘要层 → 详情层），先粗后精检索

**实现**：

```java
public class HierarchicalIndex {
    private final EmbeddingStore summaryIndex;  // 摘要层
    private final EmbeddingStore detailIndex;   // 详情层
    private final ChatLanguageModel llm;

    // 索引构建
    public void buildIndex(List<Document> documents) {
        for (Document doc : documents) {
            // 1. 生成摘要
            String summary = llm.generate("总结以下文档：\n" + doc.content());

            // 2. 分块
            List<Chunk> chunks = chunker.chunk(doc);

            // 3. 存储摘要层
            String summaryId = UUID.randomUUID().toString();
            summaryIndex.add(
                embeddingModel.embed(summary),
                new SummaryDocument(summaryId, summary, doc.id())
            );

            // 4. 存储详情层（关联摘要）
            for (Chunk chunk : chunks) {
                detailIndex.add(
                    embeddingModel.embed(chunk.text()),
                    new DetailDocument(chunk.id(), chunk.text(), summaryId)
                );
            }
        }
    }

    // 检索
    public List<Document> retrieve(String query, int k) {
        // 1. 检索摘要层
        List<EmbeddingMatch> summaryMatches = summaryIndex.findRelevant(
            embeddingModel.embed(query), k
        );

        // 2. 检索详情层
        List<Document> results = new ArrayList<>();

        for (EmbeddingMatch summaryMatch : summaryMatches) {
            SummaryDocument summary = (SummaryDocument) summaryMatch.embedded();

            // 在关联的详情中检索
            List<EmbeddingMatch> detailMatches = detailIndex.findRelevant(
                embeddingModel.embed(query),
                k,
                filter -> filter.byParentId(summary.id())
            );

            for (EmbeddingMatch detailMatch : detailMatches) {
                DetailDocument detail = (DetailDocument) detailMatch.embedded();
                results.add(new Document(
                    detail.text(),
                    metadata()
                        .with("summary", summary.text())
                        .with("score", summaryMatch.score() * detailMatch.score())
                ));
            }
        }

        return results;
    }
}
```

---

### 15. 假设性文档检索（HyDE）

**原理**：生成假设性答案文档，用假设文档的嵌入检索

**实现**：

```java
public class HyDERetriever implements Retriever {
    private final ChatLanguageModel llm;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore store;

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 生成假设性文档
        String hypotheticalDoc = llm.generate("""
            问题：{{question}}
            
            请生成一个假设性的、可能包含答案的文档。
            不要说"我不知道"，而是基于问题推测可能的答案内容。
            
            格式：直接输出文档内容，不要解释。
            """);

        // 2. 用假设文档的嵌入检索
        Embedding hydeEmbedding = embeddingModel.embed(hypotheticalDoc);
        List<EmbeddingMatch> matches = store.findRelevant(hydeEmbedding, k);

        return matches.stream()
            .map(m -> new Document(m.embedded().text(), m.metadata()))
            .collect(Collectors.toList());
    }
}
```

---

### 16. 融合检索（Fusion Retrieval）

**原理**：多查询并行检索，RRF 算法合并结果

**实现**：

```java
public class FusionRetriever implements Retriever {
    private final Retriever baseRetriever;
    private final QueryExpander queryExpander;
    private final int numQueries;
    private final int rrfK = 60;  // RRF 参数

    @Override
    public List<Document> retrieve(String query, int k) {
        // 1. 查询扩展
        List<String> queries = queryExpander.expand(query, numQueries);

        // 2. 并行检索
        List<List<ScoredDocument>> allResults = queries.parallelStream()
            .map(q -> {
                List<Document> docs = baseRetriever.retrieve(q, k * 2);
                return docs.stream()
                    .map(d -> new ScoredDocument(d, 0.0))
                    .collect(Collectors.toList());
            })
            .collect(Collectors.toList());

        // 3. RRF 合并
        return rrfMerge(allResults, k);
    }

    private List<Document> rrfMerge(List<List<ScoredDocument>> allResults, int k) {
        // Reciprocal Rank Fusion
        Map<Document, Double> scores = new HashMap<>();

        for (List<ScoredDocument> results : allResults) {
            for (int rank = 0; rank < results.size(); rank++) {
                Document doc = results.get(rank).document();
                double rrfScore = 1.0 / (rrfK + rank + 1);
                scores.merge(doc, rrfScore, Double::sum);
            }
        }

        return scores.entrySet().stream()
            .sorted(Map.Entry.<Document, Double>comparingByValue().reversed())
            .limit(k)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}

public interface QueryExpander {
    List<String> expand(String query, int num);
}

public class MultiQueryExpander implements QueryExpander {
    private final ChatLanguageModel llm;

    public List<String> expand(String query, int num) {
        String prompt = """
            原问题：{{query}}
            
            请生成{{num}}个语义相同但表述不同的问题。
            每行一个问题。
            """;

        String response = llm.generate(
            PromptTemplate.from(prompt)
                .with("query", query)
                .with("num", String.valueOf(num))
                .render()
        );

        List<String> queries = new ArrayList<>();
        queries.add(query);  // 包含原查询
        queries.addAll(Arrays.asList(response.split("\n")));
        return queries;
    }
}
```

---

### 17. 纠错相关查询（CRG - Corrective Retrieval Generation）

**原理**：评估检索质量，必要时从外部源纠正

**实现**：

```java
public class CorrectiveRetrievalRag {
    private final Retriever retriever;
    private final WebSearchTool webSearch;
    private final ChatLanguageModel llm;
    private final double relevanceThreshold = 0.5;

    public String query(String question) {
        // 1. 初始检索
        List<Document> docs = retriever.retrieve(question, 5);

        // 2. 相关性评估
        List<ScoredDocument> scoredDocs = evaluateRelevance(question, docs);

        // 3. 判断是否需要纠正
        double avgRelevance = scoredDocs.stream()
            .mapToDouble(ScoredDocument::score)
            .average()
            .orElse(0.0);

        if (avgRelevance < relevanceThreshold) {
            // 4. 外部搜索纠正
            List<Document> webDocs = webSearch.search(question, 3);

            // 5. 合并结果
            docs = mergeResults(docs, webDocs);
        }

        // 6. 生成答案
        return generateAnswer(question, docs);
    }

    private List<ScoredDocument> evaluateRelevance(String query, List<Document> docs) {
        return docs.stream()
            .map(doc -> {
                String prompt = """
                    问题：{{query}}
                    文档：{{doc}}
                    
                    评估文档与问题的相关性，返回0-1的分数：
                    - 1.0: 完全相关，直接包含答案
                    - 0.5: 部分相关，包含相关信息
                    - 0.0: 不相关
                    
                    只返回分数，不要解释。
                    """;

                String score = llm.generate(
                    PromptTemplate.from(prompt)
                        .with("query", query)
                        .with("doc", doc.content().substring(0, Math.min(500, doc.content().length())))
                        .render()
                );

                return new ScoredDocument(doc, Double.parseDouble(score.trim()));
            })
            .collect(Collectors.toList());
    }

    private List<Document> mergeResults(List<Document> localDocs, List<Document> webDocs) {
        List<Document> merged = new ArrayList<>();

        // 优先使用本地文档
        merged.addAll(localDocs);

        // 补充网络文档
        for (Document webDoc : webDocs) {
            // 检查是否与本地文档重复
            boolean isDuplicate = localDocs.stream()
                .anyMatch(local -> similarity(local.content(), webDoc.content()) > 0.9);

            if (!isDuplicate) {
                merged.add(webDoc);
            }
        }

        return merged;
    }
}
```

---

## 三、RAG 技术选择指南

| 场景 | 推荐技术 | 原因 |
|------|---------|------|
| 简单问答 | Simple RAG | 够用，性能好 |
| 长文档处理 | Semantic Chunking | 保持语义完整性 |
| 精确检索 | Small to Big + Reranking | 高召回 + 高精度 |
| 复杂问题 | Query Transform + Fusion | 多角度检索 |
| 知识推理 | Knowledge Graph RAG | 结构化推理 |
| 高可靠性 | CFRAG + CRG | 自我纠正 |
| 实时更新 | Feedback Loop | 持续优化 |

---

## 四、性能优化建议

1. **向量维度**：使用 768 或 1536 维，平衡精度和存储
2. **分块大小**：200-500 字符为宜，配合 overlap
3. **Top-K**：初始检索 10-20，重排后取 3-5
4. **缓存**：对高频查询结果缓存
5. **异步**：多查询并行检索
6. **批处理**：向量化批量处理提升吞吐
