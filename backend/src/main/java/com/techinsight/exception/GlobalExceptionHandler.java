package com.techinsight.exception;

import com.techinsight.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;

/**
 * 全局异常处理器
 *
 * @author TechInsight Team
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage(), e);
        return ResponseEntity.status(e.getStatus())
                .body(Result.error(e.getCode(), e.getMessage()));
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        log.error("参数校验异常: {}", e.getMessage(), e);
        String message = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : "参数校验失败";
        return Result.badRequest();
    }

    /**
     * 处理 IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("参数异常: {}", e.getMessage(), e);
        return Result.badRequest();
    }

    /**
     * 处理 RuntimeException
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常: {}", e.getMessage(), e);
        return Result.error("系统内部错误");
    }

    /**
     * 处理 Exception
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return Result.error("系统异常，请联系管理员");
    }

    /**
     * 业务异常类
     */
    public static class BusinessException extends RuntimeException {
        private final int code;
        private final HttpStatus status;

        public BusinessException(String message) {
            super(message);
            this.code = 500;
            this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        public BusinessException(String message, HttpStatus status) {
            super(message);
            this.code = status.value();
            this.status = status;
        }

        public BusinessException(int code, String message) {
            super(message);
            this.code = code;
            this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        public BusinessException(int code, String message, HttpStatus status) {
            super(message);
            this.code = code;
            this.status = status;
        }

        public int getCode() {
            return code;
        }

        public HttpStatus getStatus() {
            return status;
        }
    }

    /**
     * 错误响应 DTO
     */
    public static class ErrorResponse {
        private int code;
        private String message;
        private String timestamp;
        private String path;

        public ErrorResponse() {
            this.timestamp = LocalDateTime.now().toString();
        }

        public ErrorResponse(int code, String message, String path) {
            this();
            this.code = code;
            this.message = message;
            this.path = path;
        }

        // Getters and Setters
        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }
}
