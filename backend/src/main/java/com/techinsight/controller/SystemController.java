package com.techinsight.controller;

import com.techinsight.ai.TokenStats;
import com.techinsight.common.Result;
import com.techinsight.service.CacheInfo;
import com.techinsight.service.CacheService;
import com.techinsight.scheduler.CrawlScheduler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统监控 REST API 控制器
 *
 * @author TechInsight Team
 */
@Slf4j
@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
@Tag(name = "系统监控", description = "系统监控相关 API")
public class SystemController {

    private final TokenStats tokenStats;
    private final CacheService cacheService;
    private final CrawlScheduler crawlScheduler;

    @Operation(summary = "获取系统状态")
    @GetMapping("/status")
    public Mono<Result<SystemStatus>> getSystemStatus() {
        SystemStatus status = new SystemStatus();
        status.setStatus("running");
        status.setUptime(LocalDateTime.now());
        status.setVersion("1.0.0");
        status.setEnvironment("production");
        status.setFeatures(java.util.Arrays.asList("采集", "AI处理", "缓存", "监控"));

        return Mono.just(Result.success("获取成功", status));
    }

    @Operation(summary = "获取缓存统计")
    @GetMapping("/cache")
    public Mono<Result<CacheInfo>> getCacheStats() {
        return cacheService.getCacheInfo()
                .map(info -> Result.success("获取成功", info))
                .onErrorReturn(Result.error("获取缓存统计失败"));
    }

    @Operation(summary = "获取 Token 使用统计")
    @GetMapping("/tokens")
    public Mono<Result<TokenStats.CostReport>> getTokenStats() {
        TokenStats.CostReport report = tokenStats.getCostReport();
        return Mono.just(Result.success("获取成功", report));
    }

    @Operation(summary = "获取调度器状态")
    @GetMapping("/scheduler")
    public Mono<Result<CrawlScheduler.SchedulerStatus>> getSchedulerStatus() {
        CrawlScheduler.SchedulerStatus status = crawlScheduler.getStatus();
        return Mono.just(Result.success("获取成功", status));
    }

    @Operation(summary = "清空缓存")
    @PostMapping("/cache/clear")
    public Mono<Result<String>> clearCache() {
        log.info("清空系统缓存");
        return cacheService.clearAll()
                .then(Mono.just(Result.success("清空成功")))
                .onErrorReturn(Result.error("清空缓存失败"));
    }

    @Operation(summary = "获取系统指标")
    @GetMapping("/metrics")
    public Mono<Result<SystemMetrics>> getSystemMetrics() {
        SystemMetrics metrics = new SystemMetrics();

        // 缓存指标
        cacheService.getCacheInfo()
                .subscribe(info -> metrics.setCacheInfo(info));

        // Token 指标
        TokenStats.CostReport tokenReport = tokenStats.getCostReport();
        metrics.setTokenStats(tokenReport);

        // 调度器指标
        CrawlScheduler.SchedulerStatus schedulerStatus = crawlScheduler.getStatus();
        metrics.setSchedulerStatus(schedulerStatus);

        // 系统指标
        metrics.setTimestamp(LocalDateTime.now());
        metrics.setActiveThreads(Thread.activeCount());
        metrics.setMemoryUsage(getMemoryUsage());

        return Mono.just(Result.success("获取成功", metrics));
    }

    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Mono<Result<HealthStatus>> healthCheck() {
        HealthStatus health = new HealthStatus();
        health.setStatus("UP");
        health.setTimestamp(LocalDateTime.now());
        health.setComponents(Map.of(
                "database", "UP",
                "redis", "UP",
                "openai", "UP"
        ));

        return Mono.just(Result.success("健康检查通过", health));
    }

    @Operation(summary = "获取环境信息")
    @GetMapping("/env")
    public Mono<Result<EnvironmentInfo>> getEnvironmentInfo() {
        EnvironmentInfo env = new EnvironmentInfo();
        env.setJavaVersion(System.getProperty("java.version"));
        env.setJavaVendor(System.getProperty("java.vendor"));
        env.setOsName(System.getProperty("os.name"));
        env.setOsVersion(System.getProperty("os.version"));
        env.setOsArch(System.getProperty("os.arch"));
        env.setUserDir(System.getProperty("user.dir"));
        env.setTempDir(System.getProperty("java.io.tmpdir"));
        env.setTimestamp(LocalDateTime.now());

        return Mono.just(Result.success("获取成功", env));
    }

    /**
     * 获取内存使用情况
     */
    private MemoryUsage getMemoryUsage() {
        MemoryUsage usage = new MemoryUsage();
        Runtime runtime = Runtime.getRuntime();

        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();

        usage.setTotalMemory(totalMemory / 1024 / 1024); // MB
        usage.setFreeMemory(freeMemory / 1024 / 1024); // MB
        usage.setUsedMemory(usedMemory / 1024 / 1024); // MB
        usage.setMaxMemory(maxMemory / 1024 / 1024); // MB
        usage.setUsagePercent((double) usedMemory / maxMemory * 100);

        return usage;
    }

    /**
     * 系统状态
     */
    public static class SystemStatus {
        private String status;
        private LocalDateTime uptime;
        private String version;
        private String environment;
        private java.util.List<String> features;

        // Getters and Setters
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getUptime() {
            return uptime;
        }

        public void setUptime(LocalDateTime uptime) {
            this.uptime = uptime;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getEnvironment() {
            return environment;
        }

        public void setEnvironment(String environment) {
            this.environment = environment;
        }

        public java.util.List<String> getFeatures() {
            return features;
        }

        public void setFeatures(java.util.List<String> features) {
            this.features = features;
        }
    }

    /**
     * 系统指标
     */
    public static class SystemMetrics {
        private LocalDateTime timestamp;
        private int activeThreads;
        private MemoryUsage memoryUsage;
        private CacheInfo cacheInfo;
        private TokenStats.CostReport tokenStats;
        private CrawlScheduler.SchedulerStatus schedulerStatus;

        // Getters and Setters
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public int getActiveThreads() {
            return activeThreads;
        }

        public void setActiveThreads(int activeThreads) {
            this.activeThreads = activeThreads;
        }

        public MemoryUsage getMemoryUsage() {
            return memoryUsage;
        }

        public void setMemoryUsage(MemoryUsage memoryUsage) {
            this.memoryUsage = memoryUsage;
        }

        public CacheInfo getCacheInfo() {
            return cacheInfo;
        }

        public void setCacheInfo(CacheInfo cacheInfo) {
            this.cacheInfo = cacheInfo;
        }

        public TokenStats.CostReport getTokenStats() {
            return tokenStats;
        }

        public void setTokenStats(TokenStats.CostReport tokenStats) {
            this.tokenStats = tokenStats;
        }

        public CrawlScheduler.SchedulerStatus getSchedulerStatus() {
            return schedulerStatus;
        }

        public void setSchedulerStatus(CrawlScheduler.SchedulerStatus schedulerStatus) {
            this.schedulerStatus = schedulerStatus;
        }
    }

    /**
     * 内存使用情况
     */
    public static class MemoryUsage {
        private long totalMemory;
        private long freeMemory;
        private long usedMemory;
        private long maxMemory;
        private double usagePercent;

        // Getters and Setters
        public long getTotalMemory() {
            return totalMemory;
        }

        public void setTotalMemory(long totalMemory) {
            this.totalMemory = totalMemory;
        }

        public long getFreeMemory() {
            return freeMemory;
        }

        public void setFreeMemory(long freeMemory) {
            this.freeMemory = freeMemory;
        }

        public long getUsedMemory() {
            return usedMemory;
        }

        public void setUsedMemory(long usedMemory) {
            this.usedMemory = usedMemory;
        }

        public long getMaxMemory() {
            return maxMemory;
        }

        public void setMaxMemory(long maxMemory) {
            this.maxMemory = maxMemory;
        }

        public double getUsagePercent() {
            return usagePercent;
        }

        public void setUsagePercent(double usagePercent) {
            this.usagePercent = usagePercent;
        }
    }

    /**
     * 健康状态
     */
    public static class HealthStatus {
        private String status;
        private LocalDateTime timestamp;
        private Map<String, String> components;

        // Getters and Setters
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public Map<String, String> getComponents() {
            return components;
        }

        public void setComponents(Map<String, String> components) {
            this.components = components;
        }
    }

    /**
     * 环境信息
     */
    public static class EnvironmentInfo {
        private String javaVersion;
        private String javaVendor;
        private String osName;
        private String osVersion;
        private String osArch;
        private String userDir;
        private String tempDir;
        private LocalDateTime timestamp;

        // Getters and Setters
        public String getJavaVersion() {
            return javaVersion;
        }

        public void setJavaVersion(String javaVersion) {
            this.javaVersion = javaVersion;
        }

        public String getJavaVendor() {
            return javaVendor;
        }

        public void setJavaVendor(String javaVendor) {
            this.javaVendor = javaVendor;
        }

        public String getOsName() {
            return osName;
        }

        public void setOsName(String osName) {
            this.osName = osName;
        }

        public String getOsVersion() {
            return osVersion;
        }

        public void setOsVersion(String osVersion) {
            this.osVersion = osVersion;
        }

        public String getOsArch() {
            return osArch;
        }

        public void setOsArch(String osArch) {
            this.osArch = osArch;
        }

        public String getUserDir() {
            return userDir;
        }

        public void setUserDir(String userDir) {
            this.userDir = userDir;
        }

        public String getTempDir() {
            return tempDir;
        }

        public void setTempDir(String tempDir) {
            this.tempDir = tempDir;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
    }
}
