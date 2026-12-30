package com.cu.framework.dict;

import com.cu.framework.dict.service.impl.DictTypeServiceImpl;

import com.cu.framework.dict.service.DictTypeService;

import com.cu.framework.basic.exception.BizException;
import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import org.junit.Assert;
import org.junit.Test;

import java.util.Collections;

/**
 * 通用字典类型策略测试：未注册类型使用兜底策略并拒绝展示加密
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictTypeServiceTest {

    @Test
    public void unregisteredTypeUsesFallbackAndRejectsDisplayEncryption() {
        DictTypeService typeService = new DictTypeServiceImpl(
                Collections.emptyList(), DictTestSupport.maskService());
        DictMaskConfig phone = new DictMaskConfig("PHONE", null, null);

        Assert.assertNull(typeService.normalizeDisplayConfig("PROJECT", "TEXT", false, phone));
        try {
            typeService.normalizeDisplayConfig("PROJECT", "TEXT", true, phone);
            Assert.fail("未注册类型开启展示加密应被拒绝");
        } catch (BizException ex) {
            Assert.assertTrue(ex.getMessage().contains("不支持的展示加密类型"));
        }

        SysDictDefine plain = new SysDictDefine().setId(1L).setType("PROJECT").setCode("code")
                .setDisplayEncrypted(false);
        Assert.assertEquals("P001", typeService.maskForDisplay(plain, "P001"));
        Assert.assertFalse(typeService.protectMaskedEcho(plain));
    }
}
