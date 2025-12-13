package com.techinsight.service;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 错误上下文
 *
 * @author TechInsight Team
 */
@Data
@Builder
public class ErrorContext {
    /**
     * 错误类别
     */
    private String category;

    /**
     * 错误级别
     */
    private ErrorLevel level;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 请求ID
     */
    private String requestId;

    /**
     * 额外的错误详情
     */
    private Map<String, Object> details;
}
