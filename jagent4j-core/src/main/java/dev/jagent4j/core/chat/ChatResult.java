package dev.jagent4j.core.chat;

import dev.jagent4j.core.message.Message;
import dev.jagent4j.core.tool.ToolExecutionRequest;

import java.util.List;
import java.util.Optional;

/**
 * 聊天模型生成结果。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public class ChatResult {

    private final String content;
    private final List<Message> messages;
    private final List<ToolExecutionRequest> toolExecutionRequests;
    private final TokenUsage tokenUsage;

    public ChatResult(String content, List<Message> messages,
                      List<ToolExecutionRequest> toolExecutionRequests,
                      TokenUsage tokenUsage) {
        this.content = content;
        this.messages = messages;
        this.toolExecutionRequests = toolExecutionRequests;
        this.tokenUsage = tokenUsage;
    }

    /**
     * 获取生成的文本内容。
     */
    public String content() {
        return content;
    }

    /**
     * 获取完整的消息列表。
     */
    public List<Message> messages() {
        return messages;
    }

    /**
     * 获取工具执行请求（如果有）。
     */
    public Optional<List<ToolExecutionRequest>> toolExecutionRequests() {
        return Optional.ofNullable(toolExecutionRequests);
    }

    /**
     * 判断是否需要工具调用。
     */
    public boolean hasToolCalls() {
        return toolExecutionRequests != null && !toolExecutionRequests.isEmpty();
    }

    /**
     * 获取 Token 使用情况。
     */
    public Optional<TokenUsage> tokenUsage() {
        return Optional.ofNullable(tokenUsage);
    }

    /**
     * 创建简单的文本结果。
     */
    public static ChatResult of(String content) {
        return new ChatResult(content, null, null, null);
    }
}
