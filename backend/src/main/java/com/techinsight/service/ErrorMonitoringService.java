package com.techinsight.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 错误监控服务
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
public class ErrorMonitoringService {

    private final JavaMailSender mailSender;

    @Value("${techinsight.error.email-notification.enabled:false}")
    private boolean emailNotificationEnabled;

    @Value("${techinsight.error.email-notification.threshold:ERROR}")
    private String emailThreshold;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${techinsight.error.log-level:WARN}")
    private String logLevel;

    @Value("${techinsight.error.stack-trace:true}")
    private boolean stackTraceEnabled;

    public ErrorMonitoringService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * 记录错误
     */
    public void logError(String message, Throwable throwable, ErrorContext context) {
        // 过滤敏感信息
        String sanitizedMessage = sanitizeMessage(message);

        // 根据错误级别决定日志级别
        switch (context.getLevel()) {
            case ERROR:
                if (stackTraceEnabled) {
                    log.error("[{}] {}", context.getCategory(), sanitizedMessage, throwable);
                } else {
                    log.error("[{}] {}", context.getCategory(), sanitizedMessage);
                }
                break;
            case WARN:
                log.warn("[{}] {}", context.getCategory(), sanitizedMessage);
                break;
            case INFO:
                log.info("[{}] {}", context.getCategory(), sanitizedMessage);
                break;
        }

        // 检查是否需要发送邮件通知
        if (shouldSendNotification(context)) {
            sendErrorNotification(sanitizedMessage, throwable, context);
        }

        // 记录到监控系统（如果有）
        recordToMonitoringSystem(sanitizedMessage, throwable, context);
    }

    /**
     * 记录业务错误
     */
    public void logBusinessError(String message, ErrorContext context) {
        logError("Business Error: " + message, null, context);
    }

    /**
     * 记录系统错误
     */
    public void logSystemError(String message, Throwable throwable, ErrorContext context) {
        logError("System Error: " + message, throwable, context);
    }

    /**
     * 记录API错误
     */
    public void logApiError(String endpoint, String method, int statusCode, String message, ErrorContext context) {
        Map<String, Object> details = new HashMap<>();
        details.put("endpoint", endpoint);
        details.put("method", method);
        details.put("statusCode", statusCode);

        ErrorContext apiContext = ErrorContext.builder()
                .category("API")
                .level(ErrorLevel.ERROR)
                .userId(context.getUserId())
                .requestId(context.getRequestId())
                .details(details)
                .build();

        logError("API Error: " + message, null, apiContext);
    }

    /**
     * 记录数据库错误
     */
    public void logDatabaseError(String operation, String table, String message, ErrorContext context) {
        Map<String, Object> details = new HashMap<>();
        details.put("operation", operation);
        details.put("table", table);

        ErrorContext dbContext = ErrorContext.builder()
                .category("DATABASE")
                .level(ErrorLevel.ERROR)
                .userId(context.getUserId())
                .requestId(context.getRequestId())
                .details(details)
                .build();

        logError("Database Error: " + message, null, dbContext);
    }

    /**
     * 记录性能问题
     */
    public void logPerformanceIssue(String operation, long duration, long threshold, ErrorContext context) {
        Map<String, Object> details = new HashMap<>();
        details.put("operation", operation);
        details.put("duration", duration);
        details.put("threshold", threshold);

        ErrorLevel level = duration > threshold * 2 ? ErrorLevel.ERROR :
                          duration > threshold ? ErrorLevel.WARN : ErrorLevel.INFO;

        ErrorContext perfContext = ErrorContext.builder()
                .category("PERFORMANCE")
                .level(level)
                .userId(context.getUserId())
                .requestId(context.getRequestId())
                .details(details)
                .build();

        logError("Performance Issue: " + operation + " took " + duration + "ms", null, perfContext);
    }

    /**
     * 过滤敏感信息
     */
    private String sanitizeMessage(String message) {
        String sanitized = message;

        // 过滤常见的敏感字段
        String[] sensitiveFields = {"password", "token", "api-key", "secret", "credential"};
        for (String field : sensitiveFields) {
            sanitized = sanitized.replaceAll("(?i)" + field + "\\s*[:=]\\s*[^\\s,}]+", field + ": ***");
        }

        return sanitized;
    }

    /**
     * 判断是否应该发送邮件通知
     */
    private boolean shouldSendNotification(ErrorContext context) {
        if (!emailNotificationEnabled) {
            return false;
        }

        // 只在 ERROR 级别且配置允许的情况下发送
        if (context.getLevel() == ErrorLevel.ERROR && "ERROR".equalsIgnoreCase(emailThreshold)) {
            return true;
        }

        return false;
    }

    /**
     * 发送错误邮件通知
     */
    private void sendErrorNotification(String message, Throwable throwable, ErrorContext context) {
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(fromEmail);
            email.setTo(fromEmail);
            email.setSubject("[" + context.getLevel() + "] " + context.getCategory() + " - " + message);

            StringBuilder emailBody = new StringBuilder();
            emailBody.append("错误时间: ").append(LocalDateTime.now()).append("\n");
            emailBody.append("错误类别: ").append(context.getCategory()).append("\n");
            emailBody.append("错误级别: ").append(context.getLevel()).append("\n");
            emailBody.append("错误信息: ").append(message).append("\n");

            if (context.getUserId() != null) {
                emailBody.append("用户ID: ").append(context.getUserId()).append("\n");
            }

            if (context.getRequestId() != null) {
                emailBody.append("请求ID: ").append(context.getRequestId()).append("\n");
            }

            if (throwable != null && stackTraceEnabled) {
                emailBody.append("\n堆栈跟踪:\n");
                emailBody.append(getStackTrace(throwable));
            }

            email.setText(emailBody.toString());
            mailSender.send(email);

            log.info("错误通知邮件已发送: {}", message);

        } catch (Exception e) {
            log.error("发送错误通知邮件失败", e);
        }
    }

    /**
     * 获取堆栈跟踪字符串
     */
    private String getStackTrace(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append("\n");

        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append("    at ").append(element.toString()).append("\n");
        }

        return sb.toString();
    }

    /**
     * 记录到监控系统
     */
    private void recordToMonitoringSystem(String message, Throwable throwable, ErrorContext context) {
        // TODO: 集成监控系统，如 Prometheus, Grafana, ELK 等
        // 这里可以添加发送指标到监控系统的逻辑

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("timestamp", System.currentTimeMillis());
        metrics.put("category", context.getCategory());
        metrics.put("level", context.getLevel().toString());
        metrics.put("message", message);

        // 发送指标到监控系统
        // metricsService.recordError(metrics);
    }
}
