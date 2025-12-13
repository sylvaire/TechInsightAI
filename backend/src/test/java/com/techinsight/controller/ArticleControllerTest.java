package com.techinsight.controller;

import com.techinsight.domain.Article;
import com.techinsight.service.ArticleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * ArticleController 集成测试
 *
 * @author TechInsight Team
 */
@WebFluxTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ArticleService articleService;

    private Article testArticle1;
    private Article testArticle2;

    @BeforeEach
    void setUp() {
        testArticle1 = Article.builder()
                .id(1L)
                .title("Test Article 1")
                .summary("This is test article 1")
                .category("AI")
                .source("github")
                .url("https://github.com/test1")
                .publishTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .build();

        testArticle2 = Article.builder()
                .id(2L)
                .title("Test Article 2")
                .summary("This is test article 2")
                .category("自动驾驶")
                .source("hackernews")
                .url("https://news.ycombinator.com/test2")
                .publishTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetTodayArticles() {
        // 准备测试数据
        when(articleService.getTodayArticles())
                .thenReturn(Flux.fromIterable(Arrays.asList(testArticle1, testArticle2)));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/today")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(2);
    }

    @Test
    void testGetArticleById() {
        // 准备测试数据
        when(articleService.getArticleById(1L))
                .thenReturn(Mono.just(testArticle1));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.id").isEqualTo(1)
                .jsonPath("$.data.title").isEqualTo("Test Article 1");
    }

    @Test
    void testGetArticleById_NotFound() {
        // 准备测试数据
        when(articleService.getArticleById(999L))
                .thenReturn(Mono.empty());

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testGetArticlesByCategory() {
        // 准备测试数据
        when(articleService.getArticlesByCategory("AI"))
                .thenReturn(Flux.just(testArticle1));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/category/AI")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(1);
    }

    @Test
    void testSearchArticles() {
        // 准备测试数据
        when(articleService.searchArticles("GPT"))
                .thenReturn(Flux.just(testArticle1));

        // 执行测试
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/articles/search")
                        .queryParam("keyword", "GPT")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(1);
    }

    @Test
    void testGetLatestArticles() {
        // 准备测试数据
        when(articleService.getLatestArticles(10))
                .thenReturn(Flux.fromIterable(Arrays.asList(testArticle1, testArticle2)));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/latest?size=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(2);
    }

    @Test
    void testGetArticlesBySource() {
        // 准备测试数据
        when(articleService.getArticlesBySource("github"))
                .thenReturn(Flux.just(testArticle1));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/source/github")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(1);
    }

    @Test
    void testGetStats() {
        // 准备测试数据
        ArticleStats stats = ArticleStats.builder()
                .todayCount(10)
                .aiCount(5)
                .autonomousDrivingCount(3)
                .embeddedLinuxCount(2)
                .totalCount(100)
                .build();

        when(articleService.getStats())
                .thenReturn(Mono.just(stats));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/stats")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data.todayCount").isEqualTo(10)
                .jsonPath("$.data.aiCount").isEqualTo(5);
    }

    @Test
    void testGetCategories() {
        // 准备测试数据
        when(articleService.getCategories())
                .thenReturn(Flux.fromIterable(Arrays.asList("AI", "自动驾驶", "嵌入式Linux")));

        // 执行测试
        webTestClient.get()
                .uri("/api/articles/categories")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data").isArray()
                .jsonPath("$.data.length()").isEqualTo(3);
    }

    @Test
    void testCleanupArticles() {
        // 准备测试数据
        when(articleService.cleanExpiredArticles())
                .thenReturn(Mono.just(5L));

        // 执行测试
        webTestClient.post()
                .uri("/api/articles/cleanup")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200);
    }

    @Test
    void testUpdateArticleSummary() {
        // 准备测试数据
        String summary = "Updated summary";
        when(articleService.updateArticleSummary(1L, summary))
                .thenReturn(Mono.just(testArticle1));

        // 执行测试
        webTestClient.put()
                .uri("/api/articles/1/summary")
                .bodyValue(summary)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200);
    }

    @Test
    void testSearchWithInvalidKeyword() {
        // 执行测试 - 空的关键词应该被拒绝
        webTestClient.get()
                .uri("/api/articles/search")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
