package com.cu.framework.dict.strategy.type;

import com.cu.framework.dict.service.DictMaskService;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.basic.exception.BizException;

/**
 * 字典类型策略公共实现：展示加密定义读取时按规则脱敏，回写保护跟随展示加密开关
 *
 * @author kewen
 * @since 2026-12-30
 */
public abstract class AbstractDictTypeStrategy implements DictTypeStrategy {

    private final DictMaskService dictMaskService;

    protected AbstractDictTypeStrategy(DictMaskService dictMaskService) {
        this.dictMaskService = dictMaskService;
    }

    protected DictMaskService dictMaskService() {
        return dictMaskService;
    }

    /**
     * 通用读取展示转换：
     * 1. 未开启展示加密的定义直接返回明文，不解析规则；
     * 2. 开启展示加密时解析定义持久化的 maskConfig，并委托 DictMaskService 执行脱敏；
     * 3. 规则缺失、脱敏服务缺失或规则类型未注册时直接报错，失败关闭不回退明文。
     */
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

    /**
     * 默认回写保护开关跟随展示加密：开启展示加密的定义才需要识别“提交脱敏值按未修改处理”。
     */
    @Override
    public boolean protectMaskedEcho(SysDictDefine define) {
        return Boolean.TRUE.equals(define.getDisplayEncrypted());
    }
}
