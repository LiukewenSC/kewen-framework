package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictTypeConstant;

/**
 * DEPT 字典类型策略：不支持展示加密，读取按原值返回
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DeptDictTypeStrategy extends NoDisplayDictTypeStrategy {

    public DeptDictTypeStrategy(DictMaskService dictMaskService) {
        super(dictMaskService);
    }

    @Override
    public String type() {
        return DictTypeConstant.DEPT;
    }
}
