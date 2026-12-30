package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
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
public class DictTypeService {

    private final List<DictTypeStrategy> strategies;
    private final DictTypeStrategy defaultStrategy;

    public DictTypeService(List<DictTypeStrategy> strategies, DictMaskService dictMaskService) {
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
     * 解析字典类型对应策略，未匹配时返回兜底策略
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
     * 校验并规范化指定类型的展示加密配置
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
     * 按字典定义类型执行读取展示转换
     *
     * @param define     字典定义
     * @param plainValue 生效明文
     * @return 脱敏后或原样返回值
     */
    public String maskForDisplay(SysDictDefine define, String plainValue) {
        return resolve(define == null ? null : define.getType()).maskForDisplay(define, plainValue);
    }

    /**
     * 判断字典定义是否启用脱敏回写保护
     *
     * @param define 字典定义
     * @return 启用返回 true
     */
    public boolean protectMaskedEcho(SysDictDefine define) {
        return resolve(define == null ? null : define.getType()).protectMaskedEcho(define);
    }
}
