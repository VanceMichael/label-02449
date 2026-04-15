package com.student.exception;

/**
 * 参数验证异常类
 */
public class ValidationException extends BusinessException {
    
    public ValidationException(String message) {
        super(400, message);
    }
}
