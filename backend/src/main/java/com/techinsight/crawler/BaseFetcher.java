package com.techinsight.crawler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 采集器基类
 *
 * @author TechInsight Team
 */
@Slf4j
public abstract class BaseFetcher implements Fetcher {

    protected final WebClient webClient;
    protected final String baseUrl;
    protected final String name;
    protected final String description;
    protected final String sourceType;

    protected BaseFetcher(String name, String description, String sourceType, String baseUrl) {
        this.name = name;
        this.description = description;
        this.sourceType = sourceType;
        this.baseUrl = baseUrl;
        this.webClient = WebClient.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(1024 * 1024)) // 1MB
                .build();
    }

    /**
     * 执行采集 - 模板方法
     */
    @Override
    public Mono<FetchResult> fetch() {
        LocalDateTime startTime = LocalDateTime.now();
        log.info("开始采集: {}", getName());

        return executeFetch()
                .timeout(Duration.ofSeconds(60)) // 60秒超时
                .doOnSuccess(result -> {
                    long duration = Duration.between(startTime, LocalDateTime.now()).toMillis();
                    result.setDurationMs(duration);
                    log.info("采集完成: {}, 耗时: {}ms, 采集数量: {}",
                            getName(), duration, result.getArticles().size());
                })
                .doOnError(error -> {
                    log.error("采集失败: {}", getName(), error);
                });
    }

    /**
     * 子类实现具体的采集逻辑
     */
    protected abstract Mono<FetchResult> executeFetch();

    /**
     * 构建查询参数
     */
    protected abstract String buildQueryParams();

    /**
     * 解析响应数据
     */
    protected abstract Mono<FetchResult> parseResponse(String responseBody);

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * HTTP GET 请求
     */
    protected Mono<String> get(String url) {
        log.debug("发起HTTP请求: {}", url);
        return webClient.get()
                .uri(url)
                .header("User-Agent", "TechInsightAI/1.0")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("HTTP请求失败: {}", url, error));
    }

    /**
     * 创建成功的采集结果
     */
    protected FetchResult createSuccessResult(FetchResult.FetchedArticle article) {
        return FetchResult.success(java.util.Collections.singletonList(article), 0);
    }

    /**
     * 创建失败的采集结果
     */
    protected FetchResult createFailureResult(String error) {
        return FetchResult.failure(error);
    }
}
