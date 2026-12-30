package com.cu.framework.dict.strategy.value;

import com.cu.framework.dict.service.DictValueService;

import java.util.Collection;
import java.util.Map;

/**
 * 字典值存储策略：按字典定义 type 选择实现，负责该类型值的读、写、删。
 * 默认实现读写 sys_dict_value；宿主声明自定义实现可接管任意业务类型并把值存到独立表。
 * 策略只存取原始字符串：未加密定义存取明文，加密定义存取密文；
 * 类型校验、大小限制、默认值兜底、相等归一化与加解密均由 DictValueService 在策略外层完成。
 *
 * @author kewen
 * @since 2026-12-29
 */
public interface DictValueStrategy {

    /**
     * 是否支持该字典类型
     *
     * @param type 字典类型，任意非空业务类型码
     * @return 支持返回 true
     */
    boolean supports(String type);

    /**
     * 批量查询值：targetId -> dictId -> value
     *
     * @param dictIds   字典定义 ID 集合
     * @param targetIds 目标对象 ID 集合
     * @return 目标对象对应的值映射，没有值时返回空映射
     */
    Map<Long, Map<Long, String>> listValues(Collection<Long> dictIds, Collection<Long> targetIds);

    /**
     * 查询单个目标在单个字典定义下的值
     *
     * @param dictId   字典定义 ID
     * @param targetId 目标对象 ID
     * @return 文本值，不存在时返回 null
     */
    String getValue(Long dictId, Long targetId);

    /**
     * 保存或覆盖一个目标在字典定义下的值
     *
     * @param dictId   字典定义 ID
     * @param targetId 目标对象 ID
     * @param value    原始字符串值（未加密为明文，加密为密文）
     */
    void save(Long dictId, Long targetId, String value);

    /**
     * 删除单个目标在单个字典定义下的值
     *
     * @param dictId   字典定义 ID
     * @param targetId 目标对象 ID
     */
    void delete(Long dictId, Long targetId);

    /**
     * 删除某个字典定义下的全部值
     *
     * @param dictId 字典定义 ID
     */
    void deleteByDict(Long dictId);

    /**
     * 删除某个目标在当前类型下的全部值
     *
     * @param targetId 目标对象 ID
     */
    void deleteByTarget(Long targetId);
}
