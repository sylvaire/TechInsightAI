package com.techinsight.config;

import com.techinsight.crawler.Fetcher;
import com.techinsight.crawler.impl.GitHubFetcher;
import com.techinsight.crawler.impl.HackerNewsFetcher;
import com.techinsight.crawler.impl.RedditFetcher;
import com.techinsight.crawler.impl.RssFetcher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * 采集器配置
 *
 * @author TechInsight Team
 */
@Slf4j
@Configuration
public class CrawlerConfig {

    /**
     * 配置所有采集器
     */
    @Bean
    public List<Fetcher> fetchers(
            GitHubFetcher githubFetcher,
            HackerNewsFetcher hackerNewsFetcher,
            RedditFetcher redditFetcher,
            RssFetcher rssFetcher) {

        List<Fetcher> fetchers = Arrays.asList(
                githubFetcher,
                hackerNewsFetcher,
                redditFetcher,
                rssFetcher
        );

        log.info("配置了 {} 个采集器", fetchers.size());
        fetchers.forEach(f -> log.info("  - {} ({})", f.getName(), f.getSourceType()));

        return fetchers;
    }
}
