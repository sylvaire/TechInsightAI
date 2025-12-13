package com.techinsight.crawler.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techinsight.crawler.BaseFetcher;
import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * GitHub Trending 采集器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class GitHubFetcher extends BaseFetcher {

    private static final String GITHUB_API_URL = "https://api.github.com";
    private final ObjectMapper objectMapper;

    @Value("${techinsight.github.token:}")
    private String githubToken;

    @Value("${techinsight.github.trending-since-days:1}")
    private int trendingSinceDays;

    public GitHubFetcher() {
        super("GitHub Trending", "GitHub 热门项目采集器", "github", GITHUB_API_URL);
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected Mono<FetchResult> executeFetch() {
        // 获取今天的 trending repositories
        String url = buildTrendingUrl();
        log.debug("GitHub API URL: {}", url);

        return get(url)
                .flatMap(this::parseResponse)
                .onErrorResume(e -> {
                    log.error("GitHub 采集失败", e);
                    return Mono.just(createFailureResult("GitHub API 请求失败: " + e.getMessage()));
                });
    }

    private String buildTrendingUrl() {
        return UriComponentsBuilder.fromHttpUrl(GITHUB_API_URL)
                .path("/search/repositories")
                .queryParam("q", "created:>=" + getDateSince())
                .queryParam("sort", "stars")
                .queryParam("order", "desc")
                .queryParam("per_page", "50")
                .build()
                .toUriString();
    }

    private String getDateSince() {
        return LocalDateTime.now()
                .minusDays(trendingSinceDays)
                .format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    @Override
    protected Mono<FetchResult> parseResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode items = root.get("items");

            if (items == null || !items.isArray()) {
                return Mono.just(createFailureResult("GitHub API 响应格式错误"));
            }

            List<FetchResult.FetchedArticle> articles = new ArrayList<>();
            for (JsonNode item : items) {
                FetchResult.FetchedArticle article = parseRepository(item);
                if (article != null) {
                    articles.add(article);
                }
            }

            log.debug("解析到 {} 个 GitHub 项目", articles.size());
            return Mono.just(FetchResult.success(articles, 0));

        } catch (Exception e) {
            log.error("GitHub 响应解析失败", e);
            return Mono.just(createFailureResult("响应解析失败: " + e.getMessage()));
        }
    }

    private FetchResult.FetchedArticle parseRepository(JsonNode repo) {
        try {
            FetchResult.FetchedArticle article = new FetchResult.FetchedArticle();

            // 标题和描述
            String name = getText(repo, "name");
            String description = getText(repo, "description");
            article.setTitle(name + (description != null ? " - " + description : ""));

            // URL
            String htmlUrl = getText(repo, "html_url");
            article.setUrl(htmlUrl);

            // 作者
            String owner = getText(repo.path("owner"), "login");
            article.setAuthor(owner);

            // 发布时间
            String createdAt = getText(repo, "created_at");
            if (createdAt != null) {
                try {
                    article.setPublishTime(LocalDateTime.parse(createdAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                } catch (Exception e) {
                    log.debug("时间解析失败: {}", createdAt, e);
                }
            }

            // 来源
            article.setSource("github");

            // 评分（stars）
            Integer stars = getInt(repo, "stargazers_count");
            article.setScore(stars);

            // 元数据
            java.util.Map<String, Object> metadata = new java.util.HashMap<>();
            metadata.put("language", getText(repo, "language"));
            metadata.put("stars", stars);
            metadata.put("forks", getInt(repo, "forks_count"));
            metadata.put("open_issues", getInt(repo, "open_issues_count"));
            metadata.put("license", getText(repo.path("license"), "name"));
            article.setMetadata(metadata);

            return article;

        } catch (Exception e) {
            log.error("解析 GitHub 项目失败", e);
            return null;
        }
    }

    private String getText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asText() : null;
    }

    private Integer getInt(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asInt() : null;
    }

    @Override
    public String buildQueryParams() {
        return "since=" + getDateSince();
    }
}
