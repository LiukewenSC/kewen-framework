package com.cu.framework.dict;

import java.util.Collection;
import java.util.Map;

/**
 * 受信任明文读取端口默认实现：委托字典值服务读取不应用展示脱敏的有效值。
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DefaultDictPlainValueReader implements DictPlainValueReader {

    private final DictValueService dictValueService;

    public DefaultDictPlainValueReader(DictValueService dictValueService) {
        this.dictValueService = dictValueService;
    }

    @Override
    public Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes) {
        return dictValueService.mapPlainValuesByTarget(type, targetId, codes);
    }
}
