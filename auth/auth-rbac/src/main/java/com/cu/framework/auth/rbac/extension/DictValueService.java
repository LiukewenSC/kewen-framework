package com.cu.framework.auth.rbac.extension;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 数据字典值分发服务：按字典定义 type 选择策略（自定义策略优先、默认策略兜底），
 * 在服务层统一完成类型校验、大小限制、规范化、默认值兜底与加解密；
 * 展示脱敏与回写保护委托 DictTypeService 按字典类型策略处理；
 * DictValueStrategy 只负责读写原始字符串（未加密为明文，加密为密文）。
 * 不暴露独立 Controller；由各业务服务在自身事务内调用。
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictValueService {

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DefaultDictValueStrategy defaultDictValueStrategy;
    private final List<DictValueStrategy> customStrategies;
    private final TextCipher textCipher;
    private final DictTypeService dictTypeService;

    public DictValueService(SysDictDefineMpService sysDictDefineMpService,
                            DefaultDictValueStrategy defaultDictValueStrategy,
                            List<DictValueStrategy> strategies,
                            TextCipher textCipher,
                            DictTypeService dictTypeService) {
        this.sysDictDefineMpService = sysDictDefineMpService;
        this.defaultDictValueStrategy = defaultDictValueStrategy;
        this.textCipher = textCipher;
        this.dictTypeService = dictTypeService;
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
     * 按业务类型全量替换目标对象的字典值（新增路径不启用脱敏回写保护）。
     * dicts 为 null 时不做任何修改；传映射（含空映射）时按 type 全量替换：
     * 出现的 code 经定义校验与规范化后保存或覆盖，未出现的已存值删除；
     * 值为 null、空白，或规范化后等于当前默认值的 code 按未覆盖处理并清除显式值；
     * 未知 code 或不属于该类型的 code 抛 BizException。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 字符串值
     */
    public void replaceValues(String type, Long targetId, Map<String, String> dicts) {
        replaceValues(type, targetId, dicts, false);
    }

    /**
     * 按业务类型全量替换目标对象的字典值（修改路径启用展示加密脱敏回写保护）。
     * 展示加密 USER 定义的提交值等于当前生效值（已存值解密后或默认值）的脱敏形态时，
     * 视为未修改并保留原值，不校验不写入，也不因未出现在 upserts 中而被删除。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 字符串值
     */
    public void replaceValuesOnUpdate(String type, Long targetId, Map<String, String> dicts) {
        replaceValues(type, targetId, dicts, true);
    }

    private void replaceValues(String type, Long targetId, Map<String, String> dicts,
                               boolean protectMaskedEcho) {
        if (dicts == null) {
            return;
        }
        if (targetId == null) {
            throw new BizException("目标ID不能为空");
        }
        DictValueStrategy strategy = requireStrategy(type);
        List<ResolvedDefine> resolvedDefines = resolveDefines(type);
        Map<String, ResolvedDefine> definesByCode = new HashMap<>();
        for (ResolvedDefine resolved : resolvedDefines) {
            definesByCode.put(resolved.define.getCode(), resolved);
        }
        Map<Long, String> existing = Collections.emptyMap();
        if (!resolvedDefines.isEmpty()) {
            List<Long> dictIds = collectDefineIds(resolvedDefines);
            Map<Long, Map<Long, String>> valuesByTarget =
                    strategy.listValues(dictIds, Collections.singletonList(targetId));
            if (valuesByTarget != null) {
                Map<Long, String> targetValues = valuesByTarget.get(targetId);
                if (targetValues != null) {
                    existing = targetValues;
                }
            }
        }
        Map<Long, String> upserts = new LinkedHashMap<>();
        Set<Long> keptDictIds = new LinkedHashSet<>();
        for (Map.Entry<String, String> entry : dicts.entrySet()) {
            String code = entry.getKey();
            if (DictValueRules.isBlank(code)) {
                throw new BizException("字典编码不能为空");
            }
            ResolvedDefine resolved = definesByCode.get(code);
            if (resolved == null) {
                throw new BizException("字典编码不存在或类型不匹配: " + code);
            }
            if (protectMaskedEcho && isMaskedEcho(resolved, existing.get(resolved.define.getId()),
                    entry.getValue())) {
                keptDictIds.add(resolved.define.getId());
                continue;
            }
            String normalized = DictValueRules.normalizeValue(resolved.spec, entry.getValue());
            if (normalized == null) {
                continue;
            }
            if (normalized.equals(resolved.defaultValue)) {
                continue;
            }
            boolean encrypted = Boolean.TRUE.equals(resolved.define.getStorageEncrypted());
            String stored = encrypted ? encrypt(normalized) : normalized;
            upserts.put(resolved.define.getId(), stored);
        }
        for (Map.Entry<Long, String> entry : upserts.entrySet()) {
            strategy.save(entry.getKey(), targetId, entry.getValue());
        }
        for (Long existingDictId : new ArrayList<>(existing.keySet())) {
            if (!upserts.containsKey(existingDictId) && !keptDictIds.contains(existingDictId)) {
                strategy.delete(existingDictId, targetId);
            }
        }
    }

    private boolean isMaskedEcho(ResolvedDefine resolved, String currentStored, String submitted) {
        if (DictValueRules.isBlank(submitted)) {
            return false;
        }
        SysDictDefine define = resolved.define;
        if (dictTypeService == null) {
            if (Boolean.TRUE.equals(define.getDisplayEncrypted())) {
                throw new BizException("脱敏服务未配置");
            }
            return false;
        }
        if (!dictTypeService.protectMaskedEcho(define)) {
            return false;
        }
        String currentPlain = readStoredValue(define, currentStored);
        String currentEffective = !DictValueRules.isBlank(currentPlain) ? currentPlain : resolved.defaultValue;
        if (DictValueRules.isBlank(currentEffective)) {
            return false;
        }
        String masked = dictTypeService.maskForDisplay(define, currentEffective);
        return submitted.equals(masked);
    }

    /**
     * 批量装配目标对象的字典值映射：targetId -> (code -> value)。
     * 已保存值优先（加密定义先解密），否则返回非空默认值；空白值与无默认值的未保存定义不出现。
     * 开启展示加密的定义返回生效值的脱敏形态；即使策略没有返回任何值，只要存在默认值也必须为目标生成映射。
     *
     * @param type      字典类型
     * @param targetIds 目标对象 ID 集合
     * @return 有有效值的对象的 code -> value 映射
     */
    public Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds) {
        return mapValuesByTargets(type, targetIds, null);
    }

    /**
     * 批量装配目标对象的字典值映射，可按编码过滤需要读取的定义。
     * 已保存值优先（加密定义先解密），否则返回非空默认值；空白值与无默认值的未保存定义不出现。
     * 开启展示加密的定义返回生效值的脱敏形态。codes 为 null 时读取该类型全部定义；
     * codes 非 null 时只解析、读取并解密命中的定义，未请求的定义不会被访问或解密。
     * codes 为空或全部空白时返回空映射。
     *
     * @param type      字典类型
     * @param targetIds 目标对象 ID 集合
     * @param codes     需要读取的字典编码集合，null 表示不过滤
     * @return 有有效值的对象的 code -> value 映射
     */
    public Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds,
                                                             Collection<String> codes) {
        return mapValuesByTargets(type, targetIds, codes, true);
    }

    /**
     * 读取单个目标对象按编码过滤后的字典值映射，开启展示加密的定义返回脱敏形态。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param codes    需要读取的字典编码集合，null 表示不过滤
     * @return code -> value 映射，无有效值返回空映射
     */
    public Map<String, String> mapValuesByTarget(String type, Long targetId, Collection<String> codes) {
        if (targetId == null) {
            return Collections.emptyMap();
        }
        Map<Long, Map<String, String>> mapped =
                mapValuesByTargets(type, Collections.singletonList(targetId), codes, true);
        Map<String, String> values = mapped.get(targetId);
        return values == null ? Collections.emptyMap() : values;
    }

    /**
     * 读取单个目标对象的明文字典值映射，不应用展示脱敏。
     * 仅用于本人专用明文通道（/currentUser/dicts）；通用详情读取必须使用脱敏方法。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param codes    需要读取的字典编码集合，null 表示不过滤
     * @return code -> value 明文映射，无有效值返回空映射
     */
    public Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes) {
        if (targetId == null) {
            return Collections.emptyMap();
        }
        Map<Long, Map<String, String>> mapped =
                mapValuesByTargets(type, Collections.singletonList(targetId), codes, false);
        Map<String, String> values = mapped.get(targetId);
        return values == null ? Collections.emptyMap() : values;
    }

    private Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds,
                                                              Collection<String> codes, boolean applyDisplayMask) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ResolvedDefine> resolvedDefines = resolveDefines(type, codes);
        if (resolvedDefines.isEmpty()) {
            return Collections.emptyMap();
        }
        DictValueStrategy strategy = requireStrategy(type);
        List<Long> dictIds = collectDefineIds(resolvedDefines);
        Map<Long, Map<Long, String>> raw = strategy.listValues(dictIds, targetIds);
        if (raw == null) {
            raw = Collections.emptyMap();
        }
        Map<Long, Map<String, String>> result = new LinkedHashMap<>();
        for (Long targetId : targetIds) {
            if (targetId == null) {
                continue;
            }
            Map<Long, String> storedByDict = raw.get(targetId);
            Map<String, String> values = new LinkedHashMap<>();
            for (ResolvedDefine resolved : resolvedDefines) {
                String stored = storedByDict == null ? null : storedByDict.get(resolved.define.getId());
                String plain = readStoredValue(resolved.define, stored);
                String effective = !DictValueRules.isBlank(plain) ? plain : resolved.defaultValue;
                if (!DictValueRules.isBlank(effective)) {
                    if (applyDisplayMask) {
                        effective = applyDisplayMask(resolved.define, effective);
                    }
                    values.put(resolved.define.getCode(), effective);
                }
            }
            if (!values.isEmpty()) {
                result.put(targetId, values);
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

    private List<ResolvedDefine> resolveDefines(String type) {
        return resolveDefines(type, null);
    }

    private List<ResolvedDefine> resolveDefines(String type, Collection<String> codes) {
        List<SysDictDefine> defines = listDefines(type);
        if (defines.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> codeFilter = null;
        if (codes != null) {
            codeFilter = new LinkedHashSet<>();
            for (String code : codes) {
                if (!DictValueRules.isBlank(code)) {
                    codeFilter.add(code.trim());
                }
            }
            if (codeFilter.isEmpty()) {
                return Collections.emptyList();
            }
        }
        List<ResolvedDefine> resolved = new ArrayList<>(defines.size());
        for (SysDictDefine define : defines) {
            if (codeFilter != null && !codeFilter.contains(define.getCode())) {
                continue;
            }
            DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(
                    define.getValueType(),
                    define.getMaxLength(),
                    define.getMaxValue(),
                    DictValueRules.deserializeOptions(define.getListOptions()));
            String plainDefault = readStoredValue(define, define.getDefaultValue());
            String normalizedDefault = DictValueRules.normalizeValue(spec, plainDefault);
            resolved.add(new ResolvedDefine(define, spec, normalizedDefault));
        }
        return resolved;
    }

    private String readStoredValue(SysDictDefine define, String stored) {
        if (DictValueRules.isBlank(stored)) {
            return null;
        }
        if (Boolean.TRUE.equals(define.getStorageEncrypted())) {
            return decrypt(stored);
        }
        return stored;
    }

    private String applyDisplayMask(SysDictDefine define, String value) {
        if (dictTypeService == null) {
            if (Boolean.TRUE.equals(define.getDisplayEncrypted())) {
                throw new BizException("脱敏服务未配置");
            }
            return value;
        }
        return dictTypeService.maskForDisplay(define, value);
    }

    private String encrypt(String plaintext) {
        if (textCipher == null) {
            throw new BizException("加密服务未配置");
        }
        return textCipher.encrypt(plaintext);
    }

    private String decrypt(String ciphertext) {
        if (textCipher == null) {
            throw new BizException("加密服务未配置");
        }
        return textCipher.decrypt(ciphertext);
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

    private static List<Long> collectDefineIds(List<ResolvedDefine> defines) {
        List<Long> ids = new ArrayList<>(defines.size());
        for (ResolvedDefine resolved : defines) {
            ids.add(resolved.define.getId());
        }
        return ids;
    }

    static boolean isBlank(String value) {
        return DictValueRules.isBlank(value);
    }

    private static final class ResolvedDefine {
        private final SysDictDefine define;
        private final DictValueRules.ValueSpec spec;
        private final String defaultValue;

        private ResolvedDefine(SysDictDefine define, DictValueRules.ValueSpec spec, String defaultValue) {
            this.define = define;
            this.spec = spec;
            this.defaultValue = defaultValue;
        }
    }
}
