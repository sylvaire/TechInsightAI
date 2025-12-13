package com.techinsight.crawler;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 采集结果 DTO
 *
 * @author TechInsight Team
 */
@Data
public class FetchResult {

    /**
     * 成功状态
     */
    private boolean success;

    /**
     * 错误信息
     */
    private String error;

    /**
     * 采集的文章列表
     */
    private List<FetchedArticle> articles;

    /**
     * 采集统计信息
     */
    private FetchStats stats;

    /**
     * 采集时间
     */
    private LocalDateTime fetchTime;

    /**
     * 采集耗时（毫秒）
     */
    private long durationMs;

    public FetchResult() {
        this.fetchTime = LocalDateTime.now();
    }

    public static FetchResult success(List<FetchedArticle> articles, long durationMs) {
        FetchResult result = new FetchResult();
        result.setSuccess(true);
        result.setArticles(articles);
        result.setDurationMs(durationMs);
        result.setStats(new FetchStats(articles.size(), 0));
        return result;
    }

    public static FetchResult failure(String error) {
        FetchResult result = new FetchResult();
        result.setSuccess(false);
        result.setError(error);
        result.setArticles(List.of());
        result.setStats(new FetchStats(0, 1));
        return result;
    }

    /**
     * 已采集的文章
     */
    @Data
    public static class FetchedArticle {
        /**
         * 文章标题
         */
        private String title;

        /**
         * 原文链接
         */
        private String url;

        /**
         * 摘要/描述
         */
        private String description;

        /**
         * 正文内容
         */
        private String content;

        /**
         * 作者
         */
        private String author;

        /**
         * 发布时间
         */
        private LocalDateTime publishTime;

        /**
         * 来源平台
         */
        private String source;

        /**
         * 点赞数/评分
         */
        private Integer score;

        /**
         * 评论数
         */
        private Integer commentCount;

        /**
         * 额外属性
         */
        private Map<String, Object> metadata;

        public FetchedArticle() {
        }

        public FetchedArticle(String title, String url, String source) {
            this.title = title;
            this.url = url;
            this.source = source;
        }
    }

    /**
     * 采集统计信息
     */
    @Data
    public static class FetchStats {
        /**
         * 成功采集数量
         */
        private int successCount;

        /**
         * 失败数量
         */
        private int failureCount;

        /**
         * 去重数量
         */
        private int duplicateCount;

        /**
         * 过滤数量
         */
        private int filteredCount;

        public FetchStats(int successCount, int failureCount) {
            this.successCount = successCount;
            this.failureCount = failureCount;
        }

        public int getTotalCount() {
            return successCount + failureCount;
        }
    }
}
