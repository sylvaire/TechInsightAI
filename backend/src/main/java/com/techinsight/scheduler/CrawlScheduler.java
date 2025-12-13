package com.techinsight.scheduler;

import com.techinsight.crawler.CrawlerManager;
import com.techinsight.service.TaskQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 采集任务调度器
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlScheduler {

    private final CrawlerManager crawlerManager;
    private final TaskQueueService taskQueueService;

    @Value("${techinsight.scheduler.enabled:true}")
    private boolean enabled;

    @Value("${techinsight.scheduler.cron:0 0 6 * * ?}")
    private String cron;

    @Value("${techinsight.scheduler.timezone:Asia/Shanghai}")
    private String timezone;

    /**
     * 每日定时采集任务
     * 每天早上 6:00 执行
     */
    @Scheduled(cron = "${techinsight.scheduler.cron:0 0 6 * * ?}", zone = "${techinsight.scheduler.timezone:Asia/Shanghai}")
    public void scheduledCrawl() {
        if (!enabled) {
            log.info("定时采集已禁用，跳过执行");
            return;
        }

        String scheduleTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        log.info("开始执行定时采集任务，计划时间: {}", scheduleTime);

        try {
            // 执行全平台采集
            crawlerManager.crawlAll()
                    .doOnSuccess(result -> {
                        log.info("定时采集任务完成，成功: {}, 失败: {}, 总计: {} 篇文章",
                                result.getSuccessCount(),
                                result.getFailureCount(),
                                result.getTotalArticles());
                    })
                    .doOnError(error -> {
                        log.error("定时采集任务失败", error);
                    })
                    .subscribe();

        } catch (Exception e) {
            log.error("定时采集任务执行异常", e);
        }
    }

    /**
     * 每小时清理过期数据
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void scheduledCleanup() {
        log.info("开始执行定时清理任务");

        try {
            // 清理过期文章
            // articleService.cleanExpiredArticles()
            //     .doOnSuccess(v -> log.info("过期文章清理完成"))
            //     .subscribe();

            log.info("定时清理任务完成");

        } catch (Exception e) {
            log.error("定时清理任务执行异常", e);
        }
    }

    /**
     * 每 5 分钟检查任务队列
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkTaskQueue() {
        try {
            // 检查采集队列
            taskQueueService.getQueueLength("crawl")
                    .doOnSuccess(length -> {
                        if (length > 0) {
                            log.info("采集队列中有 {} 个待处理任务", length);
                        }
                    })
                    .subscribe();

            // 检查 AI 处理队列
            taskQueueService.getQueueLength("ai")
                    .doOnSuccess(length -> {
                        if (length > 0) {
                            log.info("AI 处理队列中有 {} 个待处理任务", length);
                        }
                    })
                    .subscribe();

        } catch (Exception e) {
            log.error("检查任务队列异常", e);
        }
    }

    /**
     * 每日凌晨 2:00 发送成本报告
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledCostReport() {
        log.info("定时发送成本报告");

        try {
            // 实际发送成本报告逻辑
            // emailService.sendDailyCostReport(tokenStats.getCostReport())
            //     .doOnSuccess(v -> log.info("成本报告发送完成"))
            //     .subscribe();

            log.info("成本报告任务完成");

        } catch (Exception e) {
            log.error("发送成本报告异常", e);
        }
    }

    /**
     * 手动触发定时任务
     */
    public void triggerScheduledCrawl() {
        log.info("手动触发定时采集任务");
        scheduledCrawl();
    }

    /**
     * 获取调度器状态
     */
    public SchedulerStatus getStatus() {
        SchedulerStatus status = new SchedulerStatus();
        status.setEnabled(enabled);
        status.setCron(cron);
        status.setTimezone(timezone);
        status.setNextRunTime(calculateNextRunTime());
        return status;
    }

    /**
     * 计算下次运行时间（简化实现）
     */
    private String calculateNextRunTime() {
        try {
            // 简单的下次运行时间计算
            // 实际应该使用 cron 表达式解析器
            return LocalDateTime.now().plusHours(24)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            return "未知";
        }
    }

    /**
     * 调度器状态
     */
    public static class SchedulerStatus {
        private boolean enabled;
        private String cron;
        private String timezone;
        private String nextRunTime;

        // Getters and Setters
        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getCron() {
            return cron;
        }

        public void setCron(String cron) {
            this.cron = cron;
        }

        public String getTimezone() {
            return timezone;
        }

        public void setTimezone(String timezone) {
            this.timezone = timezone;
        }

        public String getNextRunTime() {
            return nextRunTime;
        }

        public void setNextRunTime(String nextRunTime) {
            this.nextRunTime = nextRunTime;
        }
    }
}
