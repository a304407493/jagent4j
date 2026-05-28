package dev.jagent4j.core.message;

/**
 * 助手消息。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record AssistantMessage(String content) implements Message {

    @Override
    public MessageType type() {
        return MessageType.ASSISTANT;
    }

    @Override
    public String toString() {
        return "AssistantMessage{" + content + "}";
    }
}
