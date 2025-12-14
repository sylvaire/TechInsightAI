package com.techinsight.crawler.filter;

import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 去重过滤器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class DeduplicationFilter {

    /**
     * 按 URL 去重
     */
    public List<FetchResult.FetchedArticle> deduplicateByUrl(List<FetchResult.FetchedArticle> articles) {
        if (articles == null || articles.isEmpty()) {
            return List.of();
        }

        log.debug("URL 去重前: {} 篇文章", articles.size());

        Set<String> seenUrls = new HashSet<>();
        Set<String> duplicateUrls = new HashSet<>();

        List<FetchResult.FetchedArticle> deduplicated = articles.stream()
                .filter(article -> {
                    String url = normalizeUrl(article.getUrl());
                    if (url == null || url.isEmpty()) {
                        log.debug("跳过空 URL 文章: {}", article.getTitle());
                        return false;
                    }

                    if (seenUrls.contains(url)) {
                        log.debug("发现重复 URL: {}", url);
                        duplicateUrls.add(url);
                        return false;
                    }

                    seenUrls.add(url);
                    return true;
                })
                .collect(Collectors.toList());

        log.debug("URL 去重完成: {} -> {} (移除 {} 个重复)",
                articles.size(), deduplicated.size(), duplicateUrls.size());

        if (!duplicateUrls.isEmpty()) {
            log.debug("重复的 URL: {}", duplicateUrls);
        }

        return deduplicated;
    }

    /**
     * 按标题去重
     */
    public List<FetchResult.FetchedArticle> deduplicateByTitle(List<FetchResult.FetchedArticle> articles) {
        if (articles == null || articles.isEmpty()) {
            return List.of();
        }

        log.debug("标题去重前: {} 篇文章", articles.size());

        Set<String> seenTitles = new HashSet<>();
        Set<String> duplicateTitles = new HashSet<>();

        List<FetchResult.FetchedArticle> deduplicated = articles.stream()
                .filter(article -> {
                    String title = normalizeTitle(article.getTitle());
                    if (title == null || title.isEmpty()) {
                        log.debug("跳过空标题文章");
                        return false;
                    }

                    if (seenTitles.contains(title)) {
                        log.debug("发现重复标题: {}", title);
                        duplicateTitles.add(title);
                        return false;
                    }

                    seenTitles.add(title);
                    return true;
                })
                .collect(Collectors.toList());

        log.debug("标题去重完成: {} -> {} (移除 {} 个重复)",
                articles.size(), deduplicated.size(), duplicateTitles.size());

        return deduplicated;
    }

    /**
     * 综合去重（URL + 标题）
     */
    public List<FetchResult.FetchedArticle> deduplicate(List<FetchResult.FetchedArticle> articles) {
        if (articles == null || articles.isEmpty()) {
            return List.of();
        }

        log.debug("综合去重前: {} 篇文章", articles.size());

        Set<String> seenUrls = new HashSet<>();
        Set<String> seenTitles = new HashSet<>();
        java.util.concurrent.atomic.AtomicInteger duplicateCount = new java.util.concurrent.atomic.AtomicInteger(0);

        List<FetchResult.FetchedArticle> deduplicated = articles.stream()
                .filter(article -> {
                    String url = normalizeUrl(article.getUrl());
                    String title = normalizeTitle(article.getTitle());

                    boolean isDuplicate = false;

                    // URL 去重
                    if (url != null && !url.isEmpty()) {
                        if (seenUrls.contains(url)) {
                            isDuplicate = true;
                        } else {
                            seenUrls.add(url);
                        }
                    }

                    // 标题去重
                    if (!isDuplicate && title != null && !title.isEmpty()) {
                        if (seenTitles.contains(title)) {
                            isDuplicate = true;
                        } else {
                            seenTitles.add(title);
                        }
                    }

                    if (isDuplicate) {
                        duplicateCount.incrementAndGet();
                        log.debug("发现重复文章: {}", title);
                    }

                    return !isDuplicate;
                })
                .collect(Collectors.toList());

        log.debug("综合去重完成: {} -> {} (移除 {} 个重复)",
                articles.size(), deduplicated.size(), duplicateCount.get());

        return deduplicated;
    }

    /**
     * 标准化 URL
     */
    private String normalizeUrl(String url) {
        if (url == null) {
            return null;
        }

        String normalized = url.trim();

        // 移除 URL 末尾的斜杠
        if (normalized.endsWith("/") && normalized.length() > 1) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        // 转换为小写
        normalized = normalized.toLowerCase();

        // 移除常见的 UTM 参数
        normalized = normalized.replaceAll("\\?utm_[^&]*", "");
        normalized = normalized.replaceAll("&utm_[^&]*", "");

        return normalized;
    }

    /**
     * 标准化标题
     */
    private String normalizeTitle(String title) {
        if (title == null) {
            return null;
        }

        String normalized = title.trim().toLowerCase();

        // 移除多余的空格
        normalized = normalized.replaceAll("\\s+", " ");

        // 移除特殊字符
        normalized = normalized.replaceAll("[^a-z0-9\\s]", "");

        return normalized;
    }

    /**
     * 检查两个 URL 是否相似（用于检测重定向）
     */
    public boolean isSimilarUrl(String url1, String url2) {
        String normalized1 = normalizeUrl(url1);
        String normalized2 = normalizeUrl(url2);

        if (normalized1 == null || normalized2 == null) {
            return false;
        }

        // 直接比较
        if (normalized1.equals(normalized2)) {
            return true;
        }

        // 提取域名比较
        String domain1 = extractDomain(normalized1);
        String domain2 = extractDomain(normalized2);

        return domain1.equals(domain2);
    }

    /**
     * 提取域名
     */
    private String extractDomain(String url) {
        try {
            if (url.startsWith("http://")) {
                url = url.substring(7);
            } else if (url.startsWith("https://")) {
                url = url.substring(8);
            }

            int slashIndex = url.indexOf('/');
            if (slashIndex != -1) {
                url = url.substring(0, slashIndex);
            }

            return url;
        } catch (Exception e) {
            return url;
        }
    }
}
