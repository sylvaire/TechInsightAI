package com.techinsight.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techinsight.service.TaskQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Task Queue Service 实现类
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskQueueServiceImpl implements TaskQueueService {

    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String PENDING_PREFIX = "queue:pending:";
    private static final String PROCESSING_PREFIX = "queue:processing:";
    private static final String COMPLETED_PREFIX = "queue:completed:";
    private static final String FAILED_PREFIX = "queue:failed:";

    @Override
    public Mono<Long> addCrawlTask(CrawlTask task) {
        log.debug("添加采集任务: source={}, url={}", task.getSource(), task.getUrl());
        return addTask("crawl", task);
    }

    @Override
    public Mono<Long> addAiProcessingTask(AiProcessingTask task) {
        log.debug("添加AI处理任务: articleId={}, operation={}", task.getArticleId(), task.getOperation());
        return addTask("ai", task);
    }

    @Override
    public Mono<Long> addBatchTasks(String queueName, Object... tasks) {
        if (tasks == null || tasks.length == 0) {
            return Mono.just(0L);
        }

        log.info("批量添加任务: queue={}, count={}", queueName, tasks.length);
        return Flux.fromArray(tasks)
                .concatMap(task -> addTask(queueName, task))
                .count()
                .doOnSuccess(count -> log.info("批量添加任务完成: {}", count))
                .doOnError(e -> log.error("批量添加任务失败", e));
    }

    @Override
    public Flux<Object> getPendingTasks(String queueName, int count) {
        log.debug("获取待处理任务: queue={}, count={}", queueName, count);
        return redisTemplate.opsForList()
                .leftPop(PENDING_PREFIX + queueName, Duration.ofSeconds(1))
                .repeatWhenLongStream(longStream -> longStream.take(count))
                .map(this::deserializeTask)
                .doOnComplete(() -> log.debug("获取待处理任务完成: queue={}", queueName))
                .doOnError(e -> log.error("获取待处理任务失败: queue={}", queueName, e));
    }

    @Override
    public Mono<Void> completeTask(String queueName, String taskId) {
        log.debug("标记任务完成: queue={}, taskId={}", queueName, taskId);
        return redisTemplate.opsForSet()
                .remove(PROCESSING_PREFIX + queueName, taskId)
                .then(redisTemplate.opsForSet().add(COMPLETED_PREFIX + queueName, taskId))
                .then()
                .doOnSuccess(aVoid -> log.debug("任务完成标记成功: {}", taskId))
                .doOnError(e -> log.error("任务完成标记失败", e));
    }

    @Override
    public Mono<Void> failTask(String queueName, String taskId, String error) {
        log.error("任务失败: queue={}, taskId={}, error={}", queueName, taskId, error);
        return redisTemplate.opsForSet()
                .remove(PROCESSING_PREFIX + queueName, taskId)
                .then(redisTemplate.opsForSet().add(FAILED_PREFIX + queueName, taskId + ":" + error))
                .then()
                .doOnSuccess(aVoid -> log.debug("任务失败标记成功: {}", taskId))
                .doOnError(e -> log.error("任务失败标记失败", e));
    }

    @Override
    public Mono<Long> getQueueLength(String queueName) {
        return redisTemplate.opsForList()
                .size(PENDING_PREFIX + queueName)
                .doOnError(e -> log.error("获取队列长度失败: {}", queueName, e));
    }

    @Override
    public Mono<Void> clearQueue(String queueName) {
        log.warn("清空队列: {}", queueName);
        String pendingKey = PENDING_PREFIX + queueName;
        String processingKey = PROCESSING_PREFIX + queueName;
        String completedKey = COMPLETED_PREFIX + queueName;
        String failedKey = FAILED_PREFIX + queueName;

        return redisTemplate.delete(pendingKey, processingKey, completedKey, failedKey)
                .doOnSuccess(aLong -> log.info("队列清空成功: {}", queueName))
                .doOnError(e -> log.error("清空队列失败: {}", queueName, e))
                .then();
    }

    @Override
    public Mono<TaskStats> getTaskStats(String queueName) {
        log.debug("获取任务统计: {}", queueName);

        String pendingKey = PENDING_PREFIX + queueName;
        String processingKey = PROCESSING_PREFIX + queueName;
        String completedKey = COMPLETED_PREFIX + queueName;
        String failedKey = FAILED_PREFIX + queueName;

        return redisTemplate.opsForList().size(pendingKey)
                .zipWith(redisTemplate.opsForSet().size(processingKey))
                .zipWith(redisTemplate.opsForSet().size(completedKey))
                .zipWith(redisTemplate.opsForSet().size(failedKey))
                .map(tuple -> {
                    TaskStats stats = new TaskStats();
                    stats.setQueueName(queueName);
                    stats.setPendingCount(tuple.getT1().getT1());
                    stats.setProcessingCount(tuple.getT1().getT2());
                    stats.setCompletedCount(tuple.getT2().getT1());
                    stats.setFailedCount(tuple.getT2().getT2());
                    return stats;
                })
                .doOnError(e -> log.error("获取任务统计失败: {}", queueName, e));
    }

    /**
     * 添加任务到队列
     */
    private <T> Mono<Long> addTask(String queueName, T task) {
        return Mono.fromCallable(() -> {
            try {
                String taskJson = objectMapper.writeValueAsString(task);
                String taskId = UUID.randomUUID().toString();
                return redisTemplate.opsForList()
                        .rightPush(PENDING_PREFIX + queueName, taskJson)
                        .thenReturn(taskId);
            } catch (JsonProcessingException e) {
                log.error("序列化任务失败", e);
                throw new RuntimeException("序列化任务失败", e);
            }
        }).flatMap(mono -> mono)
                .doOnSuccess(taskId -> log.debug("任务添加成功: {}", taskId))
                .doOnError(e -> log.error("添加任务失败", e))
                .thenReturn(1L);
    }

    /**
     * 反序列化任务
     */
    private Object deserializeTask(String taskJson) {
        try {
            return objectMapper.readValue(taskJson, Object.class);
        } catch (JsonProcessingException e) {
            log.error("反序列化任务失败", e);
            throw new RuntimeException("反序列化任务失败", e);
        }
    }
}
