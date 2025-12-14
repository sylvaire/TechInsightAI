package com.techinsight.ai;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Token 使用统计
 *
 * @author TechInsight Team
 */
@Slf4j
@Component
@Data
public class TokenStats {

    // 总计统计
    private final AtomicLong totalTokens = new AtomicLong(0);
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong totalCost = new AtomicLong(0); // 成本（分）

    // 今日统计
    private final AtomicLong todayTokens = new AtomicLong(0);
    private final AtomicLong todayRequests = new AtomicLong(0);
    private final AtomicLong todayCost = new AtomicLong(0);

    // 按模型统计
    private final ConcurrentHashMap<String, ModelStats> modelStats = new ConcurrentHashMap<>();

    // 按操作类型统计
    private final ConcurrentHashMap<String, OperationStats> operationStats = new ConcurrentHashMap<>();

    private LocalDateTime lastUpdateTime;

    public TokenStats() {
        this.lastUpdateTime = LocalDateTime.now();
    }

    /**
     * 记录 Token 使用
     */
    public void recordUsage(int promptTokens, int completionTokens, String model) {
        int totalTokens = promptTokens + completionTokens;
        double cost = calculateCost(totalTokens, model);

        // 更新总计
        this.totalTokens.addAndGet(totalTokens);
        this.totalRequests.incrementAndGet();
        this.totalCost.addAndGet((long) (cost * 100)); // 转为分

        // 更新今日统计（简化处理，实际应该按日期重置）
        this.todayTokens.addAndGet(totalTokens);
        this.todayRequests.incrementAndGet();
        this.todayCost.addAndGet((long) (cost * 100));

        // 更新模型统计
        ModelStats modelStat = modelStats.computeIfAbsent(model, k -> new ModelStats(model));
        modelStat.getTotalTokens().addAndGet(totalTokens);
        modelStat.getRequestCount().incrementAndGet();
        modelStat.getTotalCost().addAndGet((long) (cost * 100));
        modelStat.setLastUsed(LocalDateTime.now());

        // 更新操作统计（根据模型判断操作类型）
        String operation = inferOperation(model);
        OperationStats opStat = operationStats.computeIfAbsent(operation, k -> new OperationStats(operation));
        opStat.getTokenCount().addAndGet(totalTokens);
        opStat.getRequestCount().incrementAndGet();
        opStat.setLastUsed(LocalDateTime.now());

        this.lastUpdateTime = LocalDateTime.now();

        log.debug("Token 使用记录: 模型={}, Token={}, 成本=${:.4f}", model, totalTokens, cost);
    }

    /**
     * 计算成本（简化版本）
     * 实际成本请参考 OpenAI 官方定价
     */
    private double calculateCost(int tokens, String model) {
        // 简化定价（单位：美元/1K tokens）
        double pricePer1K = 0.002; // 默认 gpt-3.5-turbo 价格
        if (model.contains("gpt-4")) {
            pricePer1K = 0.03;
        } else if (model.contains("gpt-3.5-turbo")) {
            pricePer1K = 0.002;
        }
        return (tokens / 1000.0) * pricePer1K;
    }

    /**
     * 根据模型推断操作类型
     */
    private String inferOperation(String model) {
        if (model.contains("gpt-3.5")) {
            return "摘要生成";
        } else if (model.contains("gpt-4")) {
            return "深度分析";
        }
        return "通用处理";
    }

    /**
     * 获取成本报告
     */
    public CostReport getCostReport() {
        CostReport report = new CostReport();
        report.setTotalTokens(totalTokens.get());
        report.setTotalRequests(totalRequests.get());
        report.setTotalCost(totalCost.get() / 100.0); // 转为美元
        report.setTodayTokens(todayTokens.get());
        report.setTodayRequests(todayRequests.get());
        report.setTodayCost(todayCost.get() / 100.0);
        report.setModelStats(modelStats.values());
        report.setOperationStats(operationStats.values());
        report.setLastUpdateTime(lastUpdateTime);
        return report;
    }

    /**
     * 检查是否超出预算
     */
    public boolean isWithinBudget(double dailyBudget) {
        double todayCost = this.todayCost.get() / 100.0;
        return todayCost < dailyBudget;
    }

    /**
     * 重置今日统计
     */
    public void resetDailyStats() {
        todayTokens.set(0);
        todayRequests.set(0);
        todayCost.set(0);
        log.info("今日 Token 统计已重置");
    }

    /**
     * 模型统计
     */
    @Data
    public static class ModelStats {
        private String model;
        private AtomicLong totalTokens = new AtomicLong(0);
        private AtomicLong requestCount = new AtomicLong(0);
        private AtomicLong totalCost = new AtomicLong(0); // 分
        private LocalDateTime lastUsed;

        public ModelStats(String model) {
            this.model = model;
        }
    }

    /**
     * 操作统计
     */
    @Data
    public static class OperationStats {
        private String operation;
        private AtomicLong tokenCount = new AtomicLong(0);
        private AtomicLong requestCount = new AtomicLong(0);
        private LocalDateTime lastUsed;

        public OperationStats(String operation) {
            this.operation = operation;
        }
    }

    /**
     * 成本报告
     */
    @Data
    public static class CostReport {
        private long totalTokens;
        private long totalRequests;
        private double totalCost;
        private long todayTokens;
        private long todayRequests;
        private double todayCost;
        private Iterable<ModelStats> modelStats;
        private Iterable<OperationStats> operationStats;
        private LocalDateTime lastUpdateTime;
    }
}
