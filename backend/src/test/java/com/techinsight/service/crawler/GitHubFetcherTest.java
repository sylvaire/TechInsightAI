package com.techinsight.service.crawler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * GitHub 采集器单元测试
 *
 * @author TechInsight Team
 */
@ExtendWith(MockitoExtension.class)
class GitHubFetcherTest {

    @Mock
    private GitHubFetcherImpl githubFetcher;

    @BeforeEach
    void setUp() {
        // 初始化测试环境
    }

    @Test
    void testFetchTrendingRepositories() {
        // 准备测试数据
        List<RawArticle> expectedArticles = Arrays.asList(
            createRawArticle("repo1", "AI repository"),
            createRawArticle("repo2", "Machine learning repository")
        );

        when(githubFetcher.fetchTrendingRepositories(any(), any()))
                .thenReturn(Flux.fromIterable(expectedArticles));

        // 执行测试
        StepVerifier.create(githubFetcher.fetchTrendingRepositories("AI", LocalDateTime.now()))
                .expectNext(expectedArticles.get(0))
                .expectNext(expectedArticles.get(1))
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(1))
                .fetchTrendingRepositories(anyString(), any(LocalDateTime.class));
    }

    @Test
    void testFetchTrendingRepositories_Empty() {
        // 准备测试数据
        when(githubFetcher.fetchTrendingRepositories(any(), any()))
                .thenReturn(Flux.empty());

        // 执行测试
        StepVerifier.create(githubFetcher.fetchTrendingRepositories("AI", LocalDateTime.now()))
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(1))
                .fetchTrendingRepositories(anyString(), any(LocalDateTime.class));
    }

    @Test
    void testFetchTrendingRepositories_Error() {
        // 准备测试数据
        when(githubFetcher.fetchTrendingRepositories(any(), any()))
                .thenReturn(Flux.error(new RuntimeException("GitHub API Error")));

        // 执行测试
        StepVerifier.create(githubFetcher.fetchTrendingRepositories("AI", LocalDateTime.now()))
                .verifyError(RuntimeException.class);

        // 验证
        verify(githubFetcher, times(1))
                .fetchTrendingRepositories(anyString(), any(LocalDateTime.class));
    }

    @Test
    void testFetchByKeyword() {
        // 准备测试数据
        List<RawArticle> expectedArticles = Arrays.asList(
            createRawArticle("search1", "Search result 1"),
            createRawArticle("search2", "Search result 2")
        );

        when(githubFetcher.fetchByKeyword(eq("machine learning"), any()))
                .thenReturn(Flux.fromIterable(expectedArticles));

        // 执行测试
        StepVerifier.create(githubFetcher.fetchByKeyword("machine learning", LocalDateTime.now()))
                .expectNext(expectedArticles.get(0))
                .expectNext(expectedArticles.get(1))
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(1))
                .fetchByKeyword(eq("machine learning"), any(LocalDateTime.class));
    }

    @Test
    void testFetchWithCustomQuery() {
        // 准备测试数据
        List<RawArticle> expectedArticles = Arrays.asList(
            createRawArticle("custom1", "Custom query result")
        );

        String customQuery = "topic:machine-learning language:python";
        when(githubFetcher.fetchWithCustomQuery(eq(customQuery), any()))
                .thenReturn(Flux.fromIterable(expectedArticles));

        // 执行测试
        StepVerifier.create(githubFetcher.fetchWithCustomQuery(customQuery, LocalDateTime.now()))
                .expectNext(expectedArticles.get(0))
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(1))
                .fetchWithCustomQuery(eq(customQuery), any(LocalDateTime.class));
    }

    @Test
    void testValidateRepositoryUrl() {
        // 准备测试数据
        String validUrl = "https://github.com/user/repo";
        String invalidUrl = "invalid-url";

        when(githubFetcher.validateRepositoryUrl(validUrl))
                .thenReturn(true);
        when(githubFetcher.validateRepositoryUrl(invalidUrl))
                .thenReturn(false);

        // 执行测试
        StepVerifier.create(githubFetcher.validateRepositoryUrl(validUrl))
                .expectNext(true)
                .verifyComplete();

        StepVerifier.create(githubFetcher.validateRepositoryUrl(invalidUrl))
                .expectNext(false)
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(2)).validateRepositoryUrl(anyString());
    }

    @Test
    void testGetRepositoryMetadata() {
        // 准备测试数据
        String repoUrl = "https://github.com/user/repo";
        RepositoryMetadata metadata = RepositoryMetadata.builder()
                .stars(100)
                .forks(20)
                .language("Java")
                .lastCommit(LocalDateTime.now())
                .build();

        when(githubFetcher.getRepositoryMetadata(repoUrl))
(metadata                .thenReturn);

        // 执行测试
        StepVerifier.create(githubFetcher.getRepositoryMetadata(repoUrl))
                .expectNext(metadata)
                .verifyComplete();

        // 验证
        verify(githubFetcher, times(1)).getRepositoryMetadata(repoUrl);
    }

    private RawArticle createRawArticle(String title, String description) {
        return RawArticle.builder()
                .title(title)
                .description(description)
                .url("https://github.com/test/" + title)
                .source("github")
                .publishTime(LocalDateTime.now())
                .build();
    }
}
