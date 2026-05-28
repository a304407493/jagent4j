package dev.jagent4j.core.message;

/**
 * 消息抽象。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public interface Message {

    /**
     * 获取消息类型。
     */
    MessageType type();

    /**
     * 获取消息内容。
     */
    String content();

    /**
     * 创建系统消息。
     */
    static Message system(String content) {
        return new SystemMessage(content);
    }

    /**
     * 创建用户消息。
     */
    static Message user(String content) {
        return new UserMessage(content);
    }

    /**
     * 创建助手消息。
     */
    static Message assistant(String content) {
        return new AssistantMessage(content);
    }
}
