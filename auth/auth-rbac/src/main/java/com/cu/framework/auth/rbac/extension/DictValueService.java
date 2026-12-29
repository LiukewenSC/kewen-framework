package com.cu.framework.auth.rbac.extension;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.basic.exception.BizException;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据字典值分发服务：按字典定义 type 选择策略（自定义策略优先、默认策略兜底），
 * 对业务侧提供值替换、批量装配映射与按定义/目标清理的统一入口。
 * 不暴露独立 Controller；由各业务服务在自身事务内调用。
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictValueService {

    /** 文本值最大长度，与 sys_dict_value.target_value 列长度一致 */
    public static final int MAX_VALUE_LENGTH = 512;

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DefaultDictValueStrategy defaultDictValueStrategy;
    private final List<DictValueStrategy> customStrategies;

    public DictValueService(SysDictDefineMpService sysDictDefineMpService,
                            DefaultDictValueStrategy defaultDictValueStrategy,
                            List<DictValueStrategy> strategies) {
        this.sysDictDefineMpService = sysDictDefineMpService;
        this.defaultDictValueStrategy = defaultDictValueStrategy;
        List<DictValueStrategy> customs = new ArrayList<>();
        if (strategies != null) {
            for (DictValueStrategy strategy : strategies) {
                if (strategy != null && strategy != defaultDictValueStrategy) {
                    customs.add(strategy);
                }
            }
        }
        AnnotationAwareOrderComparator.sort(customs);
        this.customStrategies = Collections.unmodifiableList(customs);
    }

    /**
     * 当前是否已有策略支持该字典类型
     *
     * @param type 字典类型
     * @return 支持返回 true
     */
    public boolean supportsType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return false;
        }
        return resolveStrategyOrNull(type) != null;
    }

    /**
     * 按业务类型全量替换目标对象的字典值。
     * dicts 为 null 时不做任何修改；传映射（含空映射）时按 type 全量替换，
     * 出现的 code 保存或覆盖，未出现的已存值删除，值为 null 或空白视为清除。
     * 未知 code 或不属于该类型的 code 抛 BizException。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 文本值
     */
    public void replaceValues(String type, Long targetId, Map<String, String> dicts) {
        if (dicts == null) {
            return;
        }
        if (targetId == null) {
            throw new BizException("目标ID不能为空");
        }
        DictValueStrategy strategy = requireStrategy(type);
        List<SysDictDefine> defines = listDefines(type);
        Map<String, SysDictDefine> definesByCode = new HashMap<>();
        for (SysDictDefine define : defines) {
            definesByCode.put(define.getCode(), define);
        }
        Map<Long, String> upserts = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : dicts.entrySet()) {
            String code = entry.getKey();
            if (isBlank(code)) {
                throw new BizException("字典编码不能为空");
            }
            SysDictDefine define = definesByCode.get(code);
            if (define == null) {
                throw new BizException("字典编码不存在或类型不匹配: " + code);
            }
            String value = entry.getValue();
            if (isBlank(value)) {
                continue;
            }
            if (value.length() > MAX_VALUE_LENGTH) {
                throw new BizException("字典值长度不能超过" + MAX_VALUE_LENGTH);
            }
            upserts.put(define.getId(), value);
        }
        Map<Long, String> existing = Collections.emptyMap();
        if (!defines.isEmpty()) {
            List<Long> dictIds = collectDefineIds(defines);
            Map<Long, Map<Long, String>> valuesByTarget =
                    strategy.listValues(dictIds, Collections.singletonList(targetId));
            if (valuesByTarget != null) {
                Map<Long, String> targetValues = valuesByTarget.get(targetId);
                if (targetValues != null) {
                    existing = targetValues;
                }
            }
        }
        for (Map.Entry<Long, String> entry : upserts.entrySet()) {
            strategy.save(entry.getKey(), targetId, entry.getValue());
        }
        for (Long existingDictId : new ArrayList<>(existing.keySet())) {
            if (!upserts.containsKey(existingDictId)) {
                strategy.delete(existingDictId, targetId);
            }
        }
    }

    /**
     * 批量装配目标对象的字典值映射：targetId -> (code -> value)，仅包含非空白值
     *
     * @param type      字典类型
     * @param targetIds 目标对象 ID 集合
     * @return 有值的对象的 code -> value 映射
     */
    public Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<SysDictDefine> defines = listDefines(type);
        if (defines.isEmpty()) {
            return Collections.emptyMap();
        }
        DictValueStrategy strategy = requireStrategy(type);
        List<Long> dictIds = collectDefineIds(defines);
        Map<Long, Map<Long, String>> raw = strategy.listValues(dictIds, targetIds);
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Map<String, String>> result = new LinkedHashMap<>();
        for (Map.Entry<Long, Map<Long, String>> targetEntry : raw.entrySet()) {
            if (targetEntry.getKey() == null || targetEntry.getValue() == null) {
                continue;
            }
            Map<String, String> values = new LinkedHashMap<>();
            for (SysDictDefine define : defines) {
                String value = targetEntry.getValue().get(define.getId());
                if (!isBlank(value)) {
                    values.put(define.getCode(), value);
                }
            }
            if (!values.isEmpty()) {
                result.put(targetEntry.getKey(), values);
            }
        }
        return result;
    }

    /**
     * 删除字典定义下的全部值，按定义 type 分发
     *
     * @param dictId 字典定义 ID
     */
    public void deleteByDict(Long dictId) {
        if (dictId == null) {
            return;
        }
        SysDictDefine define = sysDictDefineMpService.getById(dictId);
        if (define == null) {
            return;
        }
        requireStrategy(define.getType()).deleteByDict(dictId);
    }

    /**
     * 删除目标对象在指定类型下的全部值
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     */
    public void deleteByTarget(String type, Long targetId) {
        if (targetId == null) {
            return;
        }
        requireStrategy(type).deleteByTarget(targetId);
    }

    /**
     * 按类型查询字典定义，按 ID 升序
     *
     * @param type 字典类型
     * @return 定义列表
     */
    public List<SysDictDefine> listDefines(String type) {
        List<SysDictDefine> defines = sysDictDefineMpService.list(
                new LambdaQueryWrapper<SysDictDefine>()
                        .eq(SysDictDefine::getType, type)
                        .orderByAsc(SysDictDefine::getId));
        return defines == null ? Collections.emptyList() : defines;
    }

    private DictValueStrategy resolveStrategyOrNull(String type) {
        for (DictValueStrategy strategy : customStrategies) {
            if (strategy.supports(type)) {
                return strategy;
            }
        }
        if (defaultDictValueStrategy != null && defaultDictValueStrategy.supports(type)) {
            return defaultDictValueStrategy;
        }
        return null;
    }

    private DictValueStrategy requireStrategy(String type) {
        DictValueStrategy strategy = resolveStrategyOrNull(type);
        if (strategy == null) {
            throw new BizException("不支持的字典类型: " + type);
        }
        return strategy;
    }

    private static List<Long> collectDefineIds(List<SysDictDefine> defines) {
        List<Long> ids = new ArrayList<>(defines.size());
        for (SysDictDefine define : defines) {
            ids.add(define.getId());
        }
        return ids;
    }

    static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
