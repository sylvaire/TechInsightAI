package com.techinsight.crawler.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techinsight.crawler.BaseFetcher;
import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Hacker News 采集器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class HackerNewsFetcher extends BaseFetcher {

    private static final String HN_API_URL = "https://hn.algolia.com/api/v1";
    private final ObjectMapper objectMapper;

    @Value("${techinsight.hackernews.api-url:https://hn.algolia.com/api/v1}")
    private String apiUrl;

    public HackerNewsFetcher() {
        super("Hacker News", "Hacker News 热门话题采集器", "hackernews", HN_API_URL);
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected Mono<FetchResult> executeFetch() {
        String url = buildSearchUrl();
        log.debug("HackerNews API URL: {}", url);

        return get(url)
                .flatMap(this::parseResponse)
                .onErrorResume(e -> {
                    log.error("HackerNews 采集失败", e);
                    return Mono.just(createFailureResult("HackerNews API 请求失败: " + e.getMessage()));
                });
    }

    private String buildSearchUrl() {
        // 获取最近24小时的文章
        String since = LocalDateTime.now()
                .minusDays(1)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));

        return UriComponentsBuilder.fromHttpUrl(apiUrl)
                .path("/search")
                .queryParam("tags", "story")
                .queryParam("numericFilters", "created_at_i>=" + getTimestamp(since))
                .queryParam("hitsPerPage", "50")
                .build()
                .toUriString();
    }

    private long getTimestamp(String dateTimeStr) {
        try {
            LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"));
            return dateTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() / 1000;
        } catch (Exception e) {
            log.debug("时间戳转换失败: {}", dateTimeStr, e);
            return System.currentTimeMillis() / 1000;
        }
    }

    @Override
    protected Mono<FetchResult> parseResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode hits = root.get("hits");

            if (hits == null || !hits.isArray()) {
                return Mono.just(createFailureResult("HackerNews API 响应格式错误"));
            }

            List<FetchResult.FetchedArticle> articles = new ArrayList<>();
            for (JsonNode hit : hits) {
                FetchResult.FetchedArticle article = parseStory(hit);
                if (article != null) {
                    articles.add(article);
                }
            }

            log.debug("解析到 {} 个 HackerNews 文章", articles.size());
            return Mono.just(FetchResult.success(articles, 0));

        } catch (Exception e) {
            log.error("HackerNews 响应解析失败", e);
            return Mono.just(createFailureResult("响应解析失败: " + e.getMessage()));
        }
    }

    private FetchResult.FetchedArticle parseStory(JsonNode story) {
        try {
            FetchResult.FetchedArticle article = new FetchResult.FetchedArticle();

            // 标题
            String title = getText(story, "title");
            article.setTitle(title != null ? title : "无标题");

            // URL - 如果没有外部链接，使用 HN 内部链接
            String url = getText(story, "url");
            if (url == null || url.isEmpty()) {
                long objectId = getLong(story, "objectID");
                url = "https://news.ycombinator.com/item?id=" + objectId;
            }
            article.setUrl(url);

            // 作者
            String author = getText(story, "author");
            article.setAuthor(author != null ? author : "匿名");

            // 发布时间
            String createdAt = getText(story, "created_at");
            if (createdAt != null) {
                try {
                    article.setPublishTime(LocalDateTime.parse(createdAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                } catch (Exception e) {
                    log.debug("时间解析失败: {}", createdAt, e);
                }
            }

            // 来源
            article.setSource("hackernews");

            // 评分（points）
            Integer points = getInt(story, "points");
            article.setScore(points);

            // 评论数
            Integer numComments = getInt(story, "num_comments");
            article.setCommentCount(numComments);

            // 元数据
            java.util.Map<String, Object> metadata = new java.util.HashMap<>();
            metadata.put("object_id", getLong(story, "objectID"));
            metadata.put("points", points);
            metadata.put("num_comments", numComments);
            metadata.put("parent_id", getLong(story, "parent_id"));
            article.setMetadata(metadata);

            return article;

        } catch (Exception e) {
            log.error("解析 HackerNews 故事失败", e);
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

    private Long getLong(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null ? value.asLong() : null;
    }

    @Override
    public String buildQueryParams() {
        return "since=" + LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
