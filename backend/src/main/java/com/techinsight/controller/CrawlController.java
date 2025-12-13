package com.techinsight.controller;

import com.techinsight.common.Result;
import com.techinsight.crawler.CrawlerManager;
import com.techinsight.crawler.FetchResult;
import com.techinsight.crawler.filter.FilterManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * 采集任务 REST API 控制器
 *
 * @author TechInsight Team
 */
@Slf4j
@RestController
@RequestMapping("/crawl")
@RequiredArgsConstructor
@Tag(name = "数据采集", description = "采集任务相关 API")
public class CrawlController {

    private final CrawlerManager crawlerManager;
    private final FilterManager filterManager;

    @Operation(summary = "手动触发全平台采集")
    @PostMapping("/trigger")
    public Mono<Result<CrawlerManager.CrawlResult>> triggerAllCrawl() {
        log.info("手动触发全平台数据采集");
        return crawlerManager.crawlAll()
                .map(result -> Result.success("采集成功", result))
                .onErrorReturn(Result.error("采集失败"));
    }

    @Operation(summary = "触发指定平台采集")
    @PostMapping("/trigger/{sourceType}")
    public Mono<Result<CrawlerManager.CrawlResult>> triggerCrawlBySource(
            @Parameter(description = "数据源类型", required = true)
            @PathVariable String sourceType) {
        log.info("手动触发采集: {}", sourceType);
        return crawlerManager.crawlBySource(sourceType)
                .map(result -> Result.success("采集成功", result))
                .onErrorReturn(Result.error("采集失败"));
    }

    @Operation(summary = "获取采集器状态")
    @GetMapping("/status")
    public Mono<Result<Map<String, CrawlerManager.FetcherStatus>>> getCrawlerStatus() {
        log.info("获取采集器状态");
        Map<String, CrawlerManager.FetcherStatus> status = crawlerManager.getFetcherStatus();
        return Mono.just(Result.success("获取成功", status));
    }

    @Operation(summary = "测试单个采集器")
    @PostMapping("/test/{sourceType}")
    public Mono<Result<FetchResult>> testFetcher(
            @Parameter(description = "数据源类型", required = true)
            @PathVariable String sourceType) {
        log.info("测试采集器: {}", sourceType);
        return crawlerManager.crawlBySource(sourceType)
                .map(result -> {
                    FetchResult fetchResult = result.getResults().get(sourceType);
                    if (fetchResult != null) {
                        return Result.success("测试成功", fetchResult);
                    } else {
                        return Result.error("未找到采集器: " + sourceType);
                    }
                })
                .onErrorReturn(Result.error("测试失败"));
    }

    @Operation(summary = "获取过滤统计")
    @PostMapping("/filter/stats")
    public Mono<Result<FilterManager.FilterResult>> getFilterStats(
            @Parameter(description = "测试文章数据", required = true)
            @RequestBody FilterManager.FilterConfig config) {
        log.info("获取过滤统计");
        // 返回空结果，实际使用时需要传入真实文章数据
        FilterManager.FilterResult result = new FilterManager.FilterResult();
        return Mono.just(Result.success("获取成功", result));
    }

    @Operation(summary = "获取系统信息")
    @GetMapping("/info")
    public Mono<Result<SystemInfo>> getSystemInfo() {
        SystemInfo info = new SystemInfo();
        info.setVersion("1.0.0");
        info.setBuildTime("2024-01-01");
        info.setEnvironment("production");
        info.setFeatures(java.util.Arrays.asList("GitHub", "HackerNews", "Reddit", "RSS"));
        return Mono.just(Result.success("获取成功", info));
    }

    /**
     * 系统信息 DTO
     */
    public static class SystemInfo {
        private String version;
        private String buildTime;
        private String environment;
        private java.util.List<String> features;

        // Getters and Setters
        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getBuildTime() {
            return buildTime;
        }

        public void setBuildTime(String buildTime) {
            this.buildTime = buildTime;
        }

        public String getEnvironment() {
            return environment;
        }

        public void setEnvironment(String environment) {
            this.environment = environment;
        }

        public java.util.List<String> getFeatures() {
            return features;
        }

        public void setFeatures(java.util.List<String> features) {
            this.features = features;
        }
    }
}
