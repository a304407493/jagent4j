package dev.jagent4j.core.message;

/**
 * 系统消息。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record SystemMessage(String content) implements Message {

    @Override
    public MessageType type() {
        return MessageType.SYSTEM;
    }

    @Override
    public String toString() {
        return "SystemMessage{" + content + "}";
    }
}
