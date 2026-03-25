package com.stock.website.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * API异常基类
 */
@Getter
public class ApiException extends RuntimeException {
    
    private final HttpStatus status;
    private final String errorCode;
    
    public ApiException(String message) {
        this(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
    
    public ApiException(String message, HttpStatus status) {
        this(message, status, status.name());
    }
    
    public ApiException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
    
    public ApiException(String message, Throwable cause) {
        this(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST", cause);
    }
    
    public ApiException(String message, HttpStatus status, String errorCode, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }
}