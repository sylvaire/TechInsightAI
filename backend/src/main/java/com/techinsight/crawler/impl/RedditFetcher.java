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

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Reddit 采集器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class RedditFetcher extends BaseFetcher {

    private static final String REDDIT_API_URL = "https://www.reddit.com";
    private final ObjectMapper objectMapper;

    // 目标 subreddit 列表
    private static final List<String> TARGET_SUBREDDITS = List.of(
            "MachineLearning",
            "artificial",
            "autonomous",
            "EmbeddedSystems",
            "Linux"
    );

    @Value("${techinsight.reddit.client-id:}")
    private String clientId;

    @Value("${techinsight.reddit.client-secret:}")
    private String clientSecret;

    @Value("${techinsight.reddit.user-agent:TechInsightAI/1.0}")
    private String userAgent;

    public RedditFetcher() {
        super("Reddit", "Reddit 技术社区采集器", "reddit", REDDIT_API_URL);
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected Mono<FetchResult> executeFetch() {
        // 遍历所有目标 subreddit
        List<Mono<FetchResult>> fetchMonos = new ArrayList<>();

        for (String subreddit : TARGET_SUBREDDITS) {
            fetchMonos.add(fetchSubreddit(subreddit));
        }

        // 合并所有结果
        return Mono.zip(fetchMonos, results -> {
                    List<FetchResult.FetchedArticle> allArticles = new ArrayList<>();
                    int totalCount = 0;

                    for (Object result : results) {
                        if (result instanceof FetchResult) {
                            FetchResult fetchResult = (FetchResult) result;
                            allArticles.addAll(fetchResult.getArticles());
                            totalCount += fetchResult.getArticles().size();
                        }
                    }

                    return FetchResult.success(allArticles, 0);
                })
                .onErrorResume(e -> {
                    log.error("Reddit 采集失败", e);
                    return Mono.just(createFailureResult("Reddit 采集失败: " + e.getMessage()));
                });
    }

    private Mono<FetchResult> fetchSubreddit(String subreddit) {
        String url = buildSubredditUrl(subreddit);
        log.debug("Reddit Subreddit URL: r/{} -> {}", subreddit, url);

        return get(url)
                .flatMap(response -> parseSubredditResponse(subreddit, response))
                .onErrorResume(e -> {
                    log.warn("Subreddit 采集失败: r/{}", subreddit, e);
                    return Mono.just(FetchResult.success(List.of(), 0));
                });
    }

    private String buildSubredditUrl(String subreddit) {
        return UriComponentsBuilder.fromHttpUrl(REDDIT_API_URL)
                .path("/r/" + subreddit + "/hot.json")
                .queryParam("limit", "50")
                .queryParam("t", "day") // 今天
                .build()
                .toUriString();
    }

    private Mono<FetchResult> parseSubredditResponse(String subreddit, String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode data = root.get("data");
            JsonNode children = data.get("children");

            if (children == null || !children.isArray()) {
                return Mono.just(createFailureResult("Reddit API 响应格式错误"));
            }

            List<FetchResult.FetchedArticle> articles = new ArrayList<>();
            for (JsonNode child : children) {
                JsonNode post = child.get("data");
                FetchResult.FetchedArticle article = parsePost(subreddit, post);
                if (article != null) {
                    articles.add(article);
                }
            }

            log.debug("r/{} 解析到 {} 篇文章", subreddit, articles.size());
            return Mono.just(FetchResult.success(articles, 0));

        } catch (Exception e) {
            log.error("Reddit 响应解析失败: r/{}", subreddit, e);
            return Mono.just(createFailureResult("响应解析失败: " + e.getMessage()));
        }
    }

    private FetchResult.FetchedArticle parsePost(String subreddit, JsonNode post) {
        try {
            // 跳过粘性帖子和置顶帖子
            if (post.get("stickied").asBoolean()) {
                return null;
            }

            FetchResult.FetchedArticle article = new FetchResult.FetchedArticle();

            // 标题
            String title = getText(post, "title");
            article.setTitle(title != null ? title : "无标题");

            // URL - 使用外部链接或 Reddit 链接
            String url = getText(post, "url");
            String permalink = getText(post, "permalink");

            if (url != null && !url.startsWith("/r/")) {
                article.setUrl(url);
            } else {
                article.setUrl(REDDIT_API_URL + permalink);
            }

            // 作者
            String author = getText(post, "author");
            article.setAuthor(author != null ? "u/" + author : "匿名");

            // 发布时间
            long createdUtc = post.get("created_utc").asLong();
            article.setPublishTime(LocalDateTime.ofInstant(
                    Instant.ofEpochSecond(createdUtc), ZoneId.systemDefault()));

            // 来源
            article.setSource("reddit:" + subreddit);

            // 评分（upvotes）
            Integer score = getInt(post, "score");
            article.setScore(score);

            // 评论数
            Integer numComments = getInt(post, "num_comments");
            article.setCommentCount(numComments);

            // 元数据
            java.util.Map<String, Object> metadata = new java.util.HashMap<>();
            metadata.put("subreddit", subreddit);
            metadata.put("score", score);
            metadata.put("upvote_ratio", post.get("upvote_ratio").asDouble());
            metadata.put("num_comments", numComments);
            metadata.put("gilded", getInt(post, "gilded"));
            metadata.put("is_self", post.get("is_self").asBoolean());
            metadata.put("is_video", post.get("is_video").asBoolean());
            article.setMetadata(metadata);

            return article;

        } catch (Exception e) {
            log.error("解析 Reddit 帖子失败", e);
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
        return "subreddits=" + String.join(",", TARGET_SUBREDDITS);
    }

    @Override
    protected Mono<FetchResult> parseResponse(String responseBody) {
        // Reddit 使用自定义解析，这里返回空结果
        return Mono.just(FetchResult.success(List.of(), 0));
    }

    @Override
    public boolean isAvailable() {
        // Reddit API 不需要认证也可以访问，但有限制
        return true;
    }
}
