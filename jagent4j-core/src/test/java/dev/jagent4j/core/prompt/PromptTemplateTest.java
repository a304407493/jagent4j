package dev.jagent4j.core.prompt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * PromptTemplate 测试。
 */
@DisplayName("PromptTemplate 测试")
class PromptTemplateTest {

    @Test
    @DisplayName("应该成功渲染模板")
    void shouldRenderTemplate() {
        // given
        String template = "你好，{{name}}！你的年龄是{{age}}岁。";

        // when
        String result = PromptTemplate.from(template)
                .with("name", "张三")
                .with("age", 25)
                .render();

        // then
        assertThat(result).isEqualTo("你好，张三！你的年龄是25岁。");
    }

    @Test
    @DisplayName("应该支持批量设置变量")
    void shouldSupportBatchVariables() {
        // given
        String template = "{{greeting}}，{{name}}！";
        Map<String, Object> vars = Map.of("greeting", "早上好", "name", "李四");

        // when
        String result = PromptTemplate.from(template)
                .withAll(vars)
                .render();

        // then
        assertThat(result).isEqualTo("早上好，李四！");
    }

    @Test
    @DisplayName("未设置的变量应该抛出异常")
    void shouldThrowExceptionForMissingVariable() {
        // given
        String template = "你好，{{name}}！";

        // when & then
        assertThatThrownBy(() -> PromptTemplate.from(template).render())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("未设置的变量");
    }

    @Test
    @DisplayName("部分渲染应该保留未设置的变量")
    void shouldPreserveMissingVariablesInPartialRender() {
        // given
        String template = "{{a}} + {{b}} = {{c}}";

        // when
        String result = PromptTemplate.from(template)
                .with("a", 1)
                .with("b", 2)
                .renderPartial();

        // then
        assertThat(result).isEqualTo("1 + 2 = {{c}}");
    }

    @Test
    @DisplayName("应该正确提取变量名")
    void shouldExtractVariableNames() {
        // given
        String template = "{{name}} is {{age}} years old from {{city}}";

        // when
        var names = PromptTemplate.from(template).getVariableNames();

        // then
        assertThat(names).containsExactlyInAnyOrder("name", "age", "city");
    }
}
