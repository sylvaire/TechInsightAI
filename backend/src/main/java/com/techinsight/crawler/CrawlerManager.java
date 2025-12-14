package com.techinsight.crawler;

import com.techinsight.crawler.filter.FilterManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 爬虫管理器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlerManager {

    private final List<Fetcher> fetchers;
    private final FilterManager filterManager;
    private final Map<String, Long> lastFetchTime = new ConcurrentHashMap<>();

    /**
     * 执行所有采集器的采集任务
     */
    public Mono<CrawlResult> crawlAll() {
        log.info("开始执行全平台数据采集");

        return Flux.fromIterable(fetchers)
                .filter(Fetcher::isAvailable)
                .flatMap(this::crawlSingleInternal, 5) // 最多5个并发
                .collectList()
                .map(this::combineResults)
                .doOnSuccess(result -> log.info("全平台采集完成: 总计 {} 篇文章", result.getTotalArticles()));
    }

    /**
     * 执行单个采集器（内部使用）
     */
    private Mono<FetchResult> crawlSingleInternal(Fetcher fetcher) {
        log.info("开始采集: {}", fetcher.getName());

        long startTime = System.currentTimeMillis();

        return fetcher.fetch()
                .doOnNext(result -> {
                    long duration = System.currentTimeMillis() - startTime;
                    log.info("采集完成: {}, 耗时: {}ms, 采集数量: {}",
                            fetcher.getName(), duration, result.getArticles().size());
                })
                .map(result -> {
                    // 应用过滤器
                    FilterManager.FilterResult filterResult = filterManager.applyAllFilters(result.getArticles());

                    // 更新采集结果
                    result.setArticles(filterResult.getFilteredArticles());
                    result.setStats(new FetchResult.FetchStats(
                            filterResult.getFinalCount(),
                            filterResult.getTimeFilteredCount()
                                    + filterResult.getKeywordFilteredCount()
                                    + filterResult.getDuplicateCount()));

                    // 记录采集时间
                    lastFetchTime.put(fetcher.getSourceType(), System.currentTimeMillis());

                    return result;
                })
                .onErrorResume(e -> {
                    log.error("采集失败: {}", fetcher.getName(), e);
                    return Mono.just(FetchResult.failure(fetcher.getName() + ": " + e.getMessage()));
                });
    }

    /**
     * 执行单个采集器
     */
    public Mono<CrawlResult> crawlSingle(Fetcher fetcher) {
        return crawlSingleInternal(fetcher)
                .map(result -> {
                    CrawlResult crawlResult = new CrawlResult();
                    if (result.isSuccess() && !result.getArticles().isEmpty()) {
                        crawlResult.getResults().put(result.getArticles().get(0).getSource(), result);
                    }
                    crawlResult.setTotalArticles(result.getArticles().size());
                    crawlResult.setSuccessCount(result.isSuccess() ? 1 : 0);
                    crawlResult.setFailureCount(result.isSuccess() ? 0 : 1);
                    return crawlResult;
                });
    }

    /**
     * 按源类型采集
     */
    public Mono<CrawlResult> crawlBySource(String sourceType) {
        log.info("开始采集指定源: {}", sourceType);

        return fetchers.stream()
                .filter(f -> f.getSourceType().equalsIgnoreCase(sourceType))
                .findFirst()
                .map(this::crawlSingle)
                .orElseGet(() -> {
                    CrawlResult emptyResult = new CrawlResult();
                    emptyResult.setFailureCount(1);
                    return Mono.just(emptyResult);
                });
    }

    /**
     * 合并采集结果
     */
    private CrawlResult combineResults(List<FetchResult> results) {
        CrawlResult combined = new CrawlResult();

        List<FetchResult.FetchedArticle> allArticles = results.stream()
                .filter(FetchResult::isSuccess)
                .flatMap(r -> r.getArticles().stream())
                .collect(Collectors.toList());

        // 按源分类
        for (FetchResult result : results) {
            if (result.isSuccess()) {
                combined.getResults().put(result.getArticles().get(0).getSource(), result);
            }
        }

        combined.setTotalArticles(allArticles.size());
        combined.setSuccessCount(results.size());
        combined.setFailureCount((int) results.stream().filter(r -> !r.isSuccess()).count());

        log.info("合并结果: 成功 {} 个源, 失败 {} 个源, 总计 {} 篇文章",
                combined.getSuccessCount(), combined.getFailureCount(), combined.getTotalArticles());

        return combined;
    }

    /**
     * 获取所有采集器状态
     */
    public Map<String, FetcherStatus> getFetcherStatus() {
        return fetchers.stream()
                .collect(Collectors.toMap(
                        Fetcher::getSourceType,
                        this::getFetcherStatus
                ));
    }

    /**
     * 获取单个采集器状态
     */
    private FetcherStatus getFetcherStatus(Fetcher fetcher) {
        FetcherStatus status = new FetcherStatus();
        status.setName(fetcher.getName());
        status.setSourceType(fetcher.getSourceType());
        status.setAvailable(fetcher.isAvailable());
        status.setLastFetchTime(lastFetchTime.get(fetcher.getSourceType()));

        return status;
    }

    /**
     * 采集结果汇总
     */
    public static class CrawlResult {
        private Map<String, FetchResult> results = new ConcurrentHashMap<>();
        private int totalArticles;
        private int successCount;
        private int failureCount;

        // Getters and Setters
        public Map<String, FetchResult> getResults() {
            return results;
        }

        public void setResults(Map<String, FetchResult> results) {
            this.results = results;
        }

        public int getTotalArticles() {
            return totalArticles;
        }

        public void setTotalArticles(int totalArticles) {
            this.totalArticles = totalArticles;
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
    }

    /**
     * 采集器状态
     */
    public static class FetcherStatus {
        private String name;
        private String sourceType;
        private boolean available;
        private Long lastFetchTime;

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSourceType() {
            return sourceType;
        }

        public void setSourceType(String sourceType) {
            this.sourceType = sourceType;
        }

        public boolean isAvailable() {
            return available;
        }

        public void setAvailable(boolean available) {
            this.available = available;
        }

        public Long getLastFetchTime() {
            return lastFetchTime;
        }

        public void setLastFetchTime(Long lastFetchTime) {
            this.lastFetchTime = lastFetchTime;
        }
    }
}
