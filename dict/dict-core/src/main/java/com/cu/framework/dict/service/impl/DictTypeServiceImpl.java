package com.cu.framework.dict.service.impl;

import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.strategy.type.DictTypeStrategy;
import com.cu.framework.dict.strategy.type.DefaultDictTypeStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 字典类型策略解析服务：按顺序收集策略 Bean（高优先级在前），按字典类型分发；
 * 未注册专属策略的自定义类型使用兜底策略（不允许展示加密）。
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictTypeServiceImpl implements DictTypeService {

    private final List<DictTypeStrategy> strategies;
    private final DictTypeStrategy defaultStrategy;

    /**
     * 收集并排序类型策略 Bean，并创建兜底策略：
     * 兜底策略同样持有 DictMaskService，以便异常数据（不该开启展示加密的类型）也失败关闭而非泄漏明文。
     */
    public DictTypeServiceImpl(List<DictTypeStrategy> strategies, DictMaskService dictMaskService) {
        List<DictTypeStrategy> collected = new ArrayList<>();
        if (strategies != null) {
            for (DictTypeStrategy strategy : strategies) {
                if (strategy != null) {
                    collected.add(strategy);
                }
            }
        }
        AnnotationAwareOrderComparator.sort(collected);
        this.strategies = Collections.unmodifiableList(collected);
        this.defaultStrategy = new DefaultDictTypeStrategy(dictMaskService);
    }

    /**
     * 解析字典类型对应策略：类型为空或未注册专属策略时返回兜底策略（不允许展示加密）。
     *
     * @param type 字典类型
     * @return 策略
     */
    public DictTypeStrategy resolve(String type) {
        if (type != null) {
            for (DictTypeStrategy strategy : strategies) {
                if (type.equals(strategy.type())) {
                    return strategy;
                }
            }
        }
        return defaultStrategy;
    }

    /**
     * 定义新增/修改时的展示加密校验入口：按字典类型交给对应策略判断是否允许开启、
     * 允许哪些值类型以及如何规范化 maskConfig；未注册类型由兜底策略拒绝展示加密。
     *
     * @param type             字典类型
     * @param valueType        值类型
     * @param displayEncrypted 是否开启展示加密
     * @param maskConfig       原始脱敏规则配置
     * @return 规范化配置；未开启返回 null
     */
    public DictMaskConfig normalizeDisplayConfig(String type, String valueType, boolean displayEncrypted,
                                                 DictMaskConfig maskConfig) {
        return resolve(type).normalizeDisplayConfig(valueType, displayEncrypted, maskConfig);
    }

    /**
     * 读取路径的展示转换入口：调用方只需传入生效明文，由类型策略决定原样返回还是脱敏。
     *
     * @param define     字典定义
     * @param plainValue 生效明文
     * @return 脱敏后或原样返回值
     */
    public String maskForDisplay(SysDictDefine define, String plainValue) {
        return resolve(define == null ? null : define.getType()).maskForDisplay(define, plainValue);
    }

    /**
     * 修改回写保护判断入口：由类型策略决定该定义提交脱敏形态时是否按未修改处理。
     *
     * @param define 字典定义
     * @return 启用返回 true
     */
    public boolean protectMaskedEcho(SysDictDefine define) {
        return resolve(define == null ? null : define.getType()).protectMaskedEcho(define);
    }
}
