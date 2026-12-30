package com.cu.framework.dict.service.impl;

import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.mask.DictMaskStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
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
public class DictMaskServiceImpl implements DictMaskService {

    private final List<DictMaskStrategy> strategies;

    /**
     * 收集并排序策略 Bean：过滤空元素，按 @Order 升序排列，高优先级 Bean 先匹配规则类型。
     */
    public DictMaskServiceImpl(List<DictMaskStrategy> strategies) {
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
     * 校验并规范化脱敏规则配置。
     * 流程：null 直接返回 null → 规则类型去空白并转大写 → 查找已注册策略
     * → 交给具体策略校验 prefix/suffix 并归一化。未注册类型在查找阶段直接报错。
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
     * 解析字典定义持久化的脱敏规则 JSON。
     * 流程：空白返回 null → JsonUtil 反序列化 → 校验 type 非空 → 校验失败统一转为字典业务异常。
     * 注意这里不重新规范化配置，存储内容在保存定义时已完成校验与归一化。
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
            // 通用 JSON 工具异常在此转换为字典领域错误，避免损坏配置被当作可用规则执行
            throw new BizException("脱敏规则配置格式不正确");
        }
    }

    /**
     * 对已规范化的规则配置应用脱敏：按规则类型匹配策略后执行纯字符串转换。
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

    /**
     * 按规范化后的规则类型查找策略；未注册类型（含宿主未提供对应策略 Bean）直接报错，不回退明文。
     */
    private DictMaskStrategy requireStrategy(String type, String rawType) {
        for (DictMaskStrategy strategy : strategies) {
            if (type.equals(strategy.type())) {
                return strategy;
            }
        }
        throw new BizException("不支持的脱敏规则类型: " + rawType);
    }

    /**
     * 规则类型统一去空白并转大写，兼容前端提交的大小写与空白差异
     */
    private static String normalizeType(String rawType) {
        if (rawType == null || rawType.trim().isEmpty()) {
            throw new BizException("脱敏规则类型不能为空");
        }
        return rawType.trim().toUpperCase(Locale.ROOT);
    }
}
