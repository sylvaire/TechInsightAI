package com.techinsight.crawler.filter;

import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 关键词过滤器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class KeywordFilter {

    // AI 相关关键词
    private static final Set<String> AI_KEYWORDS = new HashSet<>(Arrays.asList(
            "ai", "artificial intelligence", "machine learning", "ml", "deep learning",
            "neural network", "nlp", "natural language processing", "computer vision",
            "llm", "large language model", "transformer", "gpt", "bert", "chatgpt",
            "openai", "claude", "pytorch", "tensorflow", "keras", "scikit-learn"
    ));

    // 自动驾驶相关关键词
    private static final Set<String> AUTONOMOUS_DRIVING_KEYWORDS = new HashSet<>(Arrays.asList(
            "autonomous", "autonomous driving", "self-driving", "self driving",
            "adas", "automated vehicle", "无人驾驶", "自动驾驶", "adas",
            "autopilot", "tesla", "waymo", "cruise", "apollo"
    ));

    // 嵌入式 Linux 相关关键词
    private static final Set<String> EMBEDDED_LINUX_KEYWORDS = new HashSet<>(Arrays.asList(
            "embedded", "embedded linux", "embedded system", "rtos", "实时系统",
            "kernel", "driver", "device driver", "linux kernel", "bootloader",
            "arm", "riscv", "mcu", "microcontroller", "单片机", "嵌入式",
            "linux", "ubuntu", "debian", "buildroot", "yocto"
    ));

    /**
     * 检查文本是否包含指定关键词集合
     */
    private boolean containsKeywords(String text, Set<String> keywords) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        String lowerText = text.toLowerCase();
        return keywords.stream()
                .anyMatch(lowerText::contains);
    }

    /**
     * 过滤文章列表
     */
    public List<FetchResult.FetchedArticle> filterArticles(List<FetchResult.FetchedArticle> articles) {
        if (articles == null || articles.isEmpty()) {
            return List.of();
        }

        log.debug("开始过滤 {} 篇文章", articles.size());

        List<FetchResult.FetchedArticle> filtered = articles.stream()
                .filter(this::isRelevant)
                .collect(Collectors.toList());

        log.debug("过滤完成: {} -> {}", articles.size(), filtered.size());
        return filtered;
    }

    /**
     * 检查文章是否相关
     */
    private boolean isRelevant(FetchResult.FetchedArticle article) {
        String title = article.getTitle() != null ? article.getTitle().toLowerCase() : "";
        String description = getDescription(article);
        String author = article.getAuthor() != null ? article.getAuthor().toLowerCase() : "";

        // 合并所有文本进行匹配
        String combinedText = title + " " + description + " " + author;

        // 检查是否匹配任一领域的关键词
        boolean isAiRelated = containsKeywords(combinedText, AI_KEYWORDS);
        boolean isAutonomousDrivingRelated = containsKeywords(combinedText, AUTONOMOUS_DRIVING_KEYWORDS);
        boolean isEmbeddedLinuxRelated = containsKeywords(combinedText, EMBEDDED_LINUX_KEYWORDS);

        boolean isRelevant = isAiRelated || isAutonomousDrivingRelated || isEmbeddedLinuxRelated;

        if (!isRelevant) {
            log.debug("文章不匹配关键词: {}", article.getTitle());
        }

        return isRelevant;
    }

    /**
     * 获取文章描述
     */
    private String getDescription(FetchResult.FetchedArticle article) {
        if (article.getDescription() != null) {
            return article.getDescription();
        }
        if (article.getMetadata() != null) {
            Object desc = article.getMetadata().get("description");
            return desc != null ? desc.toString() : null;
        }
        return null;
    }

    /**
     * 确定文章的主要分类
     */
    public String determineCategory(FetchResult.FetchedArticle article) {
        String title = article.getTitle() != null ? article.getTitle().toLowerCase() : "";
        String description = getDescription(article);
        String combinedText = title + " " + (description != null ? description : "");

        // 检查 AI 相关
        if (containsKeywords(combinedText, AI_KEYWORDS)) {
            return "AI";
        }

        // 检查自动驾驶相关
        if (containsKeywords(combinedText, AUTONOMOUS_DRIVING_KEYWORDS)) {
            return "自动驾驶";
        }

        // 检查嵌入式 Linux 相关
        if (containsKeywords(combinedText, EMBEDDED_LINUX_KEYWORDS)) {
            return "嵌入式Linux";
        }

        // 默认分类
        return "其他";
    }

    /**
     * 提取关键词
     */
    public String extractKeywords(FetchResult.FetchedArticle article) {
        Set<String> matchedKeywords = new HashSet<>();

        String title = article.getTitle() != null ? article.getTitle().toLowerCase() : "";
        String description = getDescription(article);
        String combinedText = title + " " + (description != null ? description : "");

        // 匹配所有关键词
        checkAndAddKeywords(combinedText, AI_KEYWORDS, matchedKeywords);
        checkAndAddKeywords(combinedText, AUTONOMOUS_DRIVING_KEYWORDS, matchedKeywords);
        checkAndAddKeywords(combinedText, EMBEDDED_LINUX_KEYWORDS, matchedKeywords);

        return matchedKeywords.stream()
                .sorted()
                .collect(Collectors.joining(","));
    }

    private void checkAndAddKeywords(String text, Set<String> keywords, Set<String> matched) {
        keywords.forEach(keyword -> {
            if (text.contains(keyword)) {
                matched.add(keyword);
            }
        });
    }
}
