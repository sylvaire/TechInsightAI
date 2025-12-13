package com.techinsight.ai;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Prompt 管理器
 *
 * @author TechInsight Team
 */
@Component
@Data
public class PromptManager {

    // Prompt 模板缓存
    private final Map<PromptType, PromptTemplate> templates = new HashMap<>();

    @Value("${techinsight.ai.daily-brief-prompt:}")
    private String dailyBriefPromptTemplate;

    public PromptManager() {
        initializeTemplates();
    }

    /**
     * 初始化 Prompt 模板
     */
    private void initializeTemplates() {
        // 摘要生成 Prompt
        templates.put(PromptType.SUMMARY, PromptTemplate.builder()
                .template("""
请为以下技术文章生成一个简洁的摘要（100-200字）：

{content}

要求：
1. 提炼核心观点和技术要点
2. 保持客观中立
3. 使用工程师易懂的术语
4. 突出技术价值和应用场景

摘要：
""")
                .variables(new String[]{"content"})
                .maxTokens(300)
                .temperature(0.7)
                .build());

        // 分类 Prompt
        templates.put(PromptType.CLASSIFICATION, PromptTemplate.builder()
                .template("""
请判断以下文章属于哪个技术领域：

标题：{title}

内容：{content}

请从以下分类中选择一个最准确的：
- AI (人工智能、机器学习、深度学习等)
- 自动驾驶 (自动驾驶、ADAS、无人车等)
- 嵌入式Linux (嵌入式系统、Linux内核、设备驱动等)
- 其他 (不属于以上三个领域的文章)

请直接返回分类名称，无需其他说明。
""")
                .variables(new String[]{"title", "content"})
                .maxTokens(50)
                .temperature(0.3)
                .build());

        // 关键词提取 Prompt
        templates.put(PromptType.KEYWORDS, PromptTemplate.builder()
                .template("""
请从以下技术文章中提取5-10个关键词：

标题：{title}

内容：{content}

要求：
1. 选择最能代表文章核心内容的关键词
2. 包含技术术语、框架、工具等
3. 使用英文，逗号分隔
4. 按重要性排序

关键词：
""")
                .variables(new String[]{"title", "content"})
                .maxTokens(100)
                .temperature(0.5)
                .build());

        // 技术深度评估 Prompt
        templates.put(PromptType.DEPTH, PromptTemplate.builder()
                .template("""
请评估以下技术文章的技术深度级别：

标题：{title}

内容：{content}

请从以下级别中选择一个：
- 新闻：行业动态、新闻报道、公司公告等
- 工程实践：技术教程、最佳实践、经验分享等
- 学术：论文研究、算法分析、理论探讨等

请直接返回级别名称，无需其他说明。
""")
                .variables(new String[]{"title", "content"})
                .maxTokens(50)
                .temperature(0.3)
                .build());

        // 日报 Prompt
        templates.put(PromptType.DAILY_BRIEF, PromptTemplate.builder()
                .template(dailyBriefPromptTemplate.isEmpty() ? """
请对以下今日技术动态进行综合分析，生成一份200-300字的技术日报：

{articles}

请按以下结构输出：
1. 今日热点（2-3个最重要的技术动态）
2. 领域分析（按AI、自动驾驶、嵌入式Linux分类总结）
3. 工程师建议（值得关注的技术趋势或实践）

日报：
""" : dailyBriefPromptTemplate)
                .variables(new String[]{"articles"})
                .maxTokens(800)
                .temperature(0.8)
                .build());
    }

    /**
     * 获取 Prompt 模板
     */
    public PromptTemplate getTemplate(PromptType type) {
        return templates.get(type);
    }

    /**
     * 渲染 Prompt
     */
    public String renderPrompt(PromptType type, Map<String, String> variables) {
        PromptTemplate template = getTemplate(type);
        if (template == null) {
            throw new IllegalArgumentException("未找到 Prompt 模板: " + type);
        }

        String rendered = template.getTemplate();
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            rendered = rendered.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return rendered;
    }

    /**
     * 渲染 Prompt（使用变量数组）
     */
    public String renderPrompt(PromptType type, String... values) {
        PromptTemplate template = getTemplate(type);
        if (template == null) {
            throw new IllegalArgumentException("未找到 Prompt 模板: " + type);
        }

        if (values.length != template.getVariables().length) {
            throw new IllegalArgumentException("变量数量不匹配，期望: " + template.getVariables().length + "，实际: " + values.length);
        }

        String rendered = template.getTemplate();
        for (int i = 0; i < values.length; i++) {
            rendered = rendered.replace("{" + template.getVariables()[i] + "}", values[i]);
        }

        return rendered;
    }

    /**
     * 获取所有模板
     */
    public Map<PromptType, PromptTemplate> getAllTemplates() {
        return new HashMap<>(templates);
    }

    /**
     * 更新模板
     */
    public void updateTemplate(PromptType type, PromptTemplate template) {
        templates.put(type, template);
    }

    /**
     * Prompt 类型枚举
     */
    public enum PromptType {
        SUMMARY,      // 摘要生成
        CLASSIFICATION, // 分类
        KEYWORDS,     // 关键词提取
        DEPTH,        // 技术深度
        DAILY_BRIEF   // 日报生成
    }

    /**
     * Prompt 模板
     */
    @Data
    public static class PromptTemplate {
        private String template;
        private String[] variables;
        private int maxTokens;
        private double temperature;

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String template;
            private String[] variables;
            private int maxTokens = 1000;
            private double temperature = 0.7;

            public Builder template(String template) {
                this.template = template;
                return this;
            }

            public Builder variables(String[] variables) {
                this.variables = variables;
                return this;
            }

            public Builder maxTokens(int maxTokens) {
                this.maxTokens = maxTokens;
                return this;
            }

            public Builder temperature(double temperature) {
                this.temperature = temperature;
                return this;
            }

            public PromptTemplate build() {
                PromptTemplate pt = new PromptTemplate();
                pt.setTemplate(template);
                pt.setVariables(variables);
                pt.setMaxTokens(maxTokens);
                pt.setTemperature(temperature);
                return pt;
            }
        }
    }
}
