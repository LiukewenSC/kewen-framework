package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.exception.JsonException;
import com.cu.framework.basic.utils.JsonUtil;
import tools.jackson.core.type.TypeReference;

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
     * 规范化并校验值类型：去空白；空值默认 TEXT；仅允许 TEXT/NUMBER/LIST/BOOLEAN 四种。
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
     * 校验并规范化类型专属配置，只保留当前值类型适用的配置项：
     * TEXT 保留正整数 maxLength；NUMBER 保留规范化后的十进制 maxValue；
     * LIST 保留有序且去重校验后的 options；BOOLEAN 不需要额外配置。
     * 不适用的配置列统一归一化为 null 或空列表。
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
                // TEXT 必须提供正整数最大长度；maxValue/options 不适用于该类型，归一化为 null/空
                if (maxLength == null || maxLength <= 0) {
                    throw new BizException("TEXT最大长度必须为正整数");
                }
                return new ValueSpec(type, maxLength, null, Collections.emptyList());
            case DictTypeConstant.VALUE_TYPE_NUMBER:
                // NUMBER 必须提供合法十进制最大值并规范化；不设置长度与选项
                return new ValueSpec(type, null, requireDecimal(maxValue, "最大值为合法十进制数"), Collections.emptyList());
            case DictTypeConstant.VALUE_TYPE_LIST:
                // LIST 必须有非空且 value 唯一的选项列表，丢弃大小限制与最大值
                List<DictOption> normalizedOptions = normalizeOptions(options);
                return new ValueSpec(type, null, null, normalizedOptions);
            case DictTypeConstant.VALUE_TYPE_BOOLEAN:
                // BOOLEAN 只存 true/false，不需要大小限制
                return new ValueSpec(type, null, null, Collections.emptyList());
            default:
                throw new BizException("不支持的值类型: " + type);
        }
    }

    /**
     * 校验并规范化待保存的字典值或默认值，空白返回 null 表示清除/无默认值。
     * 所有值最终都以字符串表达；TEXT 长度按明文字符数计算，NUMBER 保存前规范化。
     *
     * @param spec     定义约束
     * @param rawValue 原始字符串值
     * @return 规范化后的值，空白时为 null
     */
    public static String normalizeValue(ValueSpec spec, String rawValue) {
        if (spec == null) {
            throw new BizException("字典定义约束不能为空");
        }
        // 空白值统一按“清除/未设置”处理，由调用方决定删除显式值或回退默认值
        if (isBlank(rawValue)) {
            return null;
        }
        switch (spec.valueType()) {
            case DictTypeConstant.VALUE_TYPE_TEXT:
                // TEXT：按明文字符数校验长度，不做 trim，保留用户原始文本
                if (rawValue.length() > spec.maxLength()) {
                    throw new BizException("文本长度不能超过" + spec.maxLength());
                }
                return rawValue;
            case DictTypeConstant.VALUE_TYPE_NUMBER:
                // NUMBER：先校验十进制格式并规范化，再与规范化后的 maxValue 比较
                String normalized = requireDecimal(rawValue, "数字格式不正确");
                if (new BigDecimal(normalized).compareTo(new BigDecimal(spec.maxValue())) > 0) {
                    throw new BizException("数字不能超过最大值" + spec.maxValue());
                }
                return normalized;
            case DictTypeConstant.VALUE_TYPE_LIST:
                // LIST：值必须严格等于当前配置中某个选项的 value（不接受 label 或已移除选项）
                for (DictOption option : spec.options()) {
                    if (option.value().equals(rawValue)) {
                        return rawValue;
                    }
                }
                throw new BizException("值不在可选列表中");
            case DictTypeConstant.VALUE_TYPE_BOOLEAN:
                // BOOLEAN：只接受严格的小写 true/false 字符串
                if (!"true".equals(rawValue) && !"false".equals(rawValue)) {
                    throw new BizException("布尔值仅支持true或false");
                }
                return rawValue;
            default:
                throw new BizException("不支持的值类型: " + spec.valueType());
        }
    }

    /**
     * 校验并规范化列表选项：按提交顺序保留，value/label 去空白后不能为空，value 不能重复。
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
            // 以 trim 后的 value 判重，保证存储值与校验值一致
            String value = option.value().trim();
            if (!seen.add(value)) {
                throw new BizException("列表选项值不能重复: " + value);
            }
            result.add(new DictOption(value, option.label().trim()));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * 校验并规范化十进制字符串：仅接受可选负号、数字与小数部分，
     * 不允许空白、正号、千分位或科学计数法。
     * 规范化步骤：BigDecimal 解析 → 去末尾小数零 → 普通十进制字符串（不使用指数），负零统一为 0。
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
        // stripTrailingZeros 去除多余小数零，toPlainString 避免输出指数形式
        String normalized = decimal.stripTrailingZeros().toPlainString();
        // BigDecimal 的 -0 规范化为单个 0，保证默认值比较与存储稳定
        return "-0".equals(normalized) ? "0" : normalized;
    }

    /**
     * 选项序列化为 JSON 存储值；序列化失败由 JsonUtil 抛 JsonException，
     * 这里转换为字典领域业务异常，保持接口错误语义。
     *
     * @param options 已规范化选项
     * @return JSON 字符串，空时为 null
     */
    public static String serializeOptions(List<DictOption> options) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        try {
            return JsonUtil.toJson(options);
        } catch (JsonException ex) {
            throw new BizException("列表选项序列化失败");
        }
    }

    /**
     * 从定义存储的 JSON 解析选项，并在此处完成字典领域格式校验：
     * 空白返回空列表；非法 JSON、空元素、空 value/label 统一抛业务异常。
     *
     * @param json 存储 JSON
     * @return 选项列表，空时返回空列表
     */
    public static List<DictOption> deserializeOptions(String json) {
        if (isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<DictOption> parsed = JsonUtil.fromJson(json, OPTION_LIST_TYPE);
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
        } catch (JsonException ex) {
            // 通用 JSON 工具只抛 JsonException，这里按字典配置格式错误转换为业务异常
            throw new BizException("列表选项格式不正确");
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
