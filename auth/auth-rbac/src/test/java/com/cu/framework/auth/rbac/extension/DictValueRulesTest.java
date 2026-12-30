package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.dict.DictValueRules;

import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 数据字典共享规则测试
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictValueRulesTest {

    @Test
    public void normalizesValueTypeAndRejectsUnknown() {
        Assert.assertEquals(DictTypeConstant.VALUE_TYPE_TEXT, DictValueRules.normalizeValueType(null));
        Assert.assertEquals(DictTypeConstant.VALUE_TYPE_TEXT, DictValueRules.normalizeValueType("  "));
        Assert.assertEquals(DictTypeConstant.VALUE_TYPE_NUMBER, DictValueRules.normalizeValueType("NUMBER"));
        assertBiz(() -> DictValueRules.normalizeValueType("DATE"), "不支持的值类型: DATE");
    }

    @Test
    public void validatesTypeSpecificDefinitionConfig() {
        assertBiz(() -> DictValueRules.normalizeSpec("TEXT", null, null, null), "TEXT最大长度必须为正整数");
        assertBiz(() -> DictValueRules.normalizeSpec("TEXT", 0, null, null), "TEXT最大长度必须为正整数");
        assertBiz(() -> DictValueRules.normalizeSpec("NUMBER", null, null, null), "最大值为合法十进制数");
        assertBiz(() -> DictValueRules.normalizeSpec("NUMBER", null, "1e3", null), "最大值为合法十进制数");
        assertBiz(() -> DictValueRules.normalizeSpec("LIST", null, null, Collections.emptyList()), "列表选项不能为空");

        DictValueRules.ValueSpec number = DictValueRules.normalizeSpec("NUMBER", 10, "0100.50", null);
        Assert.assertNull(number.maxLength());
        Assert.assertEquals("100.5", number.maxValue());
        Assert.assertTrue(number.options().isEmpty());

        DictValueRules.ValueSpec bool = DictValueRules.normalizeSpec("BOOLEAN", 10, "100", Arrays.asList(
                new DictOption("x", "X")));
        Assert.assertNull(bool.maxLength());
        Assert.assertNull(bool.maxValue());
        Assert.assertTrue(bool.options().isEmpty());
    }

    @Test
    public void validatesAndNormalizesListOptions() {
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec("LIST", null, null, Arrays.asList(
                new DictOption(" HIGH ", " 高级 "),
                new DictOption("LOW", "低级")));

        Assert.assertEquals(2, spec.options().size());
        Assert.assertEquals(new DictOption("HIGH", "高级"), spec.options().get(0));
        Assert.assertEquals(new DictOption("LOW", "低级"), spec.options().get(1));

        assertBiz(() -> DictValueRules.normalizeOptions(Arrays.asList(
                new DictOption("A", "甲"), new DictOption("A", "乙"))), "列表选项值不能重复: A");
        assertBiz(() -> DictValueRules.normalizeOptions(Arrays.asList(
                new DictOption("", "甲"))), "列表选项值不能为空");
        assertBiz(() -> DictValueRules.normalizeOptions(Arrays.asList(
                new DictOption("A", " "))), "列表选项标签不能为空");
        assertBiz(() -> DictValueRules.normalizeOptions(Arrays.asList((DictOption) null)), "列表选项不能为空");
    }

    @Test
    public void validatesTextValueAgainstPlainLength() {
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec("TEXT", 3, null, null);

        Assert.assertEquals("文本长", DictValueRules.normalizeValue(spec, "文本长"));
        Assert.assertNull(DictValueRules.normalizeValue(spec, null));
        Assert.assertNull(DictValueRules.normalizeValue(spec, "   "));
        assertBiz(() -> DictValueRules.normalizeValue(spec, "文本长度"), "文本长度不能超过3");
    }

    @Test
    public void validatesAndNormalizesNumberValue() {
        DictValueRules.ValueSpec spec = DictValueRules.normalizeSpec("NUMBER", null, "100.5", null);

        Assert.assertEquals("100.5", DictValueRules.normalizeValue(spec, "100.5"));
        Assert.assertEquals("-20", DictValueRules.normalizeValue(spec, "-20"));
        Assert.assertEquals("0", DictValueRules.normalizeValue(spec, "0"));
        Assert.assertEquals("10.5", DictValueRules.normalizeValue(spec, "0010.50"));
        Assert.assertEquals("0", DictValueRules.normalizeValue(spec, "0.00"));
        Assert.assertEquals("0", DictValueRules.normalizeValue(spec, "-0.0"));

        DictValueRules.ValueSpec max100 = DictValueRules.normalizeSpec("NUMBER", null, "100", null);
        assertBiz(() -> DictValueRules.normalizeValue(max100, "100.01"), "数字不能超过最大值100");
        assertBiz(() -> DictValueRules.normalizeValue(max100, "101"), "数字不能超过最大值100");
        for (String invalid : Arrays.asList("1e3", "1,000", "+10", " 10 ", "NaN", "1.", ".5", "--1")) {
            assertBiz(() -> DictValueRules.normalizeValue(max100, invalid), "数字格式不正确");
        }
    }

    @Test
    public void validatesBooleanAndListValues() {
        DictValueRules.ValueSpec bool = DictValueRules.normalizeSpec("BOOLEAN", null, null, null);
        Assert.assertEquals("true", DictValueRules.normalizeValue(bool, "true"));
        Assert.assertEquals("false", DictValueRules.normalizeValue(bool, "false"));
        for (String invalid : Arrays.asList("TRUE", "1", "yes", "False")) {
            assertBiz(() -> DictValueRules.normalizeValue(bool, invalid), "布尔值仅支持true或false");
        }

        DictValueRules.ValueSpec list = DictValueRules.normalizeSpec("LIST", null, null, Arrays.asList(
                new DictOption("HIGH", "高级"), new DictOption("LOW", "低级")));
        Assert.assertEquals("HIGH", DictValueRules.normalizeValue(list, "HIGH"));
        assertBiz(() -> DictValueRules.normalizeValue(list, "高级"), "值不在可选列表中");
        assertBiz(() -> DictValueRules.normalizeValue(list, "MIDDLE"), "值不在可选列表中");

        DictValueRules.ValueSpec removed = DictValueRules.normalizeSpec("LIST", null, null, Arrays.asList(
                new DictOption("HIGH", "高级")));
        assertBiz(() -> DictValueRules.normalizeValue(removed, "LOW"), "值不在可选列表中");
    }

    @Test
    public void serializesAndDeserializesOptionsInOrder() {
        List<DictOption> options = Arrays.asList(
                new DictOption("HIGH", "高级"), new DictOption("LOW", "低级"));

        String json = DictValueRules.serializeOptions(options);

        Assert.assertTrue(json.contains("\"value\":\"HIGH\""));
        Assert.assertEquals(options, DictValueRules.deserializeOptions(json));
        Assert.assertTrue(DictValueRules.deserializeOptions(null).isEmpty());
        assertBiz(() -> DictValueRules.deserializeOptions("{bad-json"), "列表选项格式不正确");
        assertBiz(() -> DictValueRules.deserializeOptions("[{\"value\":\"\",\"label\":\"x\"}]"),
                "列表选项格式不正确");
    }

    private static void assertBiz(Runnable action, String expectedMessage) {
        try {
            action.run();
            Assert.fail("expected BizException: " + expectedMessage);
        } catch (BizException ex) {
            Assert.assertEquals(expectedMessage, ex.getMessage());
        }
    }
}
