package com.techinsight.service.impl;

import com.techinsight.domain.Article;
import com.techinsight.repository.ArticleRepository;
import com.techinsight.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Article Service 实现类
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;

    @Override
    @Cacheable(value = "articles", key = "'today'")
    public Mono<List<Article>> getTodayArticles() {
        log.debug("获取今日文章列表");
        return Mono.fromCallable(() -> articleRepository.findTodayArticles())
                .doOnSuccess(articles -> log.debug("获取到 {} 篇今日文章", articles.size()))
                .doOnError(e -> log.error("获取今日文章失败", e));
    }

    @Override
    @Cacheable(value = "articles", key = "'category:' + #category")
    public Mono<List<Article>> getArticlesByCategory(String category) {
        log.debug("按分类获取文章: {}", category);
        return Mono.fromCallable(() -> articleRepository.findByCategory(category))
                .doOnSuccess(articles -> log.debug("获取到 {} 篇 {} 类文章", articles.size(), category))
                .doOnError(e -> log.error("获取分类文章失败: {}", category, e));
    }

    @Override
    @Cacheable(value = "articles", key = "'search:' + #keyword")
    public Mono<List<Article>> searchArticles(String keyword) {
        log.debug("搜索文章: {}", keyword);
        return Mono.fromCallable(() -> articleRepository.searchByKeyword(keyword))
                .doOnSuccess(articles -> log.debug("搜索到 {} 篇相关文章", articles.size()))
                .doOnError(e -> log.error("搜索文章失败", e));
    }

    @Override
    public Mono<Article> getArticleById(Long id) {
        log.debug("获取文章详情: id={}", id);
        return Mono.fromCallable(() -> articleRepository.getById(id))
                .doOnSuccess(article -> {
                    if (article != null) {
                        log.debug("获取文章成功: {}", article.getTitle());
                    } else {
                        log.warn("文章不存在: id={}", id);
                    }
                })
                .doOnError(e -> log.error("获取文章详情失败: id={}", id, e));
    }

    @Override
    public Flux<Article> batchSaveArticles(List<Article> articles) {
        if (articles == null || articles.isEmpty()) {
            log.warn("批量保存文章列表为空");
            return Flux.empty();
        }

        log.info("开始批量保存 {} 篇文章", articles.size());
        return Flux.fromIterable(articles)
                .concatMap(article -> Mono.fromCallable(() -> {
                    try {
                        // 检查是否已存在
                        if (!articleRepository.existsByUrl(article.getUrl())) {
                            articleRepository.save(article);
                            log.debug("保存文章成功: {}", article.getTitle());
                            return article;
                        } else {
                            log.debug("文章已存在，跳过: {}", article.getTitle());
                            return null;
                        }
                    } catch (Exception e) {
                        log.error("保存文章失败: {}", article.getTitle(), e);
                        throw new RuntimeException(e);
                    }
                }))
                .doOnComplete(() -> log.info("批量保存文章完成"))
                .doOnError(e -> log.error("批量保存文章失败", e));
    }

    @Override
    @CacheEvict(value = "articles", allEntries = true)
    public Mono<Void> updateArticleSummary(Long id, String summary, String category,
                                           String keywords, String depthLevel) {
        log.debug("更新文章摘要: id={}, category={}", id, category);
        return Mono.fromRunnable(() -> {
            try {
                articleRepository.updateArticleSummary(id, summary, category, keywords, depthLevel);
                log.info("文章摘要更新成功: id={}", id);
            } catch (Exception e) {
                log.error("更新文章摘要失败: id={}", id, e);
                throw new RuntimeException(e);
            }
        }).then();
    }

    @Override
    public Mono<Boolean> existsByUrl(String url) {
        log.debug("检查文章是否存在: {}", url);
        return Mono.fromCallable(() -> articleRepository.existsByUrl(url))
                .doOnError(e -> log.error("检查文章存在性失败", e));
    }

    @Override
    @Cacheable(value = "stats", key = "'article'")
    public Mono<ArticleService.ArticleStats> getStats() {
        log.debug("获取文章统计信息");
        return Mono.fromCallable(() -> {
            ArticleService.ArticleStats stats = new ArticleService.ArticleStats();

            try {
                stats.setTodayCount(articleRepository.countTodayArticles());
                stats.setAiCount(articleRepository.countByCategory("AI"));
                stats.setAutonomousDrivingCount(articleRepository.countByCategory("自动驾驶"));
                stats.setEmbeddedLinuxCount(articleRepository.countByCategory("嵌入式Linux"));

                List<Article> latest = articleRepository.findLatestArticles();
                if (!latest.isEmpty()) {
                    stats.setLastUpdateTime(latest.get(0).getCreateTime());
                }

                log.debug("统计信息: 今日={}, AI={}, 自动驾驶={}, 嵌入式Linux={}",
                        stats.getTodayCount(), stats.getAiCount(),
                        stats.getAutonomousDrivingCount(), stats.getEmbeddedLinuxCount());

            } catch (Exception e) {
                log.error("获取统计信息失败", e);
                throw new RuntimeException(e);
            }

            return stats;
        }).doOnError(e -> log.error("获取统计信息失败", e));
    }

    @Override
    @CacheEvict(value = "articles", allEntries = true)
    public Mono<Void> cleanExpiredArticles() {
        log.info("开始清理过期文章");
        return Mono.fromRunnable(() -> {
            try {
                articleRepository.deleteExpiredArticles();
                log.info("清理过期文章完成");
            } catch (Exception e) {
                log.error("清理过期文章失败", e);
                throw new RuntimeException(e);
            }
        }).then();
    }

    @Override
    @Cacheable(value = "articles", key = "'latest'")
    public Mono<List<Article>> getLatestArticles() {
        log.debug("获取最新文章");
        return Mono.fromCallable(() -> articleRepository.findLatestArticles())
                .doOnSuccess(articles -> log.debug("获取到 {} 篇最新文章", articles.size()))
                .doOnError(e -> log.error("获取最新文章失败", e));
    }

    @Override
    public Flux<Article> getArticlesBySource(String source) {
        log.debug("按来源获取文章: {}", source);
        return Flux.fromIterable(() ->
                articleRepository.findBySource(source).iterator())
                .doOnComplete(() -> log.debug("按来源获取文章完成: {}", source))
                .doOnError(e -> log.error("按来源获取文章失败: {}", source, e));
    }
}
