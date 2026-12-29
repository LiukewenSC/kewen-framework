package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.entity.SysDictValue;
import com.cu.framework.basic.exception.BizException;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典值分发服务测试：策略优先/兜底、类型校验、全量替换、空白清除、批量装配与按定义清理
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictValueServiceTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    private static List<SysDictDefine> defines() {
        return new ArrayList<>(Arrays.asList(
                new SysDictDefine().setId(1L).setType("USER").setCode("employee_no").setName("工号").setValueType("TEXT"),
                new SysDictDefine().setId(2L).setType("USER").setCode("title").setName("职级").setValueType("TEXT"),
                new SysDictDefine().setId(3L).setType("USER").setCode("badge").setName("工牌").setValueType("TEXT"),
                new SysDictDefine().setId(10L).setType("DEPT").setCode("cost_center").setName("成本中心").setValueType("TEXT"),
                new SysDictDefine().setId(20L).setType("ROLE").setCode("level").setName("级别").setValueType("TEXT")
        ));
    }

    private static DictValueService defaultService(List<SysDictValue> rows) {
        DefaultDictValueStrategy defaultStrategy =
                new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        return new DictValueService(DictTestSupport.defineService(defines()), defaultStrategy,
                Collections.singletonList(defaultStrategy));
    }

    private static SysDictValue row(long id, long dictId, long targetId, String value) {
        return new SysDictValue().setId(id).setDictId(dictId).setTargetId(targetId).setTargetValue(value);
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
    public void customUserStrategyTakesOverReadWriteDeleteWhileDefaultHandlesOtherTypes() {
        List<SysDictValue> defaultRows = new ArrayList<>();
        DefaultDictValueStrategy defaultStrategy =
                new DefaultDictValueStrategy(DictTestSupport.valueService(defaultRows));
        DictTestSupport.RecordingStrategy customUser = new DictTestSupport.RecordingStrategy("USER");
        DictTestSupport.RecordingStrategy customProject = new DictTestSupport.RecordingStrategy("PROJECT");
        DictValueService service = new DictValueService(
                DictTestSupport.defineService(defines()), defaultStrategy,
                Arrays.asList(defaultStrategy, customUser, customProject));

        Assert.assertTrue(service.supportsType("USER"));
        Assert.assertTrue(service.supportsType("DEPT"));
        Assert.assertTrue(service.supportsType("ROLE"));
        Assert.assertTrue("自定义策略支持的类型也应被识别", service.supportsType("PROJECT"));
        Assert.assertFalse(service.supportsType("UNKNOWN"));
        Assert.assertFalse(service.supportsType(" "));

        service.replaceValues("USER", 100L, Collections.singletonMap("employee_no", "A001"));
        Assert.assertEquals("USER 应走自定义策略", 1, customUser.saveCount);
        Assert.assertTrue("默认存储不应收到 USER 值", defaultRows.isEmpty());
        Map<Long, Map<String, String>> userDicts =
                service.mapValuesByTargets("USER", Collections.singletonList(100L));
        Assert.assertEquals("A001", userDicts.get(100L).get("employee_no"));
        Assert.assertTrue(customUser.calls.contains("list"));

        service.replaceValues("DEPT", 100L, Collections.singletonMap("cost_center", "C1"));
        Assert.assertEquals("DEPT 仍走默认策略", 1, defaultRows.size());
        Assert.assertEquals(Long.valueOf(10L), defaultRows.get(0).getDictId());
        Assert.assertFalse("自定义 USER 策略不应收到 DEPT 值", customUser.values.containsKey(10L));
        Map<Long, Map<String, String>> deptDicts =
                service.mapValuesByTargets("DEPT", Collections.singletonList(100L));
        Assert.assertEquals("C1", deptDicts.get(100L).get("cost_center"));

        service.deleteByTarget("USER", 100L);
        Assert.assertEquals(1, customUser.deleteByTargetCount);
        Assert.assertTrue(customUser.values.isEmpty());
        Assert.assertFalse("删除 USER 值不应影响 DEPT 默认存储", defaultRows.isEmpty());

        service.deleteByTarget("DEPT", 100L);
        Assert.assertTrue(defaultRows.isEmpty());

        defaultRows.add(row(1L, 10L, 100L, "C1"));
        service.deleteByDict(1L);
        Assert.assertEquals("删除 USER 定义走自定义策略", 1, customUser.deleteByDictCount);
        service.deleteByDict(10L);
        Assert.assertTrue("删除 DEPT 定义走默认策略清值", defaultRows.isEmpty());
    }

    @Test
    public void replaceValuesNullLeavesExistingValuesUntouched() {
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "A"), row(2L, 2L, 100L, "B")));
        DictValueService service = defaultService(rows);

        service.replaceValues("USER", 100L, null);

        Assert.assertEquals(2, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());
        Assert.assertEquals("B", rows.get(1).getTargetValue());
    }

    @Test
    public void replaceValuesUpsertsPresentAndDeletesOmittedCodes() {
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "A"), row(2L, 2L, 100L, "B")));
        DictValueService service = defaultService(rows);
        Map<String, String> input = new LinkedHashMap<>();
        input.put("employee_no", "A2");
        input.put("badge", "X");

        service.replaceValues("USER", 100L, input);

        Map<Long, String> stored = new HashMap<>();
        for (SysDictValue storedRow : rows) {
            Assert.assertEquals(Long.valueOf(100L), storedRow.getTargetId());
            stored.put(storedRow.getDictId(), storedRow.getTargetValue());
        }
        Assert.assertEquals("未出现的已存 code 应被删除，新出现的应新增", 2, stored.size());
        Assert.assertEquals("A2", stored.get(1L));
        Assert.assertEquals("X", stored.get(3L));
        Assert.assertNull("未传入的 title 应被删除", stored.get(2L));
    }

    @Test
    public void replaceValuesEmptyMapClearsAllValuesOfThatTypeOnly() {
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "A"), row(2L, 2L, 100L, "B"), row(3L, 10L, 100L, "D")));
        DictValueService service = defaultService(rows);

        service.replaceValues("USER", 100L, Collections.emptyMap());

        Assert.assertEquals("只应清理 USER 类型值", 1, rows.size());
        Assert.assertEquals(Long.valueOf(10L), rows.get(0).getDictId());
        Assert.assertEquals("D", rows.get(0).getTargetValue());
    }

    @Test
    public void blankValueClearsExistingCodeAndSkipsNewValue() {
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "A"), row(2L, 2L, 100L, "B")));
        DictValueService service = defaultService(rows);
        Map<String, String> input = new LinkedHashMap<>();
        input.put("employee_no", "   ");
        input.put("title", "B2");

        service.replaceValues("USER", 100L, input);

        Assert.assertEquals(1, rows.size());
        Assert.assertEquals(Long.valueOf(2L), rows.get(0).getDictId());
        Assert.assertEquals("B2", rows.get(0).getTargetValue());
    }

    @Test
    public void invalidCodesAndTooLongValuesAreRejectedBeforeAnyWrite() {
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "A")));
        DictValueService service = defaultService(rows);

        Map<String, String> unknown = new LinkedHashMap<>();
        unknown.put("employee_no", "NEW");
        unknown.put("not_exists", "X");
        assertBizException("不存在或类型不匹配", () -> service.replaceValues("USER", 100L, unknown));
        Assert.assertEquals("校验失败不应写入任何值", 1, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());

        assertBizException("不存在或类型不匹配",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("cost_center", "C")));
        Assert.assertEquals(1, rows.size());

        assertBizException("不支持的字典类型",
                () -> service.replaceValues("PROJECT", 100L, Collections.singletonMap("x", "y")));

        Map<String, String> nullCode = new HashMap<>();
        nullCode.put(null, "X");
        assertBizException("字典编码不能为空", () -> service.replaceValues("USER", 100L, nullCode));

        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < DictValueService.MAX_VALUE_LENGTH + 1; i++) {
            tooLong.append('a');
        }
        assertBizException("512",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("title", tooLong.toString())));
        Assert.assertEquals("超长值不应写入", 1, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());
    }

    @Test
    public void mapValuesByTargetsIsolatesTypesAndOmitsBlankOrMissingValues() {
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "A"),
                row(2L, 10L, 100L, "D"),
                row(3L, 20L, 100L, "R"),
                row(4L, 2L, 101L, "   ")));
        DictValueService service = defaultService(rows);

        Map<Long, Map<String, String>> userDicts =
                service.mapValuesByTargets("USER", Arrays.asList(100L, 101L, 102L));
        Assert.assertEquals("只应包含有 USER 值的对象", 1, userDicts.size());
        Assert.assertEquals(Collections.singletonMap("employee_no", "A"), userDicts.get(100L));
        Assert.assertFalse("DEPT 定义的值不得混入 USER 映射", userDicts.get(100L).containsKey("cost_center"));
        Assert.assertFalse("空白值不应出现", userDicts.containsKey(101L));

        Map<Long, Map<String, String>> roleDicts =
                service.mapValuesByTargets("ROLE", Collections.singletonList(100L));
        Assert.assertEquals(Collections.singletonMap("level", "R"), roleDicts.get(100L));
        Assert.assertTrue(service.mapValuesByTargets("DEPT", Collections.emptyList()).isEmpty());
    }

    @Test
    public void deleteByDictIgnoresMissingDefinition() {
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "A")));
        defaultService(rows).deleteByDict(404L);
        Assert.assertEquals(1, rows.size());
    }

    @Test
    public void typeConstantValueIsStable() {
        Assert.assertEquals("USER", DictTypeConstant.USER);
        Assert.assertEquals("DEPT", DictTypeConstant.DEPT);
        Assert.assertEquals("ROLE", DictTypeConstant.ROLE);
        Assert.assertEquals("TEXT", DictTypeConstant.VALUE_TYPE_TEXT);
    }
}
