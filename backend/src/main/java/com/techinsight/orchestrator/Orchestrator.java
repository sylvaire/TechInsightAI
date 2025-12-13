package com.techinsight.orchestrator;

import com.techinsight.ai.AiAgent;
import com.techinsight.crawler.CrawlerManager;
import com.techinsight.crawler.FetchResult;
import com.techinsight.domain.Article;
import com.techinsight.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Agent 调度器 - 协调整个数据处理流程
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Orchestrator {

    private final CrawlerManager crawlerManager;
    private final AiAgent aiAgent;
    private final ArticleService articleService;

    /**
     * 执行完整的数据采集和处理流程
     */
    public Mono<OrchestrationResult> executeFullWorkflow() {
        log.info("开始执行完整的数据采集和处理流程");

        OrchestrationResult result = new OrchestrationResult();
        result.setStartTime(LocalDateTime.now());

        return Mono.fromCallable(() -> {
                    try {
                        // Step 1: 数据采集
                        log.info("Step 1: 执行数据采集");
                        return crawlerManager.crawlAll();
                    } catch (Exception e) {
                        log.error("数据采集失败", e);
                        throw new RuntimeException("数据采集失败", e);
                    }
                })
                .flatMap(crawlResult -> {
                    result.setCrawlResult(crawlResult);
                    log.info("数据采集完成: 总计 {} 篇文章", crawlResult.getTotalArticles());

                    if (crawlResult.getTotalArticles() == 0) {
                        log.warn("没有采集到任何文章，流程结束");
                        result.setEndTime(LocalDateTime.now());
                        return Mono.just(result);
                    }

                    // Step 2: AI 处理
                    log.info("Step 2: 执行 AI 处理");
                    return processWithAi(crawlResult)
                            .doOnSuccess(aiResult -> {
                                result.setAiResult(aiResult);
                                log.info("AI 处理完成: 成功 {}, 失败 {}",
                                        aiResult.getSuccessCount(), aiResult.getFailureCount());
                            });
                })
                .flatMap(orchestrationResult -> {
                    // Step 3: 保存到数据库
                    log.info("Step 3: 保存到数据库");
                    return saveToDatabase(orchestrationResult)
                            .doOnSuccess(saveResult -> {
                                result.setSaveResult(saveResult);
                                log.info("数据库保存完成: 成功 {} 篇", saveResult.getSavedCount());
                            })
                            .thenReturn(orchestrationResult);
                })
                .doOnSuccess(r -> {
                    r.setEndTime(LocalDateTime.now());
                    r.setDuration(java.time.Duration.between(r.getStartTime(), r.getEndTime()));
                    log.info("完整流程执行完成，耗时: {} 秒", r.getDuration().getSeconds());
                })
                .doOnError(e -> {
                    log.error("完整流程执行失败", e);
                    result.setError(e.getMessage());
                    result.setEndTime(LocalDateTime.now());
                })
                .onErrorResume(e -> {
                    // 错误时返回部分结果
                    result.setError(e.getMessage());
                    result.setEndTime(LocalDateTime.now());
                    return Mono.just(result);
                });
    }

    /**
     * 执行指定平台的采集和处理流程
     */
    public Mono<OrchestrationResult> executeWorkflowForSource(String sourceType) {
        log.info("执行指定平台的采集和处理: {}", sourceType);

        OrchestrationResult result = new OrchestrationResult();
        result.setStartTime(LocalDateTime.now());

        return Mono.fromCallable(() -> {
                    try {
                        return crawlerManager.crawlBySource(sourceType);
                    } catch (Exception e) {
                        log.error("数据采集失败", e);
                        throw new RuntimeException("数据采集失败", e);
                    }
                })
                .flatMap(crawlResult -> {
                    result.setCrawlResult(crawlResult);
                    log.info("数据采集完成: {} 篇文章", crawlResult.getTotalArticles());

                    if (crawlResult.getTotalArticles() == 0) {
                        log.warn("没有采集到任何文章，流程结束");
                        result.setEndTime(LocalDateTime.now());
                        return Mono.just(result);
                    }

                    return processWithAi(crawlResult)
                            .doOnSuccess(aiResult -> result.setAiResult(aiResult));
                })
                .flatMap(orchestrationResult -> saveToDatabase(orchestrationResult)
                        .doOnSuccess(saveResult -> result.setSaveResult(saveResult))
                        .thenReturn(orchestrationResult))
                .doOnSuccess(r -> {
                    r.setEndTime(LocalDateTime.now());
                    r.setDuration(java.time.Duration.between(r.getStartTime(), r.getEndTime()));
                })
                .doOnError(e -> {
                    log.error("指定平台流程执行失败", e);
                    result.setError(e.getMessage());
                    result.setEndTime(LocalDateTime.now());
                });
    }

    /**
     * AI 处理流程
     */
    private Mono<AiAgent.AiProcessingResult> processWithAi(CrawlerManager.CrawlResult crawlResult) {
        // 提取所有文章
        List<FetchResult.FetchedArticle> allArticles = crawlResult.getResults().values()
                .stream()
                .filter(FetchResult::isSuccess)
                .flatMap(r -> r.getArticles().stream())
                .collect(Collectors.toList());

        if (allArticles.isEmpty()) {
            log.warn("没有文章需要 AI 处理");
            AiAgent.AiProcessingResult emptyResult = new AiAgent.AiProcessingResult();
            emptyResult.setOriginalCount(0);
            emptyResult.setSuccessCount(0);
            emptyResult.setFailureCount(0);
            return Mono.just(emptyResult);
        }

        log.info("开始 AI 处理: {} 篇文章", allArticles.size());

        return aiAgent.processFetchResult(FetchResult.success(allArticles, 0));
    }

    /**
     * 保存到数据库
     */
    private Mono<SaveResult> saveToDatabase(OrchestrationResult orchestrationResult) {
        AiAgent.AiProcessingResult aiResult = orchestrationResult.getAiResult();

        if (aiResult == null || aiResult.getProcessedArticles() == null) {
            log.warn("没有 AI 处理结果需要保存");
            return Mono.just(new SaveResult(0, 0, 0));
        }

        List<Article> articlesToSave = aiResult.getProcessedArticles()
                .stream()
                .filter(aiArticle -> aiArticle.isSuccess())
                .map(this::convertToArticle)
                .collect(Collectors.toList());

        if (articlesToSave.isEmpty()) {
            log.warn("没有文章需要保存到数据库");
            return Mono.just(new SaveResult(0, 0, 0));
        }

        log.info("保存到数据库: {} 篇文章", articlesToSave.size());

        return articleService.batchSaveArticles(articlesToSave)
                .collectList()
                .map(savedArticles -> {
                    SaveResult saveResult = new SaveResult(
                            savedArticles.size(),
                            aiResult.getSuccessCount(),
                            aiResult.getFailureCount()
                    );
                    return saveResult;
                })
                .doOnSuccess(r -> log.info("数据库保存完成: 成功 {}, 失败 {}", r.getSavedCount(), r.getFailedCount()));
    }

    /**
     * 转换为 Article 实体
     */
    private Article convertToArticle(AiAgent.AiAnalysisResult aiResult) {
        FetchResult.FetchedArticle fetchedArticle = aiResult.getOriginalArticle();

        Article article = new Article();
        article.setTitle(fetchedArticle.getTitle());
        article.setSource(fetchedArticle.getSource());
        article.setUrl(fetchedArticle.getUrl());
        article.setRawContent(fetchedArticle.getContent());
        article.setSummary(aiResult.getSummary());
        article.setCategory(aiResult.getCategory());
        article.setKeywords(aiResult.getKeywords());
        article.setDepthLevel(aiResult.getDepthLevel());
        article.setPublishTime(fetchedArticle.getPublishTime());
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        article.setDeleted(0);

        return article;
    }

    /**
     * 获取流程状态
     */
    public Mono<OrchestrationStatus> getStatus() {
        OrchestrationStatus status = new OrchestrationStatus();
        status.setLastExecutionTime(LocalDateTime.now());
        status.setStatus("运行中");
        status.setActive(true);

        return Mono.just(status);
    }

    /**
     * 编排结果
     */
    public static class OrchestrationResult {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private java.time.Duration duration;
        private CrawlerManager.CrawlResult crawlResult;
        private AiAgent.AiProcessingResult aiResult;
        private SaveResult saveResult;
        private String error;

        // Getters and Setters
        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }

        public java.time.Duration getDuration() {
            return duration;
        }

        public void setDuration(java.time.Duration duration) {
            this.duration = duration;
        }

        public CrawlerManager.CrawlResult getCrawlResult() {
            return crawlResult;
        }

        public void setCrawlResult(CrawlerManager.CrawlResult crawlResult) {
            this.crawlResult = crawlResult;
        }

        public AiAgent.AiProcessingResult getAiResult() {
            return aiResult;
        }

        public void setAiResult(AiAgent.AiProcessingResult aiResult) {
            this.aiResult = aiResult;
        }

        public SaveResult getSaveResult() {
            return saveResult;
        }

        public void setSaveResult(SaveResult saveResult) {
            this.saveResult = saveResult;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }

    /**
     * 保存结果
     */
    public static class SaveResult {
        private int savedCount;
        private int aiSuccessCount;
        private int aiFailureCount;

        public SaveResult() {
        }

        public SaveResult(int savedCount, int aiSuccessCount, int aiFailureCount) {
            this.savedCount = savedCount;
            this.aiSuccessCount = aiSuccessCount;
            this.aiFailureCount = aiFailureCount;
        }

        // Getters and Setters
        public int getSavedCount() {
            return savedCount;
        }

        public void setSavedCount(int savedCount) {
            this.savedCount = savedCount;
        }

        public int getAiSuccessCount() {
            return aiSuccessCount;
        }

        public void setAiSuccessCount(int aiSuccessCount) {
            this.aiSuccessCount = aiSuccessCount;
        }

        public int getAiFailureCount() {
            return aiFailureCount;
        }

        public void setAiFailureCount(int aiFailureCount) {
            this.aiFailureCount = aiFailureCount;
        }
    }

    /**
     * 编排状态
     */
    public static class OrchestrationStatus {
        private LocalDateTime lastExecutionTime;
        private String status;
        private boolean active;

        // Getters and Setters
        public LocalDateTime getLastExecutionTime() {
            return lastExecutionTime;
        }

        public void setLastExecutionTime(LocalDateTime lastExecutionTime) {
            this.lastExecutionTime = lastExecutionTime;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }
}
