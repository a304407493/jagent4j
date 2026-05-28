# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Project initialization with multi-module Gradle structure
- Core module with Chat and Prompt abstractions
- Memory module with conversation memory implementations
- Tools module with tool framework
- RAG module with 10 basic RAG techniques
- Advanced RAG module with 7 advanced techniques
- Agent module with single agent framework
- Workflow module based on LangGraph4j
- Multi-agent module for agent collaboration
- Spring Boot Starter for easy integration

### Changed
- N/A

### Deprecated
- N/A

### Removed
- N/A

### Fixed
- N/A

### Security
- N/A

## [0.1.0] - 2025-XX-XX

### Added
- `jagent4j-core` module
  - `ChatLanguageModel` unified interface
  - OpenAI, Anthropic, Gemini adapters
  - `PromptTemplate` template engine
  - `Message` abstraction (System, User, Assistant)
  - SPI extension mechanism

- `jagent4j-memory` module
  - `Memory` interface
  - `ConversationBufferMemory`
  - `ConversationSummaryMemory`
  - `VectorMemory`
  - Redis and PostgreSQL storage backends

- `jagent4j-tools` module
  - `Tool` interface
  - `ToolRegistry` and `ToolExecutor`
  - `ToolSandbox` for safe execution
  - Built-in tools: WebSearch, Calculator, FileSystem

## [0.2.0] - 2025-XX-XX

### Added
- `jagent4j-rag` module
  - Simple RAG
  - Semantic Chunking
  - Small to Big Retrieval
  - Context Enhanced Retrieval
  - Chunk Title Enhancement
  - Document Enhancement
  - Query Transformation
  - Reranking
  - Consecutive Retrieval

- `jagent4j-rag-advanced` module
  - Context Compression
  - Feedback Loop Optimization
  - CFRAG (Corrective Feedback RAG)
  - Knowledge Graph RAG
  - Hierarchical Index
  - HyDE (Hypothetical Document Embedding)
  - Fusion Retrieval
  - CRG (Corrective Retrieval Generation)

- Vector store integrations
  - Milvus
  - Pinecone
  - PGVector
  - Chroma

## [0.3.0] - 2025-XX-XX

### Added
- `jagent4j-agent` module
  - `Agent` core class
  - `Planner` (ReAct, CoT)
  - `Executor`
  - `Reflector`
  - Tool calling mechanism

## [0.4.0] - 2025-XX-XX

### Added
- `jagent4j-workflow` module
  - `StateGraph` state machine
  - `Node` and `Edge` abstractions
  - `Checkpoint` persistence
  - Human-in-the-loop support
  - Loop and iteration

- `jagent4j-multi-agent` module
  - `AgentTeam`
  - `Coordinator` (Router, Decompose)
  - `Aggregator` (Voting, LLM)
  - Parallel execution

## [0.5.0] - 2025-XX-XX

### Added
- `jagent4j-spring-boot-starter`
  - Auto-configuration
  - Properties binding
  - Actuator endpoints

## [1.0.0] - 2025-XX-XX

### Added
- Complete documentation
- Example applications
- Performance benchmarks
- Full test coverage

---

[Unreleased]: https://github.com/your-username/jagent4j/compare/v0.5.0...HEAD
[0.1.0]: https://github.com/your-username/jagent4j/releases/tag/v0.1.0
[0.2.0]: https://github.com/your-username/jagent4j/releases/tag/v0.2.0
[0.3.0]: https://github.com/your-username/jagent4j/releases/tag/v0.3.0
[0.4.0]: https://github.com/your-username/jagent4j/releases/tag/v0.4.0
[0.5.0]: https://github.com/your-username/jagent4j/releases/tag/v0.5.0
[1.0.0]: https://github.com/your-username/jagent4j/releases/tag/v1.0.0
