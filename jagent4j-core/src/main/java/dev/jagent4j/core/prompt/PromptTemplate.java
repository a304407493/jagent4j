package dev.jagent4j.core.prompt;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 提示词模板引擎。
 *
 * <p>支持 {{variable}} 格式的变量替换。
 *
 * @author JAgent4J Team
 * @since 0.1.0
 */
public class PromptTemplate {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    private final String template;
    private final Map<String, Object> variables;

    private PromptTemplate(String template) {
        this.template = template;
        this.variables = new HashMap<>();
    }

    /**
     * 从模板字符串创建模板。
     *
     * @param template 模板字符串
     * @return PromptTemplate 实例
     */
    public static PromptTemplate from(String template) {
        return new PromptTemplate(template);
    }

    /**
     * 设置单个变量。
     *
     * @param key 变量名
     * @param value 变量值
     * @return this
     */
    public PromptTemplate with(String key, Object value) {
        variables.put(key, value);
        return this;
    }

    /**
     * 批量设置变量。
     *
     * @param vars 变量映射
     * @return this
     */
    public PromptTemplate withAll(Map<String, Object> vars) {
        variables.putAll(vars);
        return this;
    }

    /**
     * 渲染模板，替换所有变量。
     *
     * @return 渲染后的字符串
     * @throws IllegalArgumentException 如果有未设置的变量
     */
    public String render() {
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String varName = matcher.group(1);
            Object value = variables.get(varName);
            if (value == null) {
                throw new IllegalArgumentException("未设置的变量: " + varName);
            }
            matcher.appendReplacement(result, value.toString());
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 渲染模板，未设置的变量保留原样。
     *
     * @return 渲染后的字符串
     */
    public String renderPartial() {
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String varName = matcher.group(1);
            Object value = variables.get(varName);
            String replacement = value != null ? value.toString() : "{{" + varName + "}}";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 获取模板中的所有变量名。
     *
     * @return 变量名集合
     */
    public java.util.Set<String> getVariableNames() {
        java.util.Set<String> names = new java.util.HashSet<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return names;
    }

    /**
     * 获取原始模板。
     */
    public String template() {
        return template;
    }

    @Override
    public String toString() {
        return "PromptTemplate{" + template + "}";
    }
}
