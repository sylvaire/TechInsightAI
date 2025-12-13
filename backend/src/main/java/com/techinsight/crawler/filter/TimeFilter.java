package com.techinsight.crawler.filter;

import com.techinsight.crawler.FetchResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 时间过滤器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
public class TimeFilter {

    @Value("${techinsight.crawler.default-time-range:24h}")
    private String defaultTimeRange;

    /**
     * 过滤指定时间范围内的文章
     */
    public List<FetchResult.FetchedArticle> filterByTimeRange(List<FetchResult.FetchedArticle> articles) {
        return filterByTimeRange(articles, defaultTimeRange);
    }

    /**
     * 过滤指定时间范围内的文章
     */
    public List<FetchResult.FetchedArticle> filterByTimeRange(List<FetchResult.FetchedArticle> articles, String timeRange) {
        if (articles == null || articles.isEmpty()) {
            return List.of();
        }

        Duration duration = parseTimeRange(timeRange);
        LocalDateTime cutoffTime = LocalDateTime.now().minus(duration);

        log.debug("时间过滤: 范围={}, 截止时间={}, 文章数={}", timeRange, cutoffTime, articles.size());

        List<FetchResult.FetchedArticle> filtered = articles.stream()
                .filter(article -> isWithinTimeRange(article, cutoffTime))
                .collect(Collectors.toList());

        log.debug("时间过滤完成: {} -> {}", articles.size(), filtered.size());
        return filtered;
    }

    /**
     * 检查文章是否在指定时间范围内
     */
    private boolean isWithinTimeRange(FetchResult.FetchedArticle article, LocalDateTime cutoffTime) {
        LocalDateTime publishTime = article.getPublishTime();

        // 如果没有发布时间，使用当前时间（认为是最新的）
        if (publishTime == null) {
            log.debug("文章没有发布时间，跳过时间过滤: {}", article.getTitle());
            return true;
        }

        boolean isWithinRange = publishTime.isAfter(cutoffTime);

        if (!isWithinRange) {
            log.debug("文章超过时间范围: {} (发布时间: {})", article.getTitle(), publishTime);
        }

        return isWithinRange;
    }

    /**
     * 解析时间范围字符串
     * 支持格式: "24h", "7d", "30m", "2h30m"
     */
    private Duration parseTimeRange(String timeRange) {
        if (timeRange == null || timeRange.isEmpty()) {
            return Duration.ofHours(24);
        }

        try {
            Duration duration = Duration.ZERO;
            StringBuilder currentNumber = new StringBuilder();

            for (int i = 0; i < timeRange.length(); i++) {
                char c = timeRange.charAt(i);

                if (Character.isDigit(c)) {
                    currentNumber.append(c);
                } else if (Character.isLetter(c)) {
                    String unit = String.valueOf(c).toLowerCase();
                    int value = Integer.parseInt(currentNumber.toString());

                    switch (unit) {
                        case "h":
                            duration = duration.plusHours(value);
                            break;
                        case "d":
                            duration = duration.plusDays(value);
                            break;
                        case "m":
                            duration = duration.plusMinutes(value);
                            break;
                        case "s":
                            duration = duration.plusSeconds(value);
                            break;
                        default:
                            log.warn("未知的时间单位: {}", unit);
                    }

                    currentNumber.setLength(0);
                }
            }

            if (duration.isZero()) {
                log.warn("时间范围解析失败，使用默认值: {}", timeRange);
                return Duration.ofHours(24);
            }

            return duration;

        } catch (Exception e) {
            log.error("时间范围解析失败: {}", timeRange, e);
            return Duration.ofHours(24);
        }
    }

    /**
     * 获取时间范围描述
     */
    public String getTimeRangeDescription(String timeRange) {
        Duration duration = parseTimeRange(timeRange);
        long hours = duration.toHours();

        if (hours < 24) {
            return hours + "小时";
        } else if (hours < 168) { // 7天
            return hours / 24 + "天";
        } else {
            return hours / 168 + "周";
        }
    }
}
