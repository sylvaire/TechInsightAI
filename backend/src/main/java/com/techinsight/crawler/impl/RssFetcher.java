package com.techinsight.crawler.impl;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import com.techinsight.crawler.BaseFetcher;
import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * RSS 订阅源采集器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class RssFetcher extends BaseFetcher {

    @Value("#{'${techinsight.rss.sources:}'.split(',')}")
    private List<String> rssSources;

    public RssFetcher() {
        super("RSS", "RSS 订阅源采集器", "rss", "");
        this.rssSources = List.of(); // 默认空列表，从配置读取
    }

    @Override
    protected Mono<FetchResult> executeFetch() {
        if (rssSources == null || rssSources.isEmpty()) {
            log.warn("未配置 RSS 源");
            return Mono.just(FetchResult.success(List.of(), 0));
        }

        log.info("开始采集 {} 个 RSS 源", rssSources.size());

        // 并行采集所有 RSS 源
        return Flux.fromIterable(rssSources)
                .flatMap(this::fetchSingleSource, 5) // 最多5个并发
                .collectList()
                .map(this::combineResults)
                .onErrorResume(e -> {
                    log.error("RSS 采集失败", e);
                    return Mono.just(createFailureResult("RSS 采集失败: " + e.getMessage()));
                });
    }

    private Mono<FetchResult> fetchSingleSource(String sourceUrl) {
        return Mono.fromCallable(() -> {
                    try {
                        log.debug("正在采集 RSS: {}", sourceUrl);
                        URL url = new URL(sourceUrl);
                        SyndFeedInput input = new SyndFeedInput();
                        SyndFeed feed = input.build(new XmlReader(url));

                        List<FetchResult.FetchedArticle> articles = new ArrayList<>();
                        for (SyndEntry entry : feed.getEntries()) {
                            FetchResult.FetchedArticle article = parseEntry(entry, sourceUrl);
                            if (article != null) {
                                articles.add(article);
                            }
                        }

                        log.debug("RSS 源 {} 采集到 {} 篇文章", sourceUrl, articles.size());
                        return FetchResult.success(articles, 0);

                    } catch (Exception e) {
                        log.error("RSS 采集失败: {}", sourceUrl, e);
                        return FetchResult.failure(sourceUrl + ": " + e.getMessage());
                    }
                })
                .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic());
    }

    private FetchResult.FetchedArticle parseEntry(SyndEntry entry, String sourceUrl) {
        try {
            FetchResult.FetchedArticle article = new FetchResult.FetchedArticle();

            // 标题
            String title = entry.getTitle();
            article.setTitle(title != null ? title : "无标题");

            // URL
            String link = entry.getLink();
            if (link == null || link.isEmpty()) {
                log.debug("跳过没有链接的 RSS 条目: {}", title);
                return null;
            }
            article.setUrl(link);

            // 作者
            String author = entry.getAuthor();
            if (author == null || author.isEmpty()) {
                author = entry.getSource() != null ? entry.getSource().getValue() : "未知";
            }
            article.setAuthor(author);

            // 发布时间
            if (entry.getPublishedDate() != null) {
                article.setPublishTime(LocalDateTime.ofInstant(
                        entry.getPublishedDate().toInstant(), ZoneId.systemDefault()));
            } else if (entry.getUpdatedDate() != null) {
                article.setPublishTime(LocalDateTime.ofInstant(
                        entry.getUpdatedDate().toInstant(), ZoneId.systemDefault()));
            }

            // 来源
            String sourceName = extractSourceName(sourceUrl);
            article.setSource("rss:" + sourceName);

            // 描述
            String description = entry.getDescription() != null ?
                    entry.getDescription().getValue() : null;
            if (description != null) {
                // 去除 HTML 标签
                description = description.replaceAll("<[^>]*>", "").trim();
                if (description.length() > 500) {
                    description = description.substring(0, 500) + "...";
                }
            }

            // 元数据
            java.util.Map<String, Object> metadata = new java.util.HashMap<>();
            metadata.put("feed_title", entry.getSource() != null ? entry.getSource().getValue() : "");
            metadata.put("feed_url", sourceUrl);
            metadata.put("categories", entry.getCategories());
            metadata.put("guid", entry.getUri());
            article.setMetadata(metadata);

            return article;

        } catch (Exception e) {
            log.error("解析 RSS 条目失败", e);
            return null;
        }
    }

    private String extractSourceName(String sourceUrl) {
        try {
            URL url = new URL(sourceUrl);
            String host = url.getHost();
            // 提取域名作为源名称
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            return host;
        } catch (Exception e) {
            return sourceUrl;
        }
    }

    private FetchResult combineResults(List<FetchResult> results) {
        List<FetchResult.FetchedArticle> allArticles = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (FetchResult result : results) {
            if (result.isSuccess()) {
                allArticles.addAll(result.getArticles());
                successCount += result.getArticles().size();
            } else {
                failureCount++;
            }
        }

        log.info("RSS 采集完成: 总计 {} 篇, 成功 {} 篇, 失败 {} 篇",
                allArticles.size(), successCount, failureCount);

        return FetchResult.success(allArticles, 0);
    }

    @Override
    protected String buildQueryParams() {
        return "sources=" + (rssSources != null ? rssSources.size() : 0);
    }

    @Override
    protected Mono<FetchResult> parseResponse(String responseBody) {
        // RSS 采集器不使用这个方法
        return Mono.just(FetchResult.success(List.of(), 0));
    }
}
