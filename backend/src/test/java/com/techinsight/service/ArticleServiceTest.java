package com.techinsight.service;

import com.techinsight.domain.Article;
import com.techinsight.repository.ArticleRepository;
import com.techinsight.service.impl.ArticleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * ArticleService 单元测试
 *
 * @author TechInsight Team
 */
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        articleService = new ArticleServiceImpl(articleRepository);
    }

    @Test
    void testGetTodayArticles() {
        // 准备测试数据
        List<Article> articles = createTestArticles();
        when(articleRepository.findTodayArticles()).thenReturn(articles);

        // 执行测试
        StepVerifier.create(articleService.getTodayArticles())
                .expectNext(articles)
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).findTodayArticles();
    }

    @Test
    void testGetArticlesByCategory() {
        // 准备测试数据
        List<Article> articles = createTestArticles();
        String category = "AI";
        when(articleRepository.findByCategory(category)).thenReturn(articles);

        // 执行测试
        StepVerifier.create(articleService.getArticlesByCategory(category))
                .expectNext(articles)
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).findByCategory(category);
    }

    @Test
    void testSearchArticles() {
        // 准备测试数据
        List<Article> articles = createTestArticles();
        String keyword = "test";
        when(articleRepository.searchByKeyword(keyword)).thenReturn(articles);

        // 执行测试
        StepVerifier.create(articleService.searchArticles(keyword))
                .expectNext(articles)
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).searchByKeyword(keyword);
    }

    @Test
    void testGetArticleById() {
        // 准备测试数据
        Article article = createTestArticle();
        Long id = 1L;
        when(articleRepository.getById(id)).thenReturn(article);

        // 执行测试
        StepVerifier.create(articleService.getArticleById(id))
                .expectNext(article)
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).getById(id);
    }

    @Test
    void testExistsByUrl() {
        // 准备测试数据
        String url = "https://example.com/article";
        when(articleRepository.existsByUrl(url)).thenReturn(true);

        // 执行测试
        StepVerifier.create(articleService.existsByUrl(url))
                .expectNext(true)
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).existsByUrl(url);
    }

    @Test
    void testGetStats() {
        // 准备测试数据
        when(articleRepository.countTodayArticles()).thenReturn(10);
        when(articleRepository.countByCategory("AI")).thenReturn(5);
        when(articleRepository.countByCategory("自动驾驶")).thenReturn(3);
        when(articleRepository.countByCategory("嵌入式Linux")).thenReturn(2);
        when(articleRepository.findLatestArticles()).thenReturn(createTestArticles());

        // 执行测试
        StepVerifier.create(articleService.getStats())
                .consumeNextWith(stats -> {
                    // 验证统计信息
                    assert stats.getTodayCount() == 10;
                    assert stats.getAiCount() == 5;
                    assert stats.getAutonomousDrivingCount() == 3;
                    assert stats.getEmbeddedLinuxCount() == 2;
                })
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).countTodayArticles();
        verify(articleRepository, times(3)).countByCategory(anyString());
    }

    @Test
    void testCleanExpiredArticles() {
        // 执行测试
        StepVerifier.create(articleService.cleanExpiredArticles())
                .verifyComplete();

        // 验证
        verify(articleRepository, times(1)).deleteExpiredArticles();
    }

    private List<Article> createTestArticles() {
        List<Article> articles = new ArrayList<>();
        articles.add(createTestArticle());
        return articles;
    }

    private Article createTestArticle() {
        Article article = new Article();
        article.setId(1L);
        article.setTitle("Test Article");
        article.setSource("test");
        article.setUrl("https://example.com/article");
        article.setSummary("Test Summary");
        article.setCategory("AI");
        article.setKeywords("test,ai");
        article.setDepthLevel("新闻");
        article.setPublishTime(LocalDateTime.now());
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        article.setDeleted(0);
        return article;
    }
}
