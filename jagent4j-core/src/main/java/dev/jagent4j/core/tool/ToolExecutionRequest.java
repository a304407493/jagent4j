package dev.jagent4j.core.tool;

/**
 * 工具执行请求。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record ToolExecutionRequest(
        String id,
        String name,
        String arguments
) {

    /**
     * 创建构建器。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 构建器。
     */
    public static class Builder {
        private String id;
        private String name;
        private String arguments;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder arguments(String arguments) {
            this.arguments = arguments;
            return this;
        }

        public ToolExecutionRequest build() {
            return new ToolExecutionRequest(id, name, arguments);
        }
    }
}
