package com.blindplate.common.exception;

/**
 * 集成异常类
 */
public class IntegrationException extends RuntimeException {
    
    private String errorCode;
    
    public IntegrationException(String message) {
        super(message);
        this.errorCode = "INTEGRATION_ERROR";
    }
    
    public IntegrationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public IntegrationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}