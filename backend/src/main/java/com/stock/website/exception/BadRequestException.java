package com.stock.website.exception;

import org.springframework.http.HttpStatus;

/**
 * 请求参数错误异常
 */
public class BadRequestException extends ApiException {
    
    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
    
    public BadRequestException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST", cause);
    }
}