package com.cu.framework.dict.service.impl;

import com.cu.framework.dict.service.DictPlainValueService;
import com.cu.framework.dict.service.DictValueService;

import java.util.Collection;
import java.util.Map;

/**
 * 受信任明文读取端口实现：委托字典值服务读取不应用展示脱敏的有效值。
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictPlainValueServiceImpl implements DictPlainValueService {

    private final DictValueServiceImpl dictValueService;

    public DictPlainValueServiceImpl(DictValueService dictValueService) {
        if (!(dictValueService instanceof DictValueServiceImpl impl)) {
            throw new IllegalArgumentException("字典值服务实现不匹配");
        }
        this.dictValueService = impl;
    }

    @Override
    public Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes) {
        return dictValueService.mapPlainValuesByTarget(type, targetId, codes);
    }
}
