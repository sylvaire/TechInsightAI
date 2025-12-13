package com.techinsight.ai;

import com.techinsight.crawler.FetchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AI Agent 协调器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiAgent {

    private final OpenAIService openAIService;
    private final TokenStats tokenStats;

    /**
     * 处理采集结果 - 批量 AI 分析
     */
    public Mono<AiProcessingResult> processFetchResult(FetchResult fetchResult) {
        if (fetchResult == null || fetchResult.getArticles() == null) {
            return Mono.just(new AiProcessingResult());
        }

        List<FetchResult.FetchedArticle> articles = fetchResult.getArticles();
        log.info("开始 AI 处理: {} 篇文章", articles.size());

        return Flux.fromIterable(articles)
                .parallel(5) // 最多5个并发
                .runOn(reactor.core.scheduler.Schedulers.boundedElastic())
                .flatMap(this::processSingleArticle)
                .sequential()
                .collectList()
                .map(processedArticles -> {
                    AiProcessingResult result = new AiProcessingResult();
                    result.setOriginalCount(articles.size());
                    result.setProcessedArticles(processedArticles);
                    result.setSuccessCount((int) processedArticles.stream().filter(AiAnalysisResult::isSuccess).count());
                    result.setFailureCount(processedArticles.size() - result.getSuccessCount());
                    return result;
                })
                .doOnSuccess(r -> log.info("AI 处理完成: 成功={}, 失败={}", r.getSuccessCount(), r.getFailureCount()));
    }

    /**
     * 处理单篇文章
     */
    private Mono<AiAnalysisResult> processSingleArticle(FetchResult.FetchedArticle article) {
        log.debug("AI 分析文章: {}", article.getTitle());

        String title = article.getTitle();
        String content = buildContent(article);

        return openAIService.analyzeArticle(title, content)
                .map(analysisResult -> {
                    AiAnalysisResult aiResult = new AiAnalysisResult();
                    aiResult.setOriginalArticle(article);
                    aiResult.setSummary(analysisResult.getSummary());
                    aiResult.setCategory(analysisResult.getCategory());
                    aiResult.setKeywords(analysisResult.getKeywords());
                    aiResult.setDepthLevel(analysisResult.getDepthLevel());
                    aiResult.setSuccess(true);
                    return aiResult;
                })
                .onErrorResume(e -> {
                    log.error("AI 分析失败: {}", title, e);
                    AiAnalysisResult failedResult = new AiAnalysisResult();
                    failedResult.setOriginalArticle(article);
                    failedResult.setSuccess(false);
                    failedResult.setError(e.getMessage());
                    return Mono.just(failedResult);
                })
                .timeout(reactor.core.publisher.Mono.just("timeout").delayElement(reactor.core.publisher.Sinks.EmitResult.FAIL_OVERFLOW).then(), java.time.Duration.ofSeconds(30))
                .onErrorResume(e -> {
                    log.error("AI 分析超时: {}", title, e);
                    AiAnalysisResult timeoutResult = new AiAnalysisResult();
                    timeoutResult.setOriginalArticle(article);
                    timeoutResult.setSuccess(false);
                    timeoutResult.setError("分析超时");
                    return Mono.just(timeoutResult);
                });
    }

    /**
     * 构建文章内容
     */
    private String buildContent(FetchResult.FetchedArticle article) {
        StringBuilder content = new StringBuilder();

        if (article.getDescription() != null && !article.getDescription().isEmpty()) {
            content.append(article.getDescription());
        }

        if (article.getMetadata() != null) {
            content.append("\n\n额外信息: ").append(article.getMetadata());
        }

        return content.toString();
    }

    /**
     * 生成今日技术日报
     */
    public Mono<String> generateDailyBrief(List<FetchResult.FetchedArticle> articles) {
        if (articles == null || articles.isEmpty()) {
            return Mono.just("没有文章可供生成日报");
        }

        log.info("生成今日技术日报: {} 篇文章", articles.size());

        List<OpenAIService.ArticleSummary> summaries = articles.stream()
                .limit(20) // 限制最多20篇
                .map(article -> new OpenAIService.ArticleSummary(
                        article.getTitle(),
                        buildContent(article),
                        article.getSource()
                ))
                .collect(Collectors.toList());

        return openAIService.generateDailyBrief(summaries)
                .doOnSuccess(brief -> log.info("今日技术日报生成成功，长度: {}", brief.length()));
    }

    /**
     * 检查是否超出预算
     */
    public boolean checkBudget(double dailyBudget) {
        return tokenStats.isWithinBudget(dailyBudget);
    }

    /**
     * 获取成本报告
     */
    public TokenStats.CostReport getCostReport() {
        return tokenStats.getCostReport();
    }

    /**
     * AI 处理结果
     */
    public static class AiProcessingResult {
        private int originalCount;
        private int successCount;
        private int failureCount;
        private List<AiAnalysisResult> processedArticles;

        // Getters and Setters
        public int getOriginalCount() {
            return originalCount;
        }

        public void setOriginalCount(int originalCount) {
            this.originalCount = originalCount;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(int successCount) {
            this.successCount = successCount;
        }

        public int getFailureCount() {
            return failureCount;
        }

        public void setFailureCount(int failureCount) {
            this.failureCount = failureCount;
        }

        public List<AiAnalysisResult> getProcessedArticles() {
            return processedArticles;
        }

        public void setProcessedArticles(List<AiAnalysisResult> processedArticles) {
            this.processedArticles = processedArticles;
        }

        public double getSuccessRate() {
            if (originalCount == 0) {
                return 0;
            }
            return (double) successCount / originalCount * 100;
        }
    }

    /**
     * 单篇文章 AI 分析结果
     */
    public static class AiAnalysisResult {
        private FetchResult.FetchedArticle originalArticle;
        private String summary;
        private String category;
        private String keywords;
        private String depthLevel;
        private boolean success;
        private String error;

        // Getters and Setters
        public FetchResult.FetchedArticle getOriginalArticle() {
            return originalArticle;
        }

        public void setOriginalArticle(FetchResult.FetchedArticle originalArticle) {
            this.originalArticle = originalArticle;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getKeywords() {
            return keywords;
        }

        public void setKeywords(String keywords) {
            this.keywords = keywords;
        }

        public String getDepthLevel() {
            return depthLevel;
        }

        public void setDepthLevel(String depthLevel) {
            this.depthLevel = depthLevel;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }
}
