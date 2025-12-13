package com.techinsight.service;

import com.techinsight.domain.Article;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Article Service 接口
 *
 * @author TechInsight Team
 */
public interface ArticleService {

    /**
     * 获取今日文章列表
     */
    Mono<List<Article>> getTodayArticles();

    /**
     * 按分类获取文章
     */
    Mono<List<Article>> getArticlesByCategory(String category);

    /**
     * 搜索文章
     */
    Mono<List<Article>> searchArticles(String keyword);

    /**
     * 获取文章详情
     */
    Mono<Article> getArticleById(Long id);

    /**
     * 批量保存文章
     */
    Flux<Article> batchSaveArticles(List<Article> articles);

    /**
     * 更新文章摘要
     */
    Mono<Void> updateArticleSummary(Long id, String summary, String category,
                                    String keywords, String depthLevel);

    /**
     * 检查文章是否已存在
     */
    Mono<Boolean> existsByUrl(String url);

    /**
     * 获取统计信息
     */
    Mono<ArticleStats> getStats();

    /**
     * 清理过期文章
     */
    Mono<Void> cleanExpiredArticles();

    /**
     * 获取最新文章
     */
    Mono<List<Article>> getLatestArticles();

    /**
     * 按来源获取文章
     */
    Flux<Article> getArticlesBySource(String source);

    /**
     * 统计信息 DTO
     */
    class ArticleStats {
        private int todayCount;
        private int totalCount;
        private int aiCount;
        private int autonomousDrivingCount;
        private int embeddedLinuxCount;
        private LocalDateTime lastUpdateTime;

        // Getters and Setters
        public int getTodayCount() {
            return todayCount;
        }

        public void setTodayCount(int todayCount) {
            this.todayCount = todayCount;
        }

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getAiCount() {
            return aiCount;
        }

        public void setAiCount(int aiCount) {
            this.aiCount = aiCount;
        }

        public int getAutonomousDrivingCount() {
            return autonomousDrivingCount;
        }

        public void setAutonomousDrivingCount(int autonomousDrivingCount) {
            this.autonomousDrivingCount = autonomousDrivingCount;
        }

        public int getEmbeddedLinuxCount() {
            return embeddedLinuxCount;
        }

        public void setEmbeddedLinuxCount(int embeddedLinuxCount) {
            this.embeddedLinuxCount = embeddedLinuxCount;
        }

        public LocalDateTime getLastUpdateTime() {
            return lastUpdateTime;
        }

        public void setLastUpdateTime(LocalDateTime lastUpdateTime) {
            this.lastUpdateTime = lastUpdateTime;
        }
    }
}
