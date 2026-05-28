package dev.jagent4j.core.message;

/**
 * 消息类型枚举。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public enum MessageType {
    /**
     * 系统消息，用于设置 AI 行为。
     */
    SYSTEM,

    /**
     * 用户消息。
     */
    USER,

    /**
     * 助手消息。
     */
    ASSISTANT,

    /**
     * 工具消息，包含工具执行结果。
     */
    TOOL
}
