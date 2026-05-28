package dev.jagent4j.core.tool;

import java.util.Map;

/**
 * 工具参数定义。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public record ToolParameters(
        String type,
        Map<String, ParameterProperty> properties,
        java.util.List<String> required
) {

    /**
     * 参数属性。
     */
    public record ParameterProperty(
            String type,
            String description,
            java.util.List<String> enumValues
    ) {}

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
        private String type = "object";
        private Map<String, ParameterProperty> properties = new java.util.HashMap<>();
        private java.util.List<String> required = new java.util.ArrayList<>();

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder addProperty(String name, String type, String description) {
            properties.put(name, new ParameterProperty(type, description, null));
            return this;
        }

        public Builder addRequired(String name) {
            required.add(name);
            return this;
        }

        public ToolParameters build() {
            return new ToolParameters(type, properties, required);
        }
    }
}
