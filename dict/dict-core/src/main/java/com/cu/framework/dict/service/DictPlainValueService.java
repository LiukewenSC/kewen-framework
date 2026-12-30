package com.cu.framework.dict.service;

import java.util.Collection;
import java.util.Map;

/**
 * 受信任的明文字典值服务（端口）。
 *
 * <p>普通读取接口始终返回展示值；未脱敏的生效值只通过本服务提供给宿主受信任的适配层
 * （例如当前登录用户的本人明文通道）。调用方必须自行保证访问控制，不得将结果直接暴露给
 * 未授权调用者。</p>
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictPlainValueService {

    /**
     * 读取单个目标对象的明文有效值映射：已保存值优先，否则返回非空默认值；
     * 缺失或空白值不出现，并按编码过滤只访问命中的定义。
     *
     * @param type     字典类型
     * @param targetId 目标对象 ID
     * @param codes    需要读取的字典编码，null 表示不过滤
     * @return code -> 明文值映射，无有效值返回空映射
     */
    Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes);
}
