package com.techinsight.notification;

import com.techinsight.ai.TokenStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 邮件通知服务
 *
 * @author TechInsight Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@techinsight.com}")
    private String fromEmail;

    @Value("${techinsight.notification.to-email:admin@techinsight.com}")
    private String toEmail;

    @Value("${techinsight.notification.enabled:false}")
    private boolean enabled;

    /**
     * 发送 API 余额不足通知
     */
    public void sendLowBalanceAlert(double currentBalance, double threshold) {
        if (!enabled) {
            log.info("邮件通知未启用，跳过发送");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("⚠️ OpenAI API 余额不足提醒");

            String content = String.format("""
亲爱的管理员，

OpenAI API 账户余额即将不足，具体情况如下：

当前余额：$%.2f
预警阈值：$%.2f
提醒时间：%s

请及时充值以避免影响系统正常运行。

TechInsight AI Platform
""",
                    currentBalance,
                    threshold,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            message.setText(content);
            mailSender.send(message);

            log.info("余额不足邮件已发送: 当前=${}, 阈值=${}", currentBalance, threshold);

        } catch (Exception e) {
            log.error("发送余额不足邮件失败", e);
        }
    }

    /**
     * 发送采集失败通知
     */
    public void sendCrawlFailureAlert(String source, String error) {
        if (!enabled) {
            log.info("邮件通知未启用，跳过发送");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("❌ 数据采集失败提醒 - " + source);

            String content = String.format("""
亲爱的管理员，

数据采集任务执行失败，具体情况如下：

数据源：%s
失败时间：%s
错误信息：%s

请检查相关配置和网络连接。

TechInsight AI Platform
""",
                    source,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    error);

            message.setText(content);
            mailSender.send(message);

            log.info("采集失败邮件已发送: {}", source);

        } catch (Exception e) {
            log.error("发送采集失败邮件失败", e);
        }
    }

    /**
     * 发送系统异常通知
     */
    public void sendSystemAlert(String title, String message) {
        if (!enabled) {
            log.info("邮件通知未启用，跳过发送");
            return;
        }

        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(fromEmail);
            email.setTo(toEmail);
            email.setSubject("🚨 系统异常提醒 - " + title);

            String content = String.format("""
亲爱的管理员，

系统发生异常，具体情况如下：

异常标题：%s
异常详情：%s
发生时间：%s

请及时处理。

TechInsight AI Platform
""",
                    title,
                    message,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            email.setText(content);
            mailSender.send(email);

            log.info("系统异常邮件已发送: {}", title);

        } catch (Exception e) {
            log.error("发送系统异常邮件失败", e);
        }
    }

    /**
     * 发送日报摘要
     */
    public void sendDailyBrief(String brief, int articleCount) {
        if (!enabled) {
            log.info("邮件通知未启用，跳过发送");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("📰 今日技术动态摘要 - " + articleCount + " 篇文章");

            String content = String.format("""
亲爱的用户，

以下是今日技术动态摘要：

%s

---

共采集 %d 篇文章，已通过 AI 智能过滤和分析。

TechInsight AI Platform
""",
                    brief,
                    articleCount);

            message.setText(content);
            mailSender.send(message);

            log.info("日报摘要邮件已发送: {} 篇文章", articleCount);

        } catch (Exception e) {
            log.error("发送日报摘要邮件失败", e);
        }
    }

    /**
     * 发送每日成本报告
     */
    public void sendDailyCostReport(TokenStats.CostReport report) {
        if (!enabled) {
            log.info("邮件通知未启用，跳过发送");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("💰 每日成本报告 - $" + String.format("%.2f", report.getTodayCost()));

            StringBuilder content = new StringBuilder();
            content.append("亲爱的管理员，\n\n");
            content.append("以下是今日 Token 使用成本报告：\n\n");
            content.append(String.format("今日 Token 使用：%d\n", report.getTodayTokens()));
            content.append(String.format("今日请求数：%d\n", report.getTodayRequests()));
            content.append(String.format("今日成本：$%.2f\n\n", report.getTodayCost()));
            content.append(String.format("历史累计成本：$%.2f\n", report.getTotalCost()));
            content.append(String.format("历史累计请求：%d\n\n", report.getTotalRequests()));

            content.append("按模型统计：\n");
            if (report.getModelStats() != null) {
                report.getModelStats().forEach(stat -> {
                    content.append(String.format("  - %s: %d tokens, $%.2f\n",
                            stat.getModel(),
                            stat.getTotalTokens(),
                            stat.getTotalCost().longValue() / 100.0));
                });
            }

            content.append("\n按操作统计：\n");
            if (report.getOperationStats() != null) {
                report.getOperationStats().forEach(stat -> {
                    content.append(String.format("  - %s: %d 次请求, %d tokens\n",
                            stat.getOperation(),
                            stat.getRequestCount(),
                            stat.getTokenCount()));
                });
            }

            content.append("\n\nTechInsight AI Platform");

            message.setText(content.toString());
            mailSender.send(message);

            log.info("每日成本报告已发送: ${}", report.getTodayCost());

        } catch (Exception e) {
            log.error("发送成本报告邮件失败", e);
        }
    }
}
