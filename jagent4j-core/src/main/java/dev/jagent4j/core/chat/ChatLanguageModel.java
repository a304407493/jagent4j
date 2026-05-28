package dev.jagent4j.core.chat;

import dev.jagent4j.core.message.Message;
import dev.jagent4j.core.tool.ToolSpecification;

import java.util.List;

/**
 * 统一的聊天模型接口。
 *
 * <p>提供同步和流式生成能力，支持工具调用。
 * 所有模型提供商（OpenAI、Anthropic、Gemini 等）都实现此接口。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public interface ChatLanguageModel {

    /**
     * 同步生成回复。
     *
     * @param prompt 输入提示
     * @return 生成的回复
     */
    String generate(String prompt);

    /**
     * 基于消息列表生成回复。
     *
     * @param messages 消息列表
     * @return 生成的回复
     */
    String generate(List<Message> messages);

    /**
     * 带工具调用能力的生成。
     *
     * @param messages 消息列表
     * @param tools 可用工具列表
     * @return 包含回复和工具调用的结果
     */
    ChatResult generate(List<Message> messages, List<ToolSpecification> tools);

    /**
     * 获取模型名称。
     *
     * @return 模型名称
     */
    String modelName();

    /**
     * 获取模型提供商。
     *
     * @return 提供商名称
     */
    String provider();
}
