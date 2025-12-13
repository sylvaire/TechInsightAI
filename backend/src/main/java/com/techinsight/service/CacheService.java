package com.techinsight.service;

import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Cache Service 接口
 *
 * @author TechInsight Team
 */
public interface CacheService {

    /**
     * 设置缓存
     */
    <T> Mono<Void> set(String key, T value);

    /**
     * 设置缓存（带过期时间）
     */
    <T> Mono<Void> set(String key, T value, Duration expire);

    /**
     * 获取缓存
     */
    <T> Mono<T> get(String key, Class<T> type);

    /**
     * 删除缓存
     */
    Mono<Void> delete(String key);

    /**
     * 批量删除缓存（支持通配符）
     */
    Mono<Long> deleteByPattern(String pattern);

    /**
     * 检查缓存是否存在
     */
    Mono<Boolean> hasKey(String key);

    /**
     * 获取缓存的剩余过期时间
     */
    Mono<Long> getExpire(String key);

    /**
     * 设置过期时间
     */
    Mono<Void> expire(String key, Duration expire);

    /**
     * 缓存文章列表
     */
    <T> Mono<Void> cacheArticles(String category, List<T> articles, Duration expire);

    /**
     * 获取缓存的文章列表
     */
    <T> Mono<List<T>> getCachedArticles(String category, Class<T> type);

    /**
     * 缓存搜索结果
     */
    <T> Mono<Void> cacheSearchResults(String keyword, List<T> results, Duration expire);

    /**
     * 获取缓存的搜索结果
     */
    <T> Mono<List<T>> getCachedSearchResults(String keyword, Class<T> type);

    /**
     * 缓存统计数据
     */
    <T> Mono<Void> cacheStats(String key, T stats, Duration expire);

    /**
     * 获取缓存的统计数据
     */
    <T> Mono<Optional<T>> getCachedStats(String key, Class<T> type);

    /**
     * 清空所有缓存
     */
    Mono<Void> clearAll();

    /**
     * 获取缓存使用情况
     */
    Mono<CacheInfo> getCacheInfo();
}
