package com.cu.framework.auth.rbac.dict;

import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.dict.DictMaskService;
import com.cu.framework.dict.NoDisplayDictTypeStrategy;

/**
 * ROLE 字典类型策略：不支持展示加密，读取按原值返回
 *
 * @author kewen
 * @since 2026-12-30
 */
public class RoleDictTypeStrategy extends NoDisplayDictTypeStrategy {

    public RoleDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    @Override
    public String type() {
        return DictTypeConstant.ROLE;
    }
}
