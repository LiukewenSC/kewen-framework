package com.cu.framework.dict;

import com.cu.framework.dict.service.impl.DictMaskServiceImpl;

import com.cu.framework.dict.strategy.mask.CustomMaskStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.mask.DictMaskStrategy;
import com.cu.framework.dict.strategy.mask.EmailMaskStrategy;
import com.cu.framework.dict.strategy.mask.IdCardMaskStrategy;
import com.cu.framework.dict.strategy.mask.NameMaskStrategy;
import com.cu.framework.dict.strategy.mask.PasswordMaskStrategy;
import com.cu.framework.dict.strategy.mask.PhoneMaskStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.basic.exception.BizException;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;

/**
 * 脱敏策略测试：六种内置规则算法、边界与配置校验
 *
 * @author kewen
 * @since 2026-12-30
 */
public class DictMaskStrategyTest {

    private final DictMaskService service = new DictMaskServiceImpl(Arrays.asList(
            new PhoneMaskStrategy(),
            new EmailMaskStrategy(),
            new NameMaskStrategy(),
            new IdCardMaskStrategy(),
            new CustomMaskStrategy(),
            new PasswordMaskStrategy()));

    private static DictMaskConfig config(String type, Integer prefix, Integer suffix) {
        return new DictMaskConfig(type, prefix, suffix);
    }

    private String mask(String type, Integer prefix, Integer suffix, String value) {
        DictMaskConfig normalized = service.normalize(config(type, prefix, suffix));
        return service.mask(normalized, value);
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
    public void phoneMaskKeepsPrefixAndSuffixWithLengthBoundary() {
        Assert.assertEquals("138****8000", mask("PHONE", null, null, "13800138000"));
        Assert.assertEquals("123*5678", mask("PHONE", null, null, "12345678"));
        Assert.assertEquals("*******", mask("PHONE", null, null, "1234567"));
        Assert.assertNull(mask("PHONE", null, null, null));
    }

    @Test
    public void emailMaskKeepsFirstLocalCharAndDomainWithFallback() {
        Assert.assertEquals("a****@example.com", mask("EMAIL", null, null, "alice@example.com"));
        Assert.assertEquals("*@example.com", mask("EMAIL", null, null, "a@example.com"));
        Assert.assertEquals("************", mask("EMAIL", null, null, "not-an-email"));
        Assert.assertEquals("********", mask("EMAIL", null, null, "@example"));
        Assert.assertEquals("****", mask("EMAIL", null, null, "abc@"));
    }

    @Test
    public void nameMaskKeepsFirstCharAndMasksSingleChar() {
        Assert.assertEquals("张*", mask("NAME", null, null, "张三"));
        Assert.assertEquals("欧***", mask("NAME", null, null, "欧阳娜娜"));
        Assert.assertEquals("*", mask("NAME", null, null, "李"));
    }

    @Test
    public void idCardMaskKeepsPrefixAndSuffixWithLengthBoundary() {
        Assert.assertEquals("110101********1234", mask("ID_CARD", null, null, "110101199001011234"));
        Assert.assertEquals("**********", mask("ID_CARD", null, null, "1234567890"));
        Assert.assertEquals("110101**9001", mask("ID_CARD", null, null, "110101199001"));
    }

    @Test
    public void customMaskUsesPrefixAndSuffixAndFallsBackToFullMask() {
        Assert.assertEquals("a***ef", mask("CUSTOM", 1, 2, "abcdef"));
        Assert.assertEquals("***", mask("CUSTOM", 1, 2, "abc"));
        Assert.assertEquals("*bc", mask("CUSTOM", 0, 2, "abc"));
        Assert.assertEquals("ab*", mask("CUSTOM", 2, 0, "abc"));
    }

    @Test
    public void passwordMaskMasksAllCharactersAndPreservesLength() {
        Assert.assertEquals("******", mask("PASSWORD", null, null, "abc123"));
        Assert.assertEquals("*", mask("PASSWORD", null, null, "a"));
        Assert.assertEquals("", mask("PASSWORD", null, null, ""));
        Assert.assertNull(mask("PASSWORD", null, null, null));
    }

    @Test
    public void normalizeUppercasesAndTrimsRuleType() {
        DictMaskConfig normalized = service.normalize(config(" phone ", null, null));
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null), normalized);

        DictMaskConfig custom = service.normalize(config(" custom ", 2, 1));
        Assert.assertEquals(new DictMaskConfig("CUSTOM", 2, 1), custom);
        Assert.assertNull(service.normalize(null));
    }

    @Test
    public void customStrategyExtendsRuleTypes() {
        DictMaskStrategy bankCard = new DictMaskStrategy() {
            @Override
            public String type() {
                return "BANK_CARD";
            }

            @Override
            public DictMaskConfig normalize(DictMaskConfig config) {
                return new DictMaskConfig(type(), null, null);
            }

            @Override
            public String mask(DictMaskConfig config, String value) {
                return "****" + value.substring(value.length() - 4);
            }
        };
        DictMaskService extended = new DictMaskServiceImpl(Arrays.asList(
                new PhoneMaskStrategy(), bankCard));
        DictMaskConfig normalized = extended.normalize(config(" bank_card ", null, null));
        Assert.assertEquals(new DictMaskConfig("BANK_CARD", null, null), normalized);
        Assert.assertEquals("****1234", extended.mask(normalized, "6222021234561234"));
    }

    @Test
    public void invalidRuleConfigurationsAreRejected() {
        assertBizException("脱敏规则类型不能为空", () -> service.normalize(config(" ", null, null)));
        assertBizException("脱敏规则类型不能为空", () -> service.normalize(config(null, null, null)));
        assertBizException("不支持的脱敏规则类型", () -> service.normalize(config("BANK_CARD", null, null)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("PHONE", 1, null)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("EMAIL", null, 1)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("NAME", 0, 0)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("ID_CARD", 1, 1)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("PASSWORD", 1, null)));
        assertBizException("不支持prefix或suffix",
                () -> service.normalize(config("PASSWORD", null, 1)));
        assertBizException("非负prefix与suffix",
                () -> service.normalize(config("CUSTOM", null, 1)));
        assertBizException("非负prefix与suffix",
                () -> service.normalize(config("CUSTOM", 1, null)));
        assertBizException("非负prefix与suffix",
                () -> service.normalize(config("CUSTOM", -1, 2)));
        assertBizException("非负prefix与suffix",
                () -> service.normalize(config("CUSTOM", 1, -1)));
        assertBizException("非负prefix与suffix",
                () -> service.normalize(config("CUSTOM", 0, 0)));
    }
}
