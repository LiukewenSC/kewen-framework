package com.cu.framework.boot.auth.rbac.config;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.cu.framework.auth.rbac.extension.DefaultDictValueStrategy;
import com.cu.framework.auth.rbac.extension.DictMaskService;
import com.cu.framework.auth.rbac.extension.DictMaskStrategy;
import com.cu.framework.auth.rbac.extension.DictTypeService;
import com.cu.framework.auth.rbac.extension.DictValueService;
import com.cu.framework.auth.rbac.extension.DictValueStrategy;
import com.cu.framework.auth.rbac.extension.RbacDictService;
import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.auth.rbac.mp.entity.SysDictValue;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.auth.rbac.mp.service.SysDictValueMpService;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 数据字典 Bean 装配测试：默认策略、自定义策略 Bean 均可被分发服务收集并优先接管
 *
 * @author kewen
 * @since 2026-12-29
 */
public class AuthRbacConfigTest {

    @BeforeClass
    public static void initTableInfo() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), SysDictValue.class);
    }

    @Test
    public void configCollectsCustomStrategyBeforeDefaultAndRegistersDictService() {
        AuthRbacConfig config = new AuthRbacConfig();
        List<String> defaultRemovals = new ArrayList<>();
        SysDictValueMpService valueService = (SysDictValueMpService) Proxy.newProxyInstance(
                AuthRbacConfigTest.class.getClassLoader(),
                new Class<?>[]{SysDictValueMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "remove":
                            defaultRemovals.add("remove");
                            return true;
                        case "toString":
                            return "FakeSysDictValueMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        SysDictDefineMpService defineService = (SysDictDefineMpService) Proxy.newProxyInstance(
                AuthRbacConfigTest.class.getClassLoader(),
                new Class<?>[]{SysDictDefineMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "FakeSysDictDefineMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        DefaultDictValueStrategy defaultStrategy = config.defaultDictValueStrategy(valueService);
        List<String> customDeletes = new ArrayList<>();
        DictValueStrategy customUserStrategy = new DictValueStrategy() {
            @Override
            public boolean supports(String type) {
                return "USER".equals(type);
            }

            @Override
            public Map<Long, Map<Long, String>> listValues(java.util.Collection<Long> dictIds,
                                                          java.util.Collection<Long> targetIds) {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(Long dictId, Long targetId) {
                return null;
            }

            @Override
            public void save(Long dictId, Long targetId, String value) {
            }

            @Override
            public void delete(Long dictId, Long targetId) {
            }

            @Override
            public void deleteByDict(Long dictId) {
            }

            @Override
            public void deleteByTarget(Long targetId) {
                customDeletes.add("delete:" + targetId);
            }
        };

        TextCipher customTextCipher = new TextCipher() {
            @Override
            public String encrypt(String plaintext) {
                return "enc:" + plaintext;
            }

            @Override
            public String decrypt(String ciphertext) {
                return ciphertext.substring("enc:".length());
            }
        };
        DictMaskService maskService = config.dictMaskService(Arrays.asList(
                config.phoneMaskStrategy(), config.emailMaskStrategy(), config.nameMaskStrategy(),
                config.idCardMaskStrategy(), config.customMaskStrategy()));
        Assert.assertEquals("138****8000", maskService.mask(
                maskService.normalize(new DictMaskConfig("phone", null, null)), "13800138000"));

        DictMaskStrategy bankCardStrategy = new DictMaskStrategy() {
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
        DictMaskService extendedMaskService = config.dictMaskService(Arrays.asList(
                config.phoneMaskStrategy(), config.emailMaskStrategy(), config.nameMaskStrategy(),
                config.idCardMaskStrategy(), config.customMaskStrategy(), bankCardStrategy));
        DictMaskConfig bankCardConfig = extendedMaskService.normalize(new DictMaskConfig(" bank_card ", null, null));
        Assert.assertEquals("自定义策略可扩展新规则类型", new DictMaskConfig("BANK_CARD", null, null), bankCardConfig);
        Assert.assertEquals("****1234", extendedMaskService.mask(bankCardConfig, "6222021234561234"));

        DictTypeService typeService = config.dictTypeService(Arrays.asList(
                config.userDictTypeStrategy(maskService),
                config.deptDictTypeStrategy(maskService),
                config.roleDictTypeStrategy(maskService)), maskService);
        DictMaskConfig phoneMask = new DictMaskConfig("PHONE", null, null);
        Assert.assertEquals(phoneMask,
                typeService.normalizeDisplayConfig("USER", "TEXT", true, new DictMaskConfig("phone", null, null)));
        Assert.assertEquals(new DictMaskConfig("CUSTOM", 2, 1),
                typeService.normalizeDisplayConfig("USER", "NUMBER", true,
                        new DictMaskConfig("CUSTOM", 2, 1)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("USER", "LIST", true, phoneMask));
        assertBizException("仅USER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("DEPT", "TEXT", true, phoneMask));
        assertBizException("仅USER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("ROLE", "TEXT", true, phoneMask));
        assertBizException("仅USER类型支持展示加密",
                () -> typeService.normalizeDisplayConfig("PROJECT", "TEXT", true, phoneMask));

        DictValueService dictValueService = config.dictValueService(
                defineService, defaultStrategy, Arrays.asList(defaultStrategy, customUserStrategy),
                customTextCipher, typeService);

        Assert.assertTrue(dictValueService.supportsType("USER"));
        Assert.assertTrue(dictValueService.supportsType("DEPT"));
        Assert.assertFalse(dictValueService.supportsType("UNKNOWN"));
        dictValueService.deleteByTarget("USER", 10L);
        Assert.assertEquals(Collections.singletonList("delete:10"), customDeletes);
        Assert.assertTrue("自定义 USER 策略优先时默认策略不被调用", defaultRemovals.isEmpty());
        dictValueService.deleteByTarget("DEPT", 20L);
        Assert.assertEquals("DEPT 类型仍由默认策略处理", 1, defaultRemovals.size());
        Assert.assertEquals(1, customDeletes.size());

        RbacDictService rbacDictService = config.rbacDictService(
                defineService, dictValueService, customTextCipher, maskService, typeService);
        Assert.assertNotNull(rbacDictService);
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
