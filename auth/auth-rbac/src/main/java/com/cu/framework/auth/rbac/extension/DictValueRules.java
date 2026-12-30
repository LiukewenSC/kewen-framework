package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 数据字典共享规则：定义配置校验与规范化、值保存校验与规范化、列表选项 JSON 读写。
 * 由定义管理服务与值服务共用，保证入参与默认值使用同一套规则。
 *
 * @author kewen
 * @since 2026-12-29
 */
public final class DictValueRules {

    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^-?\\d+(\\.\\d+)?$");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<List<DictOption>> OPTION_LIST_TYPE = new TypeReference<>() {
    };

    private DictValueRules() {
    }

    /**
     * 校验并规范化后的字典定义约束
     *
     * @param valueType 规范化值类型
     * @param maxLength TEXT 最大明文长度，其它类型为 null
     * @param maxValue  NUMBER 规范化最大十进制值，其它类型为 null
     * @param options   LIST 选项，其它类型为空列表
     */
    public record ValueSpec(String valueType, Integer maxLength, String maxValue, List<DictOption> options) {
    }

    /**
     * 规范化并校验值类型，空值类型默认 TEXT
     *
     * @param valueType 原始值类型
     * @return 规范化值类型
     */
    public static String normalizeValueType(String valueType) {
        if (isBlank(valueType)) {
            return DictTypeConstant.VALUE_TYPE_TEXT;
        }
        String normalized = valueType.trim();
        if (!DictTypeConstant.VALUE_TYPE_TEXT.equals(normalized)
                && !DictTypeConstant.VALUE_TYPE_NUMBER.equals(normalized)
                && !DictTypeConstant.VALUE_TYPE_LIST.equals(normalized)
                && !DictTypeConstant.VALUE_TYPE_BOOLEAN.equals(normalized)) {
            throw new BizException("不支持的值类型: " + normalized);
        }
        return normalized;
    }

    /**
     * 校验并规范化类型专属配置
     *
     * @param valueType 值类型
     * @param maxLength 最大明文长度
     * @param maxValue  最大十进制值
     * @param options   列表选项
     * @return 规范化约束
     */
    public static ValueSpec normalizeSpec(String valueType, Integer maxLength, String maxValue,
                                          List<DictOption> options) {
        String type = normalizeValueType(valueType);
        switch (type) {
            case DictTypeConstant.VALUE_TYPE_TEXT:
                if (maxLength == null || maxLength <= 0) {
                    throw new BizException("TEXT最大长度必须为正整数");
                }
                return new ValueSpec(type, maxLength, null, Collections.emptyList());
            case DictTypeConstant.VALUE_TYPE_NUMBER:
                return new ValueSpec(type, null, requireDecimal(maxValue, "最大值为合法十进制数"), Collections.emptyList());
            case DictTypeConstant.VALUE_TYPE_LIST:
                List<DictOption> normalizedOptions = normalizeOptions(options);
                return new ValueSpec(type, null, null, normalizedOptions);
            case DictTypeConstant.VALUE_TYPE_BOOLEAN:
                return new ValueSpec(type, null, null, Collections.emptyList());
            default:
                throw new BizException("不支持的值类型: " + type);
        }
    }

    /**
     * 校验并规范化待保存的字典值或默认值，空白返回 null 表示清除/无默认值
     *
     * @param spec     定义约束
     * @param rawValue 原始字符串值
     * @return 规范化后的值，空白时为 null
     */
    public static String normalizeValue(ValueSpec spec, String rawValue) {
        if (spec == null) {
            throw new BizException("字典定义约束不能为空");
        }
        if (isBlank(rawValue)) {
            return null;
        }
        switch (spec.valueType()) {
            case DictTypeConstant.VALUE_TYPE_TEXT:
                if (rawValue.length() > spec.maxLength()) {
                    throw new BizException("文本长度不能超过" + spec.maxLength());
                }
                return rawValue;
            case DictTypeConstant.VALUE_TYPE_NUMBER:
                String normalized = requireDecimal(rawValue, "数字格式不正确");
                if (new BigDecimal(normalized).compareTo(new BigDecimal(spec.maxValue())) > 0) {
                    throw new BizException("数字不能超过最大值" + spec.maxValue());
                }
                return normalized;
            case DictTypeConstant.VALUE_TYPE_LIST:
                for (DictOption option : spec.options()) {
                    if (option.value().equals(rawValue)) {
                        return rawValue;
                    }
                }
                throw new BizException("值不在可选列表中");
            case DictTypeConstant.VALUE_TYPE_BOOLEAN:
                if (!"true".equals(rawValue) && !"false".equals(rawValue)) {
                    throw new BizException("布尔值仅支持true或false");
                }
                return rawValue;
            default:
                throw new BizException("不支持的值类型: " + spec.valueType());
        }
    }

    /**
     * 校验并规范化列表选项
     *
     * @param options 原始选项
     * @return 有序且去空白后的选项
     */
    public static List<DictOption> normalizeOptions(List<DictOption> options) {
        if (options == null || options.isEmpty()) {
            throw new BizException("列表选项不能为空");
        }
        List<DictOption> result = new ArrayList<>(options.size());
        Set<String> seen = new HashSet<>();
        for (DictOption option : options) {
            if (option == null) {
                throw new BizException("列表选项不能为空");
            }
            if (isBlank(option.value())) {
                throw new BizException("列表选项值不能为空");
            }
            if (isBlank(option.label())) {
                throw new BizException("列表选项标签不能为空");
            }
            String value = option.value().trim();
            if (!seen.add(value)) {
                throw new BizException("列表选项值不能重复: " + value);
            }
            result.add(new DictOption(value, option.label().trim()));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * 校验并规范化十进制字符串：仅接受可选负号、数字与小数部分，不使用科学计数法
     *
     * @param raw 原始字符串
     * @param message 非法时的错误提示
     * @return 规范化十进制字符串
     */
    public static String requireDecimal(String raw, String message) {
        if (raw == null || !DECIMAL_PATTERN.matcher(raw).matches()) {
            throw new BizException(message);
        }
        BigDecimal decimal;
        try {
            decimal = new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            throw new BizException(message);
        }
        String normalized = decimal.stripTrailingZeros().toPlainString();
        return "-0".equals(normalized) ? "0" : normalized;
    }

    /**
     * 选项序列化为 JSON 存储值
     *
     * @param options 已规范化选项
     * @return JSON 字符串，空时为 null
     */
    public static String serializeOptions(List<DictOption> options) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(options);
        } catch (RuntimeException ex) {
            throw new BizException("列表选项序列化失败");
        }
    }

    /**
     * 从定义存储的 JSON 解析选项
     *
     * @param json 存储 JSON
     * @return 选项列表，空时返回空列表
     */
    public static List<DictOption> deserializeOptions(String json) {
        if (isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<DictOption> parsed = OBJECT_MAPPER.readValue(json, OPTION_LIST_TYPE);
            if (parsed == null) {
                return Collections.emptyList();
            }
            List<DictOption> result = new ArrayList<>(parsed.size());
            for (DictOption option : parsed) {
                if (option == null || isBlank(option.value()) || isBlank(option.label())) {
                    throw new BizException("列表选项格式不正确");
                }
                result.add(new DictOption(option.value(), option.label()));
            }
            return Collections.unmodifiableList(result);
        } catch (BizException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new BizException("列表选项格式不正确");
        }
    }

    /**
     * 脱敏规则配置序列化为 JSON 存储值
     *
     * @param config 已规范化规则配置
     * @return JSON 字符串，空时为 null
     */
    public static String serializeMaskConfig(DictMaskConfig config) {
        if (config == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(config);
        } catch (RuntimeException ex) {
            throw new BizException("脱敏规则序列化失败");
        }
    }

    /**
     * 从定义存储的 JSON 解析脱敏规则配置
     *
     * @param json 存储 JSON
     * @return 规则配置，空时返回 null
     */
    public static DictMaskConfig deserializeMaskConfig(String json) {
        if (isBlank(json)) {
            return null;
        }
        try {
            DictMaskConfig parsed = OBJECT_MAPPER.readValue(json, DictMaskConfig.class);
            if (parsed == null || isBlank(parsed.type())) {
                throw new BizException("脱敏规则配置格式不正确");
            }
            return parsed;
        } catch (BizException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new BizException("脱敏规则配置格式不正确");
        }
    }

    /**
     * 判断字符串是否为 null 或空白
     *
     * @param value 字符串
     * @return 空白返回 true
     */
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
