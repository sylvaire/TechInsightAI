package com.techinsight.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Task Queue Service 接口
 *
 * @author TechInsight Team
 */
public interface TaskQueueService {

    /**
     * 添加采集任务
     */
    Mono<Long> addCrawlTask(CrawlTask task);

    /**
     * 添加 AI 处理任务
     */
    Mono<Long> addAiProcessingTask(AiProcessingTask task);

    /**
     * 批量添加任务
     */
    Mono<Long> addBatchTasks(String queueName, Object... tasks);

    /**
     * 获取待处理任务
     */
    Flux<Object> getPendingTasks(String queueName, int count);

    /**
     * 标记任务完成
     */
    Mono<Void> completeTask(String queueName, String taskId);

    /**
     * 标记任务失败
     */
    Mono<Void> failTask(String queueName, String taskId, String error);

    /**
     * 获取队列长度
     */
    Mono<Long> getQueueLength(String queueName);

    /**
     * 清空队列
     */
    Mono<Void> clearQueue(String queueName);

    /**
     * 获取任务统计
     */
    Mono<TaskStats> getTaskStats(String queueName);

    /**
     * 采集任务 DTO
     */
    class CrawlTask {
        private String source;
        private String url;
        private String title;
        private String content;
        private String rawContent;

        // Getters and Setters
        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getRawContent() {
            return rawContent;
        }

        public void setRawContent(String rawContent) {
            this.rawContent = rawContent;
        }
    }

    /**
     * AI 处理任务 DTO
     */
    class AiProcessingTask {
        private Long articleId;
        private String content;
        private String operation; // summary, classify, keywords

        // Getters and Setters
        public Long getArticleId() {
            return articleId;
        }

        public void setArticleId(Long articleId) {
            this.articleId = articleId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getOperation() {
            return operation;
        }

        public void setOperation(String operation) {
            this.operation = operation;
        }
    }

    /**
     * 任务统计 DTO
     */
    class TaskStats {
        private String queueName;
        private long pendingCount;
        private long processingCount;
        private long completedCount;
        private long failedCount;

        // Getters and Setters
        public String getQueueName() {
            return queueName;
        }

        public void setQueueName(String queueName) {
            this.queueName = queueName;
        }

        public long getPendingCount() {
            return pendingCount;
        }

        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }

        public long getProcessingCount() {
            return processingCount;
        }

        public void setProcessingCount(long processingCount) {
            this.processingCount = processingCount;
        }

        public long getCompletedCount() {
            return completedCount;
        }

        public void setCompletedCount(long completedCount) {
            this.completedCount = completedCount;
        }

        public long getFailedCount() {
            return failedCount;
        }

        public void setFailedCount(long failedCount) {
            this.failedCount = failedCount;
        }
    }
}
