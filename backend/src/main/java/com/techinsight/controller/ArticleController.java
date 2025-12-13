package com.techinsight.controller;

import com.techinsight.common.Result;
import com.techinsight.domain.Article;
import com.techinsight.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 文章 REST API 控制器
 *
 * @author TechInsight Team
 */
@Slf4j
@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
@Tag(name = "文章管理", description = "文章相关 API")
public class ArticleController {

    private final ArticleService articleService;

    @Operation(summary = "获取今日文章列表")
    @GetMapping("/today")
    public Mono<Result<List<Article>>> getTodayArticles() {
        log.info("获取今日文章列表");
        return articleService.getTodayArticles()
                .map(articles -> Result.success("获取成功", articles))
                .onErrorReturn(Result.error("获取今日文章失败"));
    }

    @Operation(summary = "获取文章详情")
    @GetMapping("/{id}")
    public Mono<Result<Article>> getArticleById(
            @Parameter(description = "文章 ID", required = true)
            @PathVariable Long id) {
        log.info("获取文章详情: id={}", id);
        return articleService.getArticleById(id)
                .map(article -> {
                    if (article != null) {
                        return Result.success("获取成功", article);
                    } else {
                        return Result.notFound();
                    }
                })
                .onErrorReturn(Result.error("获取文章详情失败"));
    }

    @Operation(summary = "按分类查询文章")
    @GetMapping("/category/{category}")
    public Mono<Result<List<Article>>> getArticlesByCategory(
            @Parameter(description = "分类", required = true)
            @PathVariable String category) {
        log.info("按分类查询文章: {}", category);
        return articleService.getArticlesByCategory(category)
                .map(articles -> Result.success("获取成功", articles))
                .onErrorReturn(Result.error("获取分类文章失败"));
    }

    @Operation(summary = "搜索文章")
    @GetMapping("/search")
    public Mono<Result<List<Article>>> searchArticles(
            @Parameter(description = "关键词", required = true)
            @RequestParam String keyword) {
        log.info("搜索文章: {}", keyword);
        return articleService.searchArticles(keyword)
                .map(articles -> Result.success("搜索成功", articles))
                .onErrorReturn(Result.error("搜索文章失败"));
    }

    @Operation(summary = "获取最新文章")
    @GetMapping("/latest")
    public Mono<Result<List<Article>>> getLatestArticles() {
        log.info("获取最新文章");
        return articleService.getLatestArticles()
                .map(articles -> Result.success("获取成功", articles))
                .onErrorReturn(Result.error("获取最新文章失败"));
    }

    @Operation(summary = "按来源查询文章")
    @GetMapping("/source/{source}")
    public Mono<Result<List<Article>>> getArticlesBySource(
            @Parameter(description = "来源", required = true)
            @PathVariable String source) {
        log.info("按来源查询文章: {}", source);
        return articleService.getArticlesBySource(source)
                .collectList()
                .map(articles -> Result.success("获取成功", articles))
                .onErrorReturn(Result.error("获取来源文章失败"));
    }

    @Operation(summary = "获取文章统计信息")
    @GetMapping("/stats")
    public Mono<Result<ArticleService.ArticleStats>> getStats() {
        log.info("获取文章统计信息");
        return articleService.getStats()
                .map(stats -> Result.success("获取成功", stats))
                .onErrorReturn(Result.error("获取统计信息失败"));
    }

    @Operation(summary = "获取所有分类")
    @GetMapping("/categories")
    public Mono<Result<List<String>>> getCategories() {
        List<String> categories = List.of("AI", "自动驾驶", "嵌入式Linux", "其他");
        return Mono.just(Result.success("获取成功", categories));
    }

    @Operation(summary = "清理过期文章")
    @PostMapping("/cleanup")
    public Mono<Result<String>> cleanExpiredArticles() {
        log.info("清理过期文章");
        return articleService.cleanExpiredArticles()
                .then(Mono.just(Result.success("清理成功")))
                .onErrorReturn(Result.error("清理过期文章失败"));
    }

    @Operation(summary = "手动更新文章摘要")
    @PutMapping("/{id}/summary")
    public Mono<Result<String>> updateArticleSummary(
            @Parameter(description = "文章 ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "摘要", required = true)
            @RequestParam String summary,
            @Parameter(description = "分类", required = true)
            @RequestParam String category,
            @Parameter(description = "关键词", required = true)
            @RequestParam String keywords,
            @Parameter(description = "深度级别", required = true)
            @RequestParam String depthLevel) {
        log.info("更新文章摘要: id={}, category={}", id, category);
        return articleService.updateArticleSummary(id, summary, category, keywords, depthLevel)
                .then(Mono.just(Result.success("更新成功")))
                .onErrorReturn(Result.error("更新文章摘要失败"));
    }
}
