package dev.jagent4j.core.tool;

/**
 * 工具规范定义。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record ToolSpecification(
        String name,
        String description,
        ToolParameters parameters
) {

    /**
     * 创建工具规范构建器。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 构建器。
     */
    public static class Builder {
        private String name;
        private String description;
        private ToolParameters parameters;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder parameters(ToolParameters parameters) {
            this.parameters = parameters;
            return this;
        }

        public ToolSpecification build() {
            return new ToolSpecification(name, description, parameters);
        }
    }
}
