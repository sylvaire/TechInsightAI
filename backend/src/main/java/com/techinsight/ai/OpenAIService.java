package com.techinsight.ai;

import reactor.core.publisher.Mono;

import java.util.List;

/**
 * OpenAI 服务接口
 *
 * @author TechInsight Team
 */
public interface OpenAIService {

    /**
     * 生成文章摘要
     */
    Mono<String> generateSummary(String content);

    /**
     * 生成文章摘要（带上下文）
     */
    Mono<String> generateSummary(String title, String content);

    /**
     * 判断文章分类
     */
    Mono<String> classifyCategory(String title, String content);

    /**
     * 提取关键词
     */
    Mono<String> extractKeywords(String title, String content);

    /**
     * 评估技术深度
     */
    Mono<String> evaluateDepthLevel(String title, String content);

    /**
     * 生成今日技术动态摘要（多条信息汇总）
     */
    Mono<String> generateDailyBrief(List<ArticleSummary> articles);

    /**
     * 批量处理文章
     */
    Mono<ArticleAnalysisResult> analyzeArticle(String title, String content);

    /**
     * 文章摘要 DTO
     */
    class ArticleSummary {
        private String title;
        private String content;
        private String source;

        public ArticleSummary() {
        }

        public ArticleSummary(String title, String content, String source) {
            this.title = title;
            this.content = content;
            this.source = source;
        }

        // Getters and Setters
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

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }
    }

    /**
     * 文章分析结果 DTO
     */
    class ArticleAnalysisResult {
        private String summary;
        private String category;
        private String keywords;
        private String depthLevel;
        private boolean success;
        private String error;

        // Getters and Setters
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
