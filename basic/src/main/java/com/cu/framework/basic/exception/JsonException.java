package com.cu.framework.basic.exception;

/**
 * JSON 序列化或反序列化失败异常：通用 JSON 工具直接抛出本异常，不包装为业务异常
 *
 * @author kewen
 * @since 2026-12-30
 */
public class JsonException extends RuntimeException {

    public JsonException(String message) {
        super(message);
    }

    public JsonException(String message, Throwable cause) {
        super(message, cause);
    }

    public JsonException(Throwable cause) {
        super(cause);
    }
}
