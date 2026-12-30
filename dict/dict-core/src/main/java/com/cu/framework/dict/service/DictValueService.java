package com.cu.framework.dict.service;

import com.cu.framework.dict.mp.entity.SysDictDefine;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 数据字典值分发服务接口：按字典类型选择存储策略，统一完成校验、规范化、默认值兜底与加解密；
 * 普通读取返回展示值，明文读取由独立的 {@link DictPlainValueService} 提供。
 *
 * @author kewen
 * @since 2026-12-29
 */
public interface DictValueService {

    /**
     * 当前是否已有策略支持该字典类型。
     *
     * @param type 字典类型
     * @return 支持返回 true
     */
    boolean supportsType(String type);

    /**
     * 按业务类型全量替换目标对象的字典值（新增路径，不启用脱敏回写保护）。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 字符串值
     */
    void replaceValues(String type, Long targetId, Map<String, String> dicts);

    /**
     * 按业务类型全量替换目标对象的字典值（修改路径，启用脱敏回写保护）。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param dicts    code -> 字符串值
     */
    void replaceValuesOnUpdate(String type, Long targetId, Map<String, String> dicts);

    /**
     * 批量读取目标对象的展示值映射：targetId -> (code -> value)。
     *
     * @param type      字典类型
     * @param targetIds 目标对象 ID 集合
     * @return 有有效值的对象的 code -> value 映射
     */
    Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds);

    /**
     * 批量读取目标对象的展示值映射，可按编码过滤需要读取的定义。
     *
     * @param type      字典类型
     * @param targetIds 目标对象 ID 集合
     * @param codes     需要读取的字典编码集合，null 表示不过滤
     * @return 有有效值的对象的 code -> value 映射
     */
    Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds,
                                                      Collection<String> codes);

    /**
     * 读取单个目标对象的展示值映射，可按编码过滤。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param codes    需要读取的字典编码集合，null 表示不过滤
     * @return code -> value 映射，无有效值返回空映射
     */
    Map<String, String> mapValuesByTarget(String type, Long targetId, Collection<String> codes);

    /**
     * 删除字典定义下的全部值，按定义类型分发到对应的值存储策略。
     *
     * @param dictId 字典定义 ID
     */
    void deleteByDict(Long dictId);

    /**
     * 删除目标对象在指定类型下的全部字典值，按类型分发到对应的值存储策略。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     */
    void deleteByTarget(String type, Long targetId);

    /**
     * 按类型查询字典定义，按 ID 升序。
     *
     * @param type 字典类型
     * @return 定义列表
     */
    List<SysDictDefine> listDefines(String type);
}
