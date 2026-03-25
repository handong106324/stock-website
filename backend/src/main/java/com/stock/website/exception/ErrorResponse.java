package com.stock.website.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 错误响应对象
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    /**
     * 时间戳
     */
    private LocalDateTime timestamp;
    
    /**
     * HTTP状态码
     */
    private int status;
    
    /**
     * 错误类型
     */
    private String error;
    
    /**
     * 错误代码
     */
    private String errorCode;
    
    /**
     * 错误消息
     */
    private String message;
    
    /**
     * 请求路径
     */
    private String path;
    
    /**
     * 详细错误信息（可选）
     */
    private Map<String, String> errors;
    
    /**
     * 堆栈跟踪（仅开发环境）
     */
    private String trace;
    
    /**
     * 创建默认错误响应
     */
    public static ErrorResponse defaultError(String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(500)
                .error("Internal Server Error")
                .errorCode("INTERNAL_ERROR")
                .message(message)
                .path(path)
                .build();
    }
    
    /**
     * 创建验证错误响应
     */
    public static ErrorResponse validationError(Map<String, String> errors, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(400)
                .error("Bad Request")
                .errorCode("VALIDATION_ERROR")
                .message("参数验证失败")
                .errors(errors)
                .path(path)
                .build();
    }
    
    /**
     * 创建认证错误响应
     */
    public static ErrorResponse authenticationError(String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(401)
                .error("Unauthorized")
                .errorCode("AUTHENTICATION_FAILED")
                .message(message)
                .path(path)
                .build();
    }
    
    /**
     * 创建权限错误响应
     */
    public static ErrorResponse authorizationError(String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(403)
                .error("Forbidden")
                .errorCode("AUTHORIZATION_FAILED")
                .message(message)
                .path(path)
                .build();
    }
    
    /**
     * 创建资源未找到错误响应
     */
    public static ErrorResponse notFoundError(String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(404)
                .error("Not Found")
                .errorCode("RESOURCE_NOT_FOUND")
                .message(message)
                .path(path)
                .build();
    }
    
    /**
     * 创建冲突错误响应
     */
    public static ErrorResponse conflictError(String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(409)
                .error("Conflict")
                .errorCode("CONFLICT")
                .message(message)
                .path(path)
                .build();
    }
}