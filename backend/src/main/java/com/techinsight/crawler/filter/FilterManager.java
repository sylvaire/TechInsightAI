package com.techinsight.crawler.filter;

import com.techinsight.crawler.FetchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 过滤器管理器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FilterManager {

    private final KeywordFilter keywordFilter;
    private final TimeFilter timeFilter;
    private final DeduplicationFilter deduplicationFilter;

    /**
     * 应用所有过滤器
     */
    public FilterResult applyAllFilters(List<FetchResult.FetchedArticle> articles) {
        return applyAllFilters(articles, null);
    }

    /**
     * 应用所有过滤器（带配置）
     */
    public FilterResult applyAllFilters(List<FetchResult.FetchedArticle> articles, FilterConfig config) {
        if (articles == null || articles.isEmpty()) {
            return new FilterResult(List.of(), 0, 0, 0);
        }

        FilterResult result = new FilterResult();
        result.setOriginalCount(articles.size());

        // 1. 时间过滤
        List<FetchResult.FetchedArticle> timeFiltered = timeFilter.filterByTimeRange(articles);
        result.setTimeFilteredCount(articles.size() - timeFiltered.size());
        log.debug("时间过滤: {} -> {}", articles.size(), timeFiltered.size());
        articles = timeFiltered;

        // 2. 关键词过滤
        List<FetchResult.FetchedArticle> keywordFiltered = keywordFilter.filterArticles(articles);
        result.setKeywordFilteredCount(articles.size() - keywordFiltered.size());
        log.debug("关键词过滤: {} -> {}", articles.size(), keywordFiltered.size());
        articles = keywordFiltered;

        // 3. 去重过滤
        List<FetchResult.FetchedArticle> deduplicated = deduplicationFilter.deduplicate(articles);
        result.setDuplicateCount(articles.size() - deduplicated.size());
        log.debug("去重过滤: {} -> {}", articles.size(), deduplicated.size());
        articles = deduplicated;

        result.setFilteredArticles(articles);
        result.setFinalCount(articles.size());

        log.info("过滤完成: 原始={}, 时间过滤={}, 关键词过滤={}, 去重={}, 最终={}",
                result.getOriginalCount(),
                result.getTimeFilteredCount(),
                result.getKeywordFilteredCount(),
                result.getDuplicateCount(),
                result.getFinalCount());

        return result;
    }

    /**
     * 获取文章分类
     */
    public String getCategory(FetchResult.FetchedArticle article) {
        return keywordFilter.determineCategory(article);
    }

    /**
     * 提取关键词
     */
    public String extractKeywords(FetchResult.FetchedArticle article) {
        return keywordFilter.extractKeywords(article);
    }

    /**
     * 过滤器配置
     */
    public static class FilterConfig {
        private String timeRange;
        private boolean enableKeywordFilter = true;
        private boolean enableTimeFilter = true;
        private boolean enableDeduplication = true;

        // Getters and Setters
        public String getTimeRange() {
            return timeRange;
        }

        public void setTimeRange(String timeRange) {
            this.timeRange = timeRange;
        }

        public boolean isEnableKeywordFilter() {
            return enableKeywordFilter;
        }

        public void setEnableKeywordFilter(boolean enableKeywordFilter) {
            this.enableKeywordFilter = enableKeywordFilter;
        }

        public boolean isEnableTimeFilter() {
            return enableTimeFilter;
        }

        public void setEnableTimeFilter(boolean enableTimeFilter) {
            this.enableTimeFilter = enableTimeFilter;
        }

        public boolean isEnableDeduplication() {
            return enableDeduplication;
        }

        public void setEnableDeduplication(boolean enableDeduplication) {
            this.enableDeduplication = enableDeduplication;
        }
    }

    /**
     * 过滤结果
     */
    public static class FilterResult {
        private List<FetchResult.FetchedArticle> filteredArticles;
        private int originalCount;
        private int finalCount;
        private int timeFilteredCount;
        private int keywordFilteredCount;
        private int duplicateCount;

        public FilterResult() {
        }

        public FilterResult(List<FetchResult.FetchedArticle> filteredArticles,
                           int timeFilteredCount,
                           int keywordFilteredCount,
                           int duplicateCount) {
            this.filteredArticles = filteredArticles;
            this.originalCount = filteredArticles.size()
                    + timeFilteredCount + keywordFilteredCount + duplicateCount;
            this.finalCount = filteredArticles.size();
            this.timeFilteredCount = timeFilteredCount;
            this.keywordFilteredCount = keywordFilteredCount;
            this.duplicateCount = duplicateCount;
        }

        // Getters and Setters
        public List<FetchResult.FetchedArticle> getFilteredArticles() {
            return filteredArticles;
        }

        public void setFilteredArticles(List<FetchResult.FetchedArticle> filteredArticles) {
            this.filteredArticles = filteredArticles;
        }

        public int getOriginalCount() {
            return originalCount;
        }

        public void setOriginalCount(int originalCount) {
            this.originalCount = originalCount;
        }

        public int getFinalCount() {
            return finalCount;
        }

        public void setFinalCount(int finalCount) {
            this.finalCount = finalCount;
        }

        public int getTimeFilteredCount() {
            return timeFilteredCount;
        }

        public void setTimeFilteredCount(int timeFilteredCount) {
            this.timeFilteredCount = timeFilteredCount;
        }

        public int getKeywordFilteredCount() {
            return keywordFilteredCount;
        }

        public void setKeywordFilteredCount(int keywordFilteredCount) {
            this.keywordFilteredCount = keywordFilteredCount;
        }

        public int getDuplicateCount() {
            return duplicateCount;
        }

        public void setDuplicateCount(int duplicateCount) {
            this.duplicateCount = duplicateCount;
        }

        public double getRetentionRate() {
            if (originalCount == 0) {
                return 0;
            }
            return (double) finalCount / originalCount * 100;
        }
    }
}
