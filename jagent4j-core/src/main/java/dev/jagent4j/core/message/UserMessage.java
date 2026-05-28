package dev.jagent4j.core.message;

/**
 * 用户消息。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record UserMessage(String content) implements Message {

    @Override
    public MessageType type() {
        return MessageType.USER;
    }

    @Override
    public String toString() {
        return "UserMessage{" + content + "}";
    }
}
