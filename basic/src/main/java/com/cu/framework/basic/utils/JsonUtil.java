package com.cu.framework.basic.utils;

import com.cu.framework.basic.exception.JsonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * JSON 序列化与反序列化工具：基于 Jackson，静态共享线程安全的 ObjectMapper。
 * 失败时抛出独立的 {@link JsonException}，不抛出业务异常。
 *
 * @author kewen
 * @since 2026-12-30
 */
public final class JsonUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonUtil() {
    }

    /**
     * 对象序列化为 JSON 字符串
     *
     * @param value 待序列化对象，null 返回 null
     * @return JSON 字符串
     */
    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (RuntimeException ex) {
            throw new JsonException("JSON序列化失败", ex);
        }
    }

    /**
     * JSON 字符串反序列化为指定类型
     *
     * @param json JSON 字符串，null 或空白返回 null
     * @param type 目标类型
     * @param <T>  目标泛型
     * @return 反序列化结果
     */
    public static <T> T fromJson(String json, Class<T> type) {
        if (isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, type);
        } catch (RuntimeException ex) {
            throw new JsonException("JSON反序列化失败", ex);
        }
    }

    /**
     * JSON 字符串反序列化为带泛型的类型
     *
     * @param json          JSON 字符串，null 或空白返回 null
     * @param typeReference 目标泛型类型引用
     * @param <T>           目标泛型
     * @return 反序列化结果
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (RuntimeException ex) {
            throw new JsonException("JSON反序列化失败", ex);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
