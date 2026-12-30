package com.cu.framework.auth.rbac.extension;

import com.cu.framework.dict.service.impl.DictTypeServiceImpl;

import com.cu.framework.auth.rbac.dict.DeptDictTypeStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.strategy.type.DictTypeStrategy;
import com.cu.framework.auth.rbac.dict.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.UserDictTypeStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.utils.JsonUtil;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

/**
 * 字典类型策略测试：USER 展示加密限制、DEPT/ROLE 与兜底策略拒绝、读取脱敏与回写保护开关
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictTypeStrategyTest {

    private final DictMaskService maskService = DictTestSupport.maskService();
    private final DictTypeService typeService = DictTestSupport.typeService(maskService);

    private static SysDictDefine define(String type, String displayMask, Boolean displayEncrypted) {
        return new SysDictDefine().setId(1L).setType(type).setCode("code").setName("名称")
                .setValueType("TEXT").setMaxLength(32).setStorageEncrypted(false)
                .setDisplayEncrypted(displayEncrypted).setMaskConfig(displayMask);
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

    @Test
    public void userStrategyAllowsOnlyTextAndNumberWithValidMaskConfig() {
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null),
                typeService.normalizeDisplayConfig("USER", "TEXT", true,
                        new DictMaskConfig(" phone ", null, null)));
        Assert.assertEquals(new DictMaskConfig("CUSTOM", 2, 1),
                typeService.normalizeDisplayConfig("USER", "NUMBER", true,
                        new DictMaskConfig("CUSTOM", 2, 1)));
        Assert.assertNull("未开启展示加密归一化为null",
                typeService.normalizeDisplayConfig("USER", "TEXT", false,
                        new DictMaskConfig("PHONE", null, null)));

        assertBizException("仅TEXT与NUMBER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("USER", "LIST", true,
                        new DictMaskConfig("PHONE", null, null)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("USER", "BOOLEAN", true,
                        new DictMaskConfig("PHONE", null, null)));
        assertBizException("展示加密必须配置脱敏规则",
                () -> typeService.normalizeDisplayConfig("USER", "TEXT", true, null));
        assertBizException("不支持的脱敏规则类型",
                () -> typeService.normalizeDisplayConfig("USER", "TEXT", true,
                        new DictMaskConfig("UNKNOWN", null, null)));
    }

    @Test
    public void deptRoleAndCustomFallbackRejectDisplayEncryption() {
        DictMaskConfig phone = new DictMaskConfig("PHONE", null, null);
        for (String type : Arrays.asList("DEPT", "ROLE", "PROJECT")) {
            Assert.assertNull(typeService.normalizeDisplayConfig(type, "TEXT", false, phone));
            assertBizException("不支持的展示加密类型",
                    () -> typeService.normalizeDisplayConfig(type, "TEXT", true, phone));
        }
    }

    @Test
    public void maskForDisplayAndEchoProtectionFollowDisplayFlag() {
        String phoneMask = JsonUtil.toJson(new DictMaskConfig("PHONE", null, null));
        SysDictDefine masked = define("USER", phoneMask, true);
        Assert.assertEquals("138****5678", typeService.maskForDisplay(masked, "13812345678"));
        Assert.assertTrue(typeService.protectMaskedEcho(masked));

        SysDictDefine plain = define("USER", phoneMask, false);
        Assert.assertEquals("13812345678", typeService.maskForDisplay(plain, "13812345678"));
        Assert.assertFalse(typeService.protectMaskedEcho(plain));

        SysDictDefine dept = define("DEPT", null, false);
        Assert.assertFalse(typeService.resolve("DEPT").supportsDisplayEncryption("TEXT"));
        Assert.assertEquals("D001", typeService.maskForDisplay(dept, "D001"));
        Assert.assertFalse(typeService.protectMaskedEcho(dept));

        SysDictDefine project = define("PROJECT", null, false);
        Assert.assertEquals("P001", typeService.maskForDisplay(project, "P001"));
        Assert.assertFalse(typeService.protectMaskedEcho(project));
    }

    @Test
    public void customTypeStrategyExtendsDisplayPolicy() {
        DictTypeStrategy projectStrategy = new DictTypeStrategy() {
            @Override
            public String type() {
                return "PROJECT";
            }

            @Override
            public boolean supportsDisplayEncryption(String valueType) {
                return "TEXT".equals(valueType);
            }

            @Override
            public DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted,
                                                         DictMaskConfig maskConfig) {
                if (!displayEncrypted) {
                    return null;
                }
                return new DictMaskConfig("CUSTOM", 1, 1);
            }

            @Override
            public String maskForDisplay(SysDictDefine define, String plainValue) {
                return "P*";
            }

            @Override
            public boolean protectMaskedEcho(SysDictDefine define) {
                return true;
            }
        };
        DictTypeService extended = new DictTypeServiceImpl(Arrays.asList(
                new UserDictTypeStrategy(maskService),
                new DeptDictTypeStrategy(maskService),
                new RoleDictTypeStrategy(maskService),
                projectStrategy), maskService);

        Assert.assertEquals(new DictMaskConfig("CUSTOM", 1, 1),
                extended.normalizeDisplayConfig("PROJECT", "TEXT", true,
                        new DictMaskConfig("CUSTOM", 1, 1)));
        Assert.assertEquals("P*", extended.maskForDisplay(define("PROJECT", null, false), "P001"));
        Assert.assertTrue(extended.protectMaskedEcho(define("PROJECT", null, false)));
    }
}
