package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.basic.exception.BizException;

/**
 * 字典类型策略公共实现：展示加密定义读取时按规则脱敏，回写保护跟随展示加密开关
 *
 * @author kewen
 * @since 2026-12-30
 */
abstract class AbstractDictTypeStrategy implements DictTypeStrategy {

    private final DictMaskService dictMaskService;

    protected AbstractDictTypeStrategy(DictMaskService dictMaskService) {
        this.dictMaskService = dictMaskService;
    }

    protected DictMaskService dictMaskService() {
        return dictMaskService;
    }

    @Override
    public String maskForDisplay(SysDictDefine define, String plainValue) {
        if (!Boolean.TRUE.equals(define.getDisplayEncrypted())) {
            return plainValue;
        }
        if (dictMaskService == null) {
            throw new BizException("脱敏服务未配置");
        }
        DictMaskConfig maskConfig = dictMaskService.parseStored(define.getMaskConfig());
        return dictMaskService.mask(maskConfig, plainValue);
    }

    @Override
    public boolean protectMaskedEcho(SysDictDefine define) {
        return Boolean.TRUE.equals(define.getDisplayEncrypted());
    }
}
