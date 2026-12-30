package com.cu.framework.boot.auth.rbac.config;

import com.cu.framework.dict.service.impl.DictTypeServiceImpl;
import com.cu.framework.dict.service.impl.DictMaskServiceImpl;

import com.cu.framework.auth.rbac.dict.DeptDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.UserDictTypeStrategy;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.dict.strategy.mask.CustomMaskStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.mask.DictMaskStrategy;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.strategy.mask.EmailMaskStrategy;
import com.cu.framework.dict.strategy.mask.IdCardMaskStrategy;
import com.cu.framework.dict.strategy.mask.NameMaskStrategy;
import com.cu.framework.dict.strategy.mask.PhoneMaskStrategy;
import com.cu.framework.dict.model.DictMaskConfig;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

/**
 * RBAC 字典类型策略装配测试：RBAC 只注册 USER/DEPT/ROLE 展示策略，通用字典 Bean 由 dict starter 提供
 *
 * @author kewen
 * @since 2026-12-29
 */
public class AuthRbacConfigTest {

    private final AuthRbacConfig config = new AuthRbacConfig();
    private final DictMaskService maskService = new DictMaskServiceImpl(Arrays.asList(
            new PhoneMaskStrategy(), new EmailMaskStrategy(), new NameMaskStrategy(),
            new IdCardMaskStrategy(), new CustomMaskStrategy()));

    @Test
    public void registersRbacTypeStrategiesIntoGenericTypeService() {
        DictTypeService typeService = new DictTypeServiceImpl(Arrays.asList(
                config.userDictTypeStrategy(maskService),
                config.deptDictTypeStrategy(maskService),
                config.roleDictTypeStrategy(maskService)), maskService);

        Assert.assertTrue(typeService.resolve("USER") instanceof UserDictTypeStrategy);
        Assert.assertTrue(typeService.resolve("DEPT") instanceof DeptDictTypeStrategy);
        Assert.assertTrue(typeService.resolve("ROLE") instanceof RoleDictTypeStrategy);

        Assert.assertEquals(new DictMaskConfig("PHONE", null, null),
                typeService.normalizeDisplayConfig("USER", "TEXT", true,
                        new DictMaskConfig("phone", null, null)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("USER", "LIST", true,
                        new DictMaskConfig("PHONE", null, null)));
        assertBizException("不支持的展示加密类型",
                () -> typeService.normalizeDisplayConfig("DEPT", "TEXT", true,
                        new DictMaskConfig("PHONE", null, null)));
        assertBizException("不支持的展示加密类型",
                () -> typeService.normalizeDisplayConfig("ROLE", "TEXT", true,
                        new DictMaskConfig("PHONE", null, null)));
        assertBizException("不支持的展示加密类型",
                () -> typeService.normalizeDisplayConfig("ORDER", "TEXT", true,
                        new DictMaskConfig("PHONE", null, null)));
    }

    @Test
    public void customMaskStrategyCanBeCollectedByGenericMaskService() {
        DictMaskStrategy custom = new DictMaskStrategy() {
            @Override
            public String type() {
                return "BANK_CARD";
            }

            @Override
            public DictMaskConfig normalize(DictMaskConfig maskConfig) {
                return new DictMaskConfig(type(), null, null);
            }

            @Override
            public String mask(DictMaskConfig maskConfig, String value) {
                return "****" + value.substring(value.length() - 4);
            }
        };
        DictMaskService extended = new DictMaskServiceImpl(Arrays.asList(
                new PhoneMaskStrategy(), custom));
        DictMaskConfig normalized = extended.normalize(new DictMaskConfig(" bank_card ", null, null));
        Assert.assertEquals(new DictMaskConfig("BANK_CARD", null, null), normalized);
        Assert.assertEquals("****1234", extended.mask(normalized, "6222021234561234"));
    }

    private static void assertBizException(String messagePart, Runnable action) {
        try {
            action.run();
            Assert.fail("预期抛出 BizException");
        } catch (BizException ex) {
            Assert.assertTrue("异常信息应包含: " + messagePart + "，实际: " + ex.getMessage(),
                    ex.getMessage() != null && ex.getMessage().contains(messagePart));
        }
    }
}
