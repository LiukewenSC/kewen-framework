package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.exception.JsonException;
import com.cu.framework.basic.utils.JsonUtil;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 展示脱敏规则解析服务：按顺序收集策略 Bean（高优先级在前），负责规则类型解析、
 * 配置校验归一化与脱敏调用。未注册的规则类型直接报错，不回退明文。
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictMaskService {

    private final List<DictMaskStrategy> strategies;

    public DictMaskService(List<DictMaskStrategy> strategies) {
        List<DictMaskStrategy> collected = new ArrayList<>();
        if (strategies != null) {
            for (DictMaskStrategy strategy : strategies) {
                if (strategy != null) {
                    collected.add(strategy);
                }
            }
        }
        AnnotationAwareOrderComparator.sort(collected);
        this.strategies = Collections.unmodifiableList(collected);
    }

    /**
     * 校验并规范化脱敏规则配置；入参为 null 时返回 null
     *
     * @param config 原始规则配置
     * @return 规范化配置
     */
    public DictMaskConfig normalize(DictMaskConfig config) {
        if (config == null) {
            return null;
        }
        String type = normalizeType(config.type());
        DictMaskStrategy strategy = requireStrategy(type, config.type());
        return strategy.normalize(new DictMaskConfig(type, config.prefix(), config.suffix()));
    }

    /**
     * 解析字典定义持久化的脱敏规则 JSON；空白返回 null，格式非法抛业务异常
     *
     * @param json 存储 JSON
     * @return 规则配置，空白时返回 null
     */
    public DictMaskConfig parseStored(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            DictMaskConfig parsed = JsonUtil.fromJson(json, DictMaskConfig.class);
            if (parsed == null || parsed.type() == null || parsed.type().trim().isEmpty()) {
                throw new BizException("脱敏规则配置格式不正确");
            }
            return parsed;
        } catch (JsonException ex) {
            throw new BizException("脱敏规则配置格式不正确");
        }
    }

    /**
     * 对已规范化的规则配置应用脱敏
     *
     * @param config 规则配置
     * @param value  原始明文
     * @return 脱敏结果
     */
    public String mask(DictMaskConfig config, String value) {
        if (config == null) {
            throw new BizException("脱敏规则配置不能为空");
        }
        String type = normalizeType(config.type());
        DictMaskStrategy strategy = requireStrategy(type, config.type());
        return strategy.mask(config, value);
    }

    private DictMaskStrategy requireStrategy(String type, String rawType) {
        for (DictMaskStrategy strategy : strategies) {
            if (type.equals(strategy.type())) {
                return strategy;
            }
        }
        throw new BizException("不支持的脱敏规则类型: " + rawType);
    }

    private static String normalizeType(String rawType) {
        if (rawType == null || rawType.trim().isEmpty()) {
            throw new BizException("脱敏规则类型不能为空");
        }
        return rawType.trim().toUpperCase(Locale.ROOT);
    }
}
