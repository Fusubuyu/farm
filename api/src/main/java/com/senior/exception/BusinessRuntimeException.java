package com.senior.exception;

import lombok.Data;

/**
 * 业务异常
 */
@Data
public final class BusinessRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误提示
     */
    private String message;

    /**
     * 空构造方法，避免反序列化问题
     */
    public BusinessRuntimeException() {
    }

    public BusinessRuntimeException(String message) {
        this.message = message;
    }

    public BusinessRuntimeException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
