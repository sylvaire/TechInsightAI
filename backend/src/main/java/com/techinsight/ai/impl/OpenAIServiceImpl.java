package com.techinsight.ai.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.OpenAiApi;
import com.theokanning.openai.completion.CompletionChoice;
import com.theokanning.openai.completion.CompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionChoice;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.techinsight.ai.OpenAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import retrofit2.HttpException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OpenAI 服务实现类
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIServiceImpl implements OpenAIService {

    @Value("${techinsight.ai.model:gpt-3.5-turbo}")
    private String model;

    @Value("${techinsight.ai.max-tokens:1000}")
    private int maxTokens;

    @Value("${techinsight.ai.temperature:0.7}")
    private double temperature;

    private final OpenAiApi openAiApi;
    private final ObjectMapper objectMapper;
    private final TokenStats tokenStats;

    @Override
    public Mono<String> generateSummary(String content) {
        if (content == null || content.trim().isEmpty()) {
            return Mono.just("内容为空，无法生成摘要");
        }

        String prompt = buildSummaryPrompt(content);

        return callOpenAI(prompt)
                .map(response -> extractTextFromResponse(response))
                .doOnSuccess(summary -> log.info("摘要生成成功，长度: {}", summary.length()))
                .doOnError(e -> log.error("摘要生成失败", e))
                .retryWhen(getRetrySpec());
    }

    @Override
    public Mono<String> generateSummary(String title, String content) {
        String fullContent = "标题: " + title + "\n\n内容: " + content;
        return generateSummary(fullContent);
    }

    @Override
    public Mono<String> classifyCategory(String title, String content) {
        String prompt = buildClassificationPrompt(title, content);

        return callOpenAI(prompt)
                .map(response -> extractTextFromResponse(response))
                .map(this::normalizeCategory)
                .doOnSuccess(category -> log.info("分类结果: {}", category))
                .doOnError(e -> log.error("分类失败", e))
                .retryWhen(getRetrySpec());
    }

    @Override
    public Mono<String> extractKeywords(String title, String content) {
        String prompt = buildKeywordsPrompt(title, content);

        return callOpenAI(prompt)
                .map(response -> extractTextFromResponse(response))
                .map(this::normalizeKeywords)
                .doOnSuccess(keywords -> log.info("关键词提取: {}", keywords))
                .doOnError(e -> log.error("关键词提取失败", e))
                .retryWhen(getRetrySpec());
    }

    @Override
    public Mono<String> evaluateDepthLevel(String title, String content) {
        String prompt = buildDepthPrompt(title, content);

        return callOpenAI(prompt)
                .map(response -> extractTextFromResponse(response))
                .map(this::normalizeDepthLevel)
                .doOnSuccess(level -> log.info("技术深度: {}", level))
                .doOnError(e -> log.error("技术深度评估失败", e))
                .retryWhen(getRetrySpec());
    }

    @Override
    public Mono<String> generateDailyBrief(List<ArticleSummary> articles) {
        if (articles == null || articles.isEmpty()) {
            return Mono.just("没有文章可供分析");
        }

        String prompt = buildDailyBriefPrompt(articles);

        return callOpenAI(prompt)
                .map(response -> extractTextFromResponse(response))
                .doOnSuccess(brief -> log.info("日报生成成功，长度: {}", brief.length()))
                .doOnError(e -> log.error("日报生成失败", e))
                .retryWhen(getRetrySpec());
    }

    @Override
    public Mono<ArticleAnalysisResult> analyzeArticle(String title, String content) {
        log.info("开始分析文章: {}", title);

        // 并行执行所有分析任务
        Mono<String> summaryMono = generateSummary(title, content);
        Mono<String> categoryMono = classifyCategory(title, content);
        Mono<String> keywordsMono = extractKeywords(title, content);
        Mono<String> depthMono = evaluateDepthLevel(title, content);

        return Mono.zip(summaryMono, categoryMono, keywordsMono, depthMono)
                .map(tuple -> {
                    ArticleAnalysisResult result = new ArticleAnalysisResult();
                    result.setSummary(tuple.getT1());
                    result.setCategory(tuple.getT2());
                    result.setKeywords(tuple.getT3());
                    result.setDepthLevel(tuple.getT4());
                    result.setSuccess(true);
                    return result;
                })
                .doOnSuccess(result -> log.info("文章分析完成: 分类={}, 关键词={}", result.getCategory(), result.getKeywords()))
                .doOnError(e -> {
                    log.error("文章分析失败", e);
                    ArticleAnalysisResult result = new ArticleAnalysisResult();
                    result.setSuccess(false);
                    result.setError(e.getMessage());
                })
                .retryWhen(getRetrySpec());
    }

    /**
     * 调用 OpenAI API
     */
    private Mono<String> callOpenAI(String prompt) {
        log.debug("发送 OpenAI 请求: {}", prompt.substring(0, Math.min(prompt.length(), 100)));

        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model(model)
                .messages(Arrays.asList(
                        new ChatMessage("user", prompt)
                ))
                .maxTokens(maxTokens)
                .temperature(temperature)
                .build();

        return Mono.fromCallable(() -> {
                    try {
                        List<ChatCompletionChoice> choices = openAiApi.createChatCompletion(request).getChoices();
                        if (choices != null && !choices.isEmpty()) {
                            String response = choices.get(0).getMessage().getContent();

                            // 统计 Token 使用量
                            tokenStats.recordUsage(
                                    request.getMaxTokens(),
                                    response.length(),
                                    model
                            );

                            return response;
                        } else {
                            throw new RuntimeException("OpenAI API 返回空响应");
                        }
                    } catch (HttpException e) {
                        log.error("OpenAI API 调用失败: HTTP {}", e.code(), e);
                        throw new RuntimeException("OpenAI API 调用失败: " + e.message(), e);
                    } catch (Exception e) {
                        log.error("OpenAI API 调用异常", e);
                        throw new RuntimeException("OpenAI API 调用异常", e);
                    }
                })
                .timeout(Duration.ofSeconds(30))
                .doOnError(e -> log.error("OpenAI 调用超时或失败", e));
    }

    /**
     * 从响应中提取文本
     */
    private String extractTextFromResponse(String response) {
        if (response == null) {
            return "";
        }
        // 移除可能的标记符号
        return response.replaceAll("```", "")
                .replaceAll("\\n\\n", "\n")
                .trim();
    }

    /**
     * 构建摘要 Prompt
     */
    private String buildSummaryPrompt(String content) {
        return String.format("""
请为以下技术文章生成一个简洁的摘要（100-200字）：

%s

要求：
1. 提炼核心观点和技术要点
2. 保持客观中立
3. 使用工程师易懂的术语
4. 突出技术价值和应用场景

摘要：
""", content);
    }

    /**
     * 构建分类 Prompt
     */
    private String buildClassificationPrompt(String title, String content) {
        return String.format("""
请判断以下文章属于哪个技术领域：

标题：%s

内容：%s

请从以下分类中选择一个最准确的：
- AI (人工智能、机器学习、深度学习等)
- 自动驾驶 (自动驾驶、ADAS、无人车等)
- 嵌入式Linux (嵌入式系统、Linux内核、设备驱动等)
- 其他 (不属于以上三个领域的文章)

请直接返回分类名称，无需其他说明。
""", title, content);
    }

    /**
     * 构建关键词 Prompt
     */
    private String buildKeywordsPrompt(String title, String content) {
        return String.format("""
请从以下技术文章中提取5-10个关键词：

标题：%s

内容：%s

要求：
1. 选择最能代表文章核心内容的关键词
2. 包含技术术语、框架、工具等
3. 使用英文，逗号分隔
4. 按重要性排序

关键词：
""", title, content);
    }

    /**
     * 构建技术深度 Prompt
     */
    private String buildDepthPrompt(String title, String content) {
        return String.format("""
请评估以下技术文章的技术深度级别：

标题：%s

内容：%s

请从以下级别中选择一个：
- 新闻：行业动态、新闻报道、公司公告等
- 工程实践：技术教程、最佳实践、经验分享等
- 学术：论文研究、算法分析、理论探讨等

请直接返回级别名称，无需其他说明。
""", title, content);
    }

    /**
     * 构建日报 Prompt
     */
    private String buildDailyBriefPrompt(List<ArticleSummary> articles) {
        String articleList = articles.stream()
                .limit(20) // 限制最多20篇文章
                .map(article -> String.format("""
                        标题：%s
                        来源：%s
                        内容：%s
                        """, article.getTitle(), article.getSource(), article.getContent()))
                .collect(Collectors.joining("\n---\n"));

        return String.format("""
请对以下今日技术动态进行综合分析，生成一份200-300字的技术日报：

%s

请按以下结构输出：
1. 今日热点（2-3个最重要的技术动态）
2. 领域分析（按AI、自动驾驶、嵌入式Linux分类总结）
3. 工程师建议（值得关注的技术趋势或实践）

日报：
""", articleList);
    }

    /**
     * 获取重试配置
     */
    private reactor.core.publisher.Operators.MonoOperator.RetrySpec getRetrySpec() {
        return reactor.util.retry.Retry.backoff(3, Duration.ofSeconds(1))
                .filter(this::isRetryableError)
                .doAfterRetry(retrySignal -> log.warn("OpenAI 调用重试第 {} 次", retrySignal.totalRetriesInARow()));
    }

    /**
     * 判断是否可重试的错误
     */
    private boolean isRetryableError(Throwable error) {
        if (error instanceof HttpException) {
            int code = ((HttpException) error).code();
            // 5xx 错误和 429 (Too Many Requests) 可重试
            return code >= 500 || code == 429;
        }
        return false;
    }

    /**
     * 标准化分类结果
     */
    private String normalizeCategory(String category) {
        if (category == null) return "其他";

        category = category.trim();
        if (category.contains("AI") || category.contains("人工智能") || category.contains("机器学习")) {
            return "AI";
        } else if (category.contains("自动驾驶") || category.contains("无人驾驶")) {
            return "自动驾驶";
        } else if (category.contains("嵌入式") || category.contains("Linux")) {
            return "嵌入式Linux";
        }
        return "其他";
    }

    /**
     * 标准化关键词
     */
    private String normalizeKeywords(String keywords) {
        if (keywords == null || keywords.trim().isEmpty()) {
            return "";
        }
        // 清理和格式化关键词
        return keywords.replaceAll("[\\n\\r]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /**
     * 标准化深度级别
     */
    private String normalizeDepthLevel(String level) {
        if (level == null) return "新闻";

        level = level.trim();
        if (level.contains("学术") || level.contains("论文") || level.contains("研究")) {
            return "学术";
        } else if (level.contains("工程") || level.contains("实践") || level.contains("教程")) {
            return "工程实践";
        }
        return "新闻";
    }
}
