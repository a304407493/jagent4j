# JAgent4J 贡献指南

感谢你对 JAgent4J 的关注！本文档将帮助你参与项目开发。

## 开发环境设置

### 前置要求

- JDK 17 或更高版本
- Gradle 8.x（项目包含 Gradle Wrapper）
- Git
- IDE（推荐 IntelliJ IDEA）

### 克隆项目

```bash
git clone https://github.com/your-username/jagent4j.git
cd jagent4j
```

### 构建项目

```bash
# 使用 Gradle
./gradlew build

# 或使用 Maven
mvn clean install
```

## 项目结构

```
jagent4j/
├── jagent4j-core/              # 核心模块
├── jagent4j-memory/            # 记忆系统
├── jagent4j-tools/             # 工具系统
├── jagent4j-rag/               # RAG 基础
├── jagent4j-rag-advanced/      # 高级 RAG
├── jagent4j-agent/             # Agent 框架
├── jagent4j-workflow/          # 工作流
├── jagent4j-multi-agent/       # 多 Agent
├── jagent4j-spring-boot-starter/
└── jagent4j-examples/          # 示例
```

## 代码规范

### Java 代码风格

- 使用 4 空格缩进
- 最大行宽 120 字符
- 遵循 Google Java Style Guide

### 命名约定

- 类名：PascalCase（如 `ChatLanguageModel`）
- 方法名：camelCase（如 `generateAnswer`）
- 常量：UPPER_SNAKE_CASE（如 `MAX_RETRY_COUNT`）
- 包名：全小写（如 `dev.jagent4j.core.chat`）

### 注释规范

```java
/**
 * 统一的聊天模型接口。
 *
 * <p>支持同步和流式生成，以及工具调用。
 *
 * @author Your Name
 * @since 0.1.0
 */
public interface ChatLanguageModel {
    /**
     * 同步生成回复。
     *
     * @param prompt 输入提示
     * @return 生成的回复
     * @throws ModelException 如果模型调用失败
     */
    String generate(String prompt);
}
```

## 提交代码

### 分支命名

- `feature/xxx` - 新功能
- `fix/xxx` - Bug 修复
- `docs/xxx` - 文档更新
- `refactor/xxx` - 代码重构

### Commit 消息格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

类型：
- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档
- `style`: 格式
- `refactor`: 重构
- `test`: 测试
- `chore`: 构建/工具

示例：
```
feat(rag): implement HyDE retrieval

Add Hypothetical Document Embedding (HyDE) retrieval
strategy that generates hypothetical answers and
uses them for vector search.

Closes #123
```

### Pull Request 流程

1. Fork 项目
2. 创建分支：`git checkout -b feature/your-feature`
3. 提交更改：`git commit -m 'feat: add some feature'`
4. 推送分支：`git push origin feature/your-feature`
5. 创建 Pull Request

### PR 检查清单

- [ ] 代码通过所有测试
- [ ] 新功能有对应测试
- [ ] 代码符合 Checkstyle 规范
- [ ] 更新了相关文档
- [ ] Commit 消息符合规范

## 测试规范

### 单元测试

```java
@DisplayName("ChatLanguageModel 测试")
class ChatLanguageModelTest {

    @Test
    @DisplayName("应该成功生成回复")
    void shouldGenerateResponse() {
        // given
        ChatLanguageModel model = new OpenAiChatModel(apiKey);

        // when
        String response = model.generate("Hello");

        // then
        assertThat(response).isNotEmpty();
    }
}
```

### 测试覆盖率

- 目标覆盖率：80%+
- 核心模块：90%+

## 文档贡献

### 文档位置

- `README.md` - 项目概览
- `docs/` - 详细文档
- Javadoc - API 文档

### 文档风格

- 使用简洁清晰的语言
- 提供代码示例
- 包含必要的图表

## 问题反馈

### 提交 Issue

1. 使用 Issue 模板
2. 提供复现步骤
3. 附上相关日志
4. 说明环境信息

### Issue 标签

- `bug` - Bug 报告
- `enhancement` - 功能请求
- `documentation` - 文档问题
- `good first issue` - 适合新手

## 许可证

本项目采用 Apache License 2.0。贡献的代码将以相同许可证发布。

## 联系方式

- GitHub Issues: 项目问题讨论
- Discussions: 一般讨论
- Email: your-email@example.com

感谢你的贡献！
