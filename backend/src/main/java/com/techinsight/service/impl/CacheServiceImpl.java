package com.techinsight.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techinsight.service.CacheInfo;
import com.techinsight.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Cache Service 实现类
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final ReactiveRedisTemplate<String, Object> reactiveRedisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public <T> Mono<Void> set(String key, T value) {
        log.debug("设置缓存: key={}", key);
        return reactiveRedisTemplate.opsForValue()
                .set(key, value)
                .doOnSuccess(aBoolean -> log.debug("缓存设置成功: {}", key))
                .doOnError(e -> log.error("缓存设置失败: {}", key, e))
                .then();
    }

    @Override
    public <T> Mono<Void> set(String key, T value, Duration expire) {
        log.debug("设置缓存（带过期）: key={}, expire={}", key, expire);
        return reactiveRedisTemplate.opsForValue()
                .set(key, value, expire)
                .doOnSuccess(aBoolean -> log.debug("缓存设置成功: {}", key))
                .doOnError(e -> log.error("缓存设置失败: {}", key, e))
                .then();
    }

    @Override
    public <T> Mono<T> get(String key, Class<T> type) {
        log.debug("获取缓存: key={}", key);
        return reactiveRedisTemplate.opsForValue()
                .get(key)
                .cast(type)
                .doOnSuccess(value -> {
                    if (value != null) {
                        log.debug("缓存命中: {}", key);
                    } else {
                        log.debug("缓存未命中: {}", key);
                    }
                })
                .doOnError(e -> log.error("获取缓存失败: {}", key, e));
    }

    @Override
    public Mono<Void> delete(String key) {
        log.debug("删除缓存: key={}", key);
        return reactiveRedisTemplate.delete(key)
                .doOnSuccess(aLong -> log.debug("缓存删除成功: {}", key))
                .doOnError(e -> log.error("删除缓存失败: {}", key, e))
                .then();
    }

    @Override
    public Mono<Long> deleteByPattern(String pattern) {
        log.debug("批量删除缓存: pattern={}", pattern);
        return reactiveRedisTemplate.scan(ScanOptions.scanOptions()
                        .match(pattern)
                        .count(1000)
                        .build())
                .collectList()
                .flatMap(keys -> {
                    if (keys.isEmpty()) {
                        return Mono.just(0L);
                    }
                    return reactiveRedisTemplate.delete(keys.toArray(new String[0]))
                            .doOnSuccess(count -> log.debug("批量删除缓存完成: pattern={}, count={}", pattern, count))
                            .doOnError(e -> log.error("批量删除缓存失败: pattern={}", pattern, e));
                })
                .onErrorResume(e -> {
                    log.error("批量删除缓存异常: pattern={}", pattern, e);
                    return Mono.just(0L);
                });
    }

    @Override
    public Mono<Boolean> hasKey(String key) {
        return reactiveRedisTemplate.hasKey(key)
                .doOnError(e -> log.error("检查缓存存在性失败: {}", key, e));
    }

    @Override
    public Mono<Long> getExpire(String key) {
        return reactiveRedisTemplate.getExpire(key)
                .map(duration -> duration != null ? duration.getSeconds() : -1L)
                .doOnError(e -> log.error("获取缓存过期时间失败: {}", key, e));
    }

    @Override
    public Mono<Void> expire(String key, Duration expire) {
        return reactiveRedisTemplate.expire(key, expire)
                .doOnSuccess(aBoolean -> log.debug("设置缓存过期时间成功: {}", key))
                .doOnError(e -> log.error("设置缓存过期时间失败: {}", key, e))
                .then();
    }

    @Override
    public <T> Mono<Void> cacheArticles(String category, List<T> articles, Duration expire) {
        String key = "articles:" + (category == null ? "all" : category);
        return set(key, articles, expire);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Mono<List<T>> getCachedArticles(String category, Class<T> type) {
        String key = "articles:" + (category == null ? "all" : category);
        return get(key, List.class).map(list -> (List<T>) list);
    }

    @Override
    public <T> Mono<Void> cacheSearchResults(String keyword, List<T> results, Duration expire) {
        String key = "search:" + keyword;
        return set(key, results, expire);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Mono<List<T>> getCachedSearchResults(String keyword, Class<T> type) {
        String key = "search:" + keyword;
        return get(key, List.class).map(list -> (List<T>) list);
    }

    @Override
    public <T> Mono<Void> cacheStats(String key, T stats, Duration expire) {
        return set("stats:" + key, stats, expire);
    }

    @Override
    public <T> Mono<Optional<T>> getCachedStats(String key, Class<T> type) {
        return get("stats:" + key, type)
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty());
    }

    @Override
    public Mono<Void> clearAll() {
        log.warn("清空所有缓存");
        return reactiveRedisTemplate.getConnectionFactory()
                .getReactiveConnection()
                .serverCommands()
                .flushAll()
                .doOnSuccess(aVoid -> log.info("所有缓存已清空"))
                .doOnError(e -> log.error("清空缓存失败", e))
                .then();
    }

    @Override
    public Mono<CacheInfo> getCacheInfo() {
        return reactiveRedisTemplate.getConnectionFactory()
                .getReactiveConnection()
                .serverCommands()
                .info("memory")
                .map(info -> {
                    CacheInfo cacheInfo = new CacheInfo();
                    try {
                        String infoStr = info.toString();
                        String[] lines = infoStr.split("\r\n");
                        for (String line : lines) {
                            if (line.startsWith("used_memory_human:")) {
                                cacheInfo.setUsedMemory(line.split(":")[1]);
                            } else if (line.startsWith("used_memory_peak_human:")) {
                                cacheInfo.setPeakMemory(line.split(":")[1]);
                            }
                        }
                    } catch (Exception e) {
                        log.error("解析缓存信息失败", e);
                    }
                    return cacheInfo;
                })
                .doOnError(e -> log.error("获取缓存信息失败", e));
    }
}
