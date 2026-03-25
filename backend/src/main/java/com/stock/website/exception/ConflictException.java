package com.stock.website.exception;

import org.springframework.http.HttpStatus;

/**
 * 资源冲突异常（如用户名、邮箱已存在）
 */
public class ConflictException extends ApiException {
    
    public ConflictException(String message) {
        super(message, HttpStatus.CONFLICT, "CONFLICT");
    }
    
    public ConflictException(String message, Throwable cause) {
        super(message, HttpStatus.CONFLICT, "CONFLICT", cause);
    }
}