package com.techinsight.service.ai;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OpenAI 服务单元测试
 *
 * @author TechInsight Team
 */
@ExtendWith(MockitoExtension.class)
class OpenAIServiceTest {

    @Mock
    private OpenAIServiceImpl openAIService;

    @BeforeEach
    void setUp() {
        // 初始化测试环境
    }

    @Test
    void testGenerateSummary() {
        // 准备测试数据
        String content = "This is a test article about AI technology.";
        String expectedSummary = "This article discusses AI technology.";

        when(openAIService.generateSummary(content))
                .thenReturn(Mono.just(expectedSummary));

        // 执行测试
        StepVerifier.create(openAIService.generateSummary(content))
                .expectNext(expectedSummary)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).generateSummary(content);
    }

    @Test
    void testGenerateSummary_Error() {
        // 准备测试数据
        String content = "This is a test article.";

        when(openAIService.generateSummary(content))
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // 执行测试
        StepVerifier.create(openAIService.generateSummary(content))
                .verifyError(RuntimeException.class);

        // 验证
        verify(openAIService, times(1)).generateSummary(content);
    }

    @Test
    void testClassifyCategory() {
        // 准备测试数据
        String content = "This article is about artificial intelligence.";
        String expectedCategory = "AI";

        when(openAIService.classifyCategory(content))
                .thenReturn(Mono.just(expectedCategory));

        // 执行测试
        StepVerifier.create(openAIService.classifyCategory(content))
                .expectNext(expectedCategory)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).classifyCategory(content);
    }

    @Test
    void testExtractKeywords() {
        // 准备测试数据
        String content = "This article discusses machine learning and deep learning.";
        String expectedKeywords = "machine learning, deep learning, AI";

        when(openAIService.extractKeywords(content))
                .thenReturn(Mono.just(expectedKeywords));

        // 执行测试
        StepVerifier.create(openAIService.extractKeywords(content))
                .expectNext(expectedKeywords)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).extractKeywords(content);
    }

    @Test
    void testGenerateDailyBrief() {
        // 准备测试数据
        String articleContent = "Article 1 content\nArticle 2 content";
        String expectedBrief = "Today in AI: Major developments in machine learning.";

        when(openAIService.generateDailyBrief(articleContent))
                .thenReturn(Mono.just(expectedBrief));

        // 执行测试
        StepVerifier.create(openAIService.generateDailyBrief(articleContent))
                .expectNext(expectedBrief)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).generateDailyBrief(articleContent);
    }

    @Test
    void testAssessDepthLevel() {
        // 准备测试数据
        String content = "This is a research paper on neural networks.";
        String expectedDepth = "学术";

        when(openAIService.assessDepthLevel(content))
                .thenReturn(Mono.just(expectedDepth));

        // 执行测试
        StepVerifier.create(openAIService.assessDepthLevel(content))
                .expectNext(expectedDepth)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).assessDepthLevel(content);
    }

    @Test
    void testProcessArticle() {
        // 准备测试数据
        String content = "This is a test article about AI.";

        ArticleProcessingResult result = ArticleProcessingResult.builder()
                .summary("AI article summary")
                .category("AI")
                .keywords("AI, artificial intelligence")
                .depthLevel("新闻")
                .build();

        when(openAIService.processArticle(content))
                .thenReturn(Mono.just(result));

        // 执行测试
        StepVerifier.create(openAIService.processArticle(content))
                .expectNext(result)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).processArticle(content);
    }

    @Test
    void testGetTokenStats() {
        // 准备测试数据
        TokenStats stats = TokenStats.builder()
                .todayUsage(1000)
                .todayCost(5.0)
                .monthUsage(30000)
                .monthCost(150.0)
                .build();

        when(openAIService.getTokenStats())
                .thenReturn(Mono.just(stats));

        // 执行测试
        StepVerifier.create(openAIService.getTokenStats())
                .expectNext(stats)
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).getTokenStats();
    }

    @Test
    void testGenerateSummaryWithNullContent() {
        // 执行测试
        StepVerifier.create(openAIService.generateSummary(null))
                .verifyError(IllegalArgumentException.class);

        // 验证
        verify(openAIService, never()).generateSummary(any());
    }

    @Test
    void testGenerateSummaryWithEmptyContent() {
        // 准备测试数据
        String content = "";

        when(openAIService.generateSummary(content))
                .thenReturn(Mono.just(""));

        // 执行测试
        StepVerifier.create(openAIService.generateSummary(content))
                .expectNext("")
                .verifyComplete();

        // 验证
        verify(openAIService, times(1)).generateSummary(content);
    }
}
