package com.cu.framework.dict.service.impl;

import com.cu.framework.dict.rule.DictValueRules;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.strategy.value.DictValueStrategy;
import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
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
public class DictValueServiceImpl implements DictValueService {

    private final SysDictDefineMpService sysDictDefineMpService;
    private final DefaultDictValueStrategy defaultDictValueStrategy;
    private final List<DictValueStrategy> customStrategies;
    private final TextCipher textCipher;
    private final DictTypeService dictTypeService;

    public DictValueServiceImpl(SysDictDefineMpService sysDictDefineMpService,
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
     * 类型策略启用回写保护时，提交值等于当前生效值（已存值解密后或默认值）的脱敏形态时，
     * 视为未修改并保留原值，不校验不写入，也不因未出现在 upserts 中而被删除。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 字符串值
     */
    public void replaceValuesOnUpdate(String type, Long targetId, Map<String, String> dicts) {
        replaceValues(type, targetId, dicts, true);
    }

    /**
     * 全量替换实现。
     * 步骤：解析定义与存储策略 → 读取已有值（同时服务回写比较与删除差集）
     * → 遍历提交项生成 upsert/保留集合 → 保存 upsert → 删除未提交且未保留的旧值。
     * 提交映射整体生效，任一项校验失败都在写库前抛出，由调用方事务回滚主对象变更。
     */
    private void replaceValues(String type, Long targetId, Map<String, String> dicts,
                               boolean protectMaskedEcho) {
        if (dicts == null) {
            return;
        }
        if (targetId == null) {
            throw new BizException("目标ID不能为空");
        }
        // 1. 选择值存储策略（自定义优先、默认兜底）并解析该类型全部定义
        DictValueStrategy strategy = requireStrategy(type);
        List<ResolvedDefine> resolvedDefines = resolveDefines(type);
        Map<String, ResolvedDefine> definesByCode = new HashMap<>();
        for (ResolvedDefine resolved : resolvedDefines) {
            definesByCode.put(resolved.define.getCode(), resolved);
        }
        // 2. 提前读取当前目标的已有值：后续回写保护需要当前生效值，全量替换需要删除差集；
        //    与原先在构造 upserts 之后查询相比仍是同一查询，不增加数据库访问次数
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
        // 3. 遍历提交映射：校验编码、处理脱敏回写保护、规范化值、比较默认值、按需加密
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
            // 修改路径下，提交值等于当前生效值的脱敏形态：视为未修改，保留原显式值且不参与删除
            if (protectMaskedEcho && isMaskedEcho(resolved, existing.get(resolved.define.getId()),
                    entry.getValue())) {
                keptDictIds.add(resolved.define.getId());
                continue;
            }
            // 规范化前先在上一步完成脱敏回写比较，避免 NUMBER 的脱敏形态触发数字格式校验失败
            String normalized = DictValueRules.normalizeValue(resolved.spec, entry.getValue());
            // null 表示空白值：不写入，已有显式值会在删除阶段被清理并回退默认值
            if (normalized == null) {
                continue;
            }
            // 与默认值相等按未覆盖处理：不落显式行，已有显式值同样进入删除阶段
            if (normalized.equals(resolved.defaultValue)) {
                continue;
            }
            // 存储策略只接触原始字符串：存储加密开启时先加密再交给策略保存
            boolean encrypted = Boolean.TRUE.equals(resolved.define.getStorageEncrypted());
            String stored = encrypted ? encrypt(normalized) : normalized;
            upserts.put(resolved.define.getId(), stored);
        }
        // 4. 保存需要新增/覆盖的值
        for (Map.Entry<Long, String> entry : upserts.entrySet()) {
            strategy.save(entry.getKey(), targetId, entry.getValue());
        }
        // 5. 全量替换删除：已有值中既未出现在提交映射、也不是“脱敏回写保留”的整行删除
        for (Long existingDictId : new ArrayList<>(existing.keySet())) {
            if (!upserts.containsKey(existingDictId) && !keptDictIds.contains(existingDictId)) {
                strategy.delete(existingDictId, targetId);
            }
        }
    }

    /**
     * 判断提交值是否为当前脱敏值的回写：
     * 展示加密开启时，当前生效值取“已有值解密后的明文”，无显式值则取默认值，
     * 经字典类型策略转换为脱敏形态后与原始提交值精确比较。
     * 该校验发生在值规范化之前，因此 NUMBER 的脱敏形态（含 *）不会先被数字校验拒绝。
     */
    private boolean isMaskedEcho(ResolvedDefine resolved, String currentStored, String submitted) {
        // 空白始终按清除处理，不属于回写
        if (DictValueRules.isBlank(submitted)) {
            return false;
        }
        SysDictDefine define = resolved.define;
        if (dictTypeService == null) {
            // 展示加密定义缺少类型策略时失败关闭，避免把脱敏值当明文写入
            if (Boolean.TRUE.equals(define.getDisplayEncrypted())) {
                throw new BizException("脱敏服务未配置");
            }
            return false;
        }
        // 只有类型策略声明启用回写保护的定义才比较
        if (!dictTypeService.protectMaskedEcho(define)) {
            return false;
        }
        // 当前生效值：优先已有值（存储加密时先解密），否则取定义默认值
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
        // 复用批量读取：目标不存在或没有有效值时返回空映射，不返回 null
        Map<Long, Map<String, String>> mapped =
                mapValuesByTargets(type, Collections.singletonList(targetId), codes, true);
        Map<String, String> values = mapped.get(targetId);
        return values == null ? Collections.emptyMap() : values;
    }

    /**
     * 读取单个目标对象的明文字典值映射，不应用展示脱敏。
     * 包内可见：仅供受信任明文读取端口使用，普通业务读取必须使用展示值方法。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param codes    需要读取的字典编码集合，null 表示不过滤
     * @return code -> value 明文映射，无有效值返回空映射
     */
    Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes) {
        if (targetId == null) {
            return Collections.emptyMap();
        }
        // 显式关闭展示脱敏：仅供受信任明文读取端口调用，普通读取不得调用
        Map<Long, Map<String, String>> mapped =
                mapValuesByTargets(type, Collections.singletonList(targetId), codes, false);
        Map<String, String> values = mapped.get(targetId);
        return values == null ? Collections.emptyMap() : values;
    }

    /**
     * 批量装配内部实现。
     * 流程：按编码过滤解析定义 → 一次批量查询该类型值 → 按目标顺序组装
     * → 已存值优先（按需解密），否则回退默认值 → 空白不输出 → 通用读取按类型策略脱敏。
     * applyDisplayMask=false 仅用于本人明文通道，不执行展示加密转换。
     */
    private Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds,
                                                              Collection<String> codes, boolean applyDisplayMask) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        // 1. 解析该类型定义；codes 非空时只保留请求编码，未命中的定义后续不会被读取或解密
        List<ResolvedDefine> resolvedDefines = resolveDefines(type, codes);
        if (resolvedDefines.isEmpty()) {
            return Collections.emptyMap();
        }
        // 2. 通过类型对应的存储策略一次性批量读取所有目标的值
        DictValueStrategy strategy = requireStrategy(type);
        List<Long> dictIds = collectDefineIds(resolvedDefines);
        Map<Long, Map<Long, String>> raw = strategy.listValues(dictIds, targetIds);
        if (raw == null) {
            raw = Collections.emptyMap();
        }
        // 3. 按传入目标顺序输出，保证响应顺序稳定
        Map<Long, Map<String, String>> result = new LinkedHashMap<>();
        for (Long targetId : targetIds) {
            if (targetId == null) {
                continue;
            }
            Map<Long, String> storedByDict = raw.get(targetId);
            Map<String, String> values = new LinkedHashMap<>();
            for (ResolvedDefine resolved : resolvedDefines) {
                String stored = storedByDict == null ? null : storedByDict.get(resolved.define.getId());
                // 4. 读取已存值：存储加密定义在此解密；显式值优先，空白/缺失则回退定义默认值
                String plain = readStoredValue(resolved.define, stored);
                String effective = !DictValueRules.isBlank(plain) ? plain : resolved.defaultValue;
                if (!DictValueRules.isBlank(effective)) {
                    // 5. 生效值非空才输出；通用读取按字典类型策略决定是否脱敏（本人明文通道跳过）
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
     * 删除字典定义下的全部值，按定义 type 分发到对应的值存储策略。
     * 定义不存在时静默返回（幂等），由调用方负责定义存在性校验。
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
     * 删除目标对象在指定类型下的全部字典值，按类型分发到对应的值存储策略。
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
        // 固定按 ID 升序，保证映射输出顺序与定义创建顺序一致
        List<SysDictDefine> defines = sysDictDefineMpService.list(
                new LambdaQueryWrapper<SysDictDefine>()
                        .eq(SysDictDefine::getType, type)
                        .orderByAsc(SysDictDefine::getId));
        return defines == null ? Collections.emptyList() : defines;
    }

    private List<ResolvedDefine> resolveDefines(String type) {
        return resolveDefines(type, null);
    }

    /**
     * 解析某类型下的字典定义并预计算约束与规范化默认值。
     * codes 非空时先做编码过滤，未请求的定义不会被解析、读取或解密；
     * 默认值按定义存储加密开关解密后，再按值类型规则规范化，供默认值兜底与脱敏回写比较复用。
     */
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
            // 规范化值类型专属约束（TEXT 长度、NUMBER 最大值、LIST 选项等）
            DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec(
                    define.getValueType(),
                    define.getMaxLength(),
                    define.getMaxValue(),
                    DictValueRules.deserializeOptions(define.getListOptions()));
            // 默认值落库可能是密文：先按存储加密解密，再按值类型规则规范化
            String plainDefault = readStoredValue(define, define.getDefaultValue());
            String normalizedDefault = DictValueRules.normalizeValue(spec, plainDefault);
            resolved.add(new ResolvedDefine(define, spec, normalizedDefault));
        }
        return resolved;
    }

    /**
     * 读取已存值并还原为明文：空白视为无值；存储加密定义调用 TextCipher 解密，
     * 解密失败直接报错不回退；未加密定义原样返回。
     */
    private String readStoredValue(SysDictDefine define, String stored) {
        if (DictValueRules.isBlank(stored)) {
            return null;
        }
        if (Boolean.TRUE.equals(define.getStorageEncrypted())) {
            return decrypt(stored);
        }
        return stored;
    }

    /**
     * 通用读取的展示转换入口：委托字典类型策略决定是否脱敏及如何脱敏。
     * 类型策略缺失且定义开启展示加密时失败关闭，避免明文泄漏。
     */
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

    /**
     * 值存储策略解析顺序：按 @Order 排好序的自定义策略优先，其次框架默认策略。
     */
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
