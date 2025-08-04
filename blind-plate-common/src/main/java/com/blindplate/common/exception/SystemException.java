package com.blindplate.common.exception;

/**
 * 系统异常类
 */
public class SystemException extends RuntimeException {
    
    private String errorCode;
    
    public SystemException(String message) {
        super(message);
        this.errorCode = "SYSTEM_ERROR";
    }
    
    public SystemException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public SystemException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}