package dev.jagent4j.core.chat;

/**
 * Token 使用情况。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record TokenUsage(
        int inputTokenCount,
        int outputTokenCount,
        int totalTokenCount
) {
    /**
     * 创建 Token 使用情况。
     */
    public static TokenUsage of(int input, int output) {
        return new TokenUsage(input, output, input + output);
    }
}
