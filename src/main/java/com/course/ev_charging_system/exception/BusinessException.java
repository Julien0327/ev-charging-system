package com.course.ev_charging_system.exception;

import lombok.Getter;

/**
 * 自定义业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务状态码 */
    private final Integer code;

    /**
     * 使用默认状态码 500
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 自定义状态码和消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 自定义状态码、消息和原始异常
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
