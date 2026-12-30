package com.cu.framework.dict;

import com.cu.framework.dict.service.impl.DictValueServiceImpl;

import com.cu.framework.dict.service.impl.DictPlainValueServiceImpl;

import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.strategy.value.DictValueStrategy;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.DictValueType;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.utils.JsonUtil;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典值分发服务测试：策略优先/兜底、四类型校验与规范化、默认值兜底与相等归一化、
 * 加密落库/解密读取与批量装配
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictValueServiceTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    private static final class FakeTextCipher implements TextCipher {
        int encryptCount;
        int decryptCount;

        @Override
        public String encrypt(String plaintext) {
            encryptCount++;
            return "enc:" + Base64.getEncoder().encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public String decrypt(String ciphertext) {
            decryptCount++;
            if (ciphertext == null || !ciphertext.startsWith("enc:")) {
                throw new BizException("字典值解密失败");
            }
            return new String(Base64.getDecoder().decode(ciphertext.substring(4)), StandardCharsets.UTF_8);
        }
    }

    private static SysDictDefine textDefine(long id, String type, String code, int maxLength) {
        return new SysDictDefine().setId(id).setType(type).setCode(code).setName(code)
                .setValueType("TEXT").setMaxLength(maxLength).setStorageEncrypted(false);
    }

    private static List<SysDictDefine> defines() {
        return new ArrayList<>(Arrays.asList(
                textDefine(1L, "USER", "employee_no", 64),
                textDefine(2L, "USER", "title", 64),
                textDefine(3L, "USER", "badge", 64),
                textDefine(10L, "DEPT", "cost_center", 64),
                textDefine(20L, "ROLE", "level", 64)
        ));
    }

    private static DictValueServiceImpl service(List<SysDictDefine> defines, List<SysDictValue> rows,
                                                List<DictValueStrategy> extraStrategies,
                                                TextCipher textCipher) {
        DefaultDictValueStrategy defaultStrategy =
                new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        List<DictValueStrategy> strategies = new ArrayList<>();
        strategies.add(defaultStrategy);
        if (extraStrategies != null) {
            strategies.addAll(extraStrategies);
        }
        DictMaskService maskService = DictTestSupport.maskService();
        return new DictValueServiceImpl(DictTestSupport.defineService(defines), defaultStrategy,
                strategies, textCipher, DictTestSupport.typeService(maskService));
    }

    private static DictValueService defaultService(List<SysDictValue> rows) {
        return service(defines(), rows, null, new FakeTextCipher());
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

    private static String encrypted(String plaintext) {
        return "enc:" + Base64.getEncoder().encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, String> plainValues(DictValueService service, String type, Long targetId,
                                                   Collection<String> codes) {
        return new DictPlainValueServiceImpl(service).mapPlainValuesByTarget(type, targetId, codes);
    }

    @Test
    public void customUserStrategyTakesOverReadWriteDeleteWhileDefaultHandlesOtherTypes() {
        List<SysDictValue> defaultRows = new ArrayList<>();
        DictTestSupport.RecordingStrategy customUser = new DictTestSupport.RecordingStrategy("USER");
        DictTestSupport.RecordingStrategy customProject = new DictTestSupport.RecordingStrategy("PROJECT");
        DictValueService service = service(defines(), defaultRows,
                Arrays.asList(customUser, customProject), new FakeTextCipher());

        Assert.assertTrue(service.supportsType("USER"));
        Assert.assertTrue(service.supportsType("DEPT"));
        Assert.assertTrue(service.supportsType("ROLE"));
        Assert.assertTrue("自定义策略支持的类型也应被识别", service.supportsType("PROJECT"));
        Assert.assertTrue("默认策略开放任意非空类型", service.supportsType("UNKNOWN"));
        Assert.assertFalse(service.supportsType(" "));
        Assert.assertFalse(service.supportsType(null));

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
    public void invalidCodesAndInvalidValuesAreRejectedBeforeAnyWrite() {
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(
                textDefine(1L, "USER", "short_text", 3),
                new SysDictDefine().setId(2L).setType("USER").setCode("amount").setName("金额")
                        .setValueType("NUMBER").setMaxValue("100").setStorageEncrypted(false),
                new SysDictDefine().setId(3L).setType("USER").setCode("level").setName("职级")
                        .setValueType("LIST")
                        .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"}]")
                        .setStorageEncrypted(false),
                new SysDictDefine().setId(4L).setType("USER").setCode("enabled").setName("启用")
                        .setValueType("BOOLEAN").setStorageEncrypted(false),
                textDefine(10L, "DEPT", "cost_center", 64)));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "A")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        Map<String, String> unknown = new LinkedHashMap<>();
        unknown.put("short_text", "NEW");
        unknown.put("not_exists", "X");
        assertBizException("不存在或类型不匹配", () -> service.replaceValues("USER", 100L, unknown));
        Assert.assertEquals("校验失败不应写入任何值", 1, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());

        assertBizException("不存在或类型不匹配",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("cost_center", "C")));
        Assert.assertEquals(1, rows.size());

        assertBizException("不支持的字典类型",
                () -> service.replaceValues(" ", 100L, Collections.singletonMap("x", "y")));

        Map<String, String> nullCode = new HashMap<>();
        nullCode.put(null, "X");
        assertBizException("字典编码不能为空", () -> service.replaceValues("USER", 100L, nullCode));

        assertBizException("文本长度不能超过3",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("short_text", "abcd")));
        assertBizException("数字不能超过最大值100",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("amount", "100.01")));
        assertBizException("数字格式不正确",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("amount", "1e3")));
        assertBizException("值不在可选列表中",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("level", "高级")));
        assertBizException("布尔值仅支持true或false",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("enabled", "TRUE")));
        Assert.assertEquals("非法值校验失败不应写入任何值", 1, rows.size());
        Assert.assertEquals("A", rows.get(0).getTargetValue());
    }

    @Test
    public void validatesFourTypesAndNormalizesNumberValues() {
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(
                textDefine(1L, "USER", "short_text", 3),
                new SysDictDefine().setId(2L).setType("USER").setCode("amount").setName("金额")
                        .setValueType("NUMBER").setMaxValue("100.5").setStorageEncrypted(false),
                new SysDictDefine().setId(3L).setType("USER").setCode("level").setName("职级")
                        .setValueType("LIST")
                        .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"},{\"value\":\"LOW\",\"label\":\"低级\"}]")
                        .setStorageEncrypted(false),
                new SysDictDefine().setId(4L).setType("USER").setCode("enabled").setName("启用")
                        .setValueType("BOOLEAN").setStorageEncrypted(false)));
        List<SysDictValue> rows = new ArrayList<>();
        DictValueService service = service(defines, rows, null, new FakeTextCipher());
        Map<String, String> input = new LinkedHashMap<>();
        input.put("short_text", "文本长");
        input.put("amount", "0010.50");
        input.put("level", "HIGH");
        input.put("enabled", "false");

        service.replaceValues("USER", 100L, input);

        Map<Long, String> stored = new HashMap<>();
        for (SysDictValue storedRow : rows) {
            stored.put(storedRow.getDictId(), storedRow.getTargetValue());
        }
        Assert.assertEquals("文本长", stored.get(1L));
        Assert.assertEquals("10.5", stored.get(2L));
        Assert.assertEquals("HIGH", stored.get(3L));
        Assert.assertEquals("false", stored.get(4L));

        Map<String, String> effective =
                service.mapValuesByTargets("USER", Collections.singletonList(100L)).get(100L);
        Assert.assertEquals("文本长", effective.get("short_text"));
        Assert.assertEquals("10.5", effective.get("amount"));
        Assert.assertEquals("HIGH", effective.get("level"));
        Assert.assertEquals("false", effective.get("enabled"));

        service.replaceValues("USER", 100L, Collections.singletonMap("amount", "-20"));
        Assert.assertEquals("-20", rows.get(0).getTargetValue());
    }

    @Test
    public void defaultValuesFillMissingAndBlankValuesWithoutWritingRows() {
        SysDictDefine withDefault = textDefine(1L, "USER", "employee_no", 64).setDefaultValue("默认值");
        SysDictDefine noDefault = textDefine(2L, "USER", "title", 64);
        SysDictDefine blankDefault = textDefine(3L, "USER", "badge", 64).setDefaultValue("   ");
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(withDefault, noDefault, blankDefault));
        List<SysDictValue> rows = new ArrayList<>();
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        Map<Long, Map<String, String>> effective =
                service.mapValuesByTargets("USER", Arrays.asList(100L, 101L));

        Assert.assertEquals("默认值应按目标生成映射，即使策略没有存储值", 2, effective.size());
        Assert.assertEquals(Collections.singletonMap("employee_no", "默认值"), effective.get(100L));
        Assert.assertEquals(Collections.singletonMap("employee_no", "默认值"), effective.get(101L));
        Assert.assertTrue("默认值不能回写值表", rows.isEmpty());

        service.replaceValues("USER", 100L, Collections.singletonMap("employee_no", "显式值"));
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("显式值", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("employee_no"));

        service.replaceValues("USER", 100L, Collections.singletonMap("employee_no", ""));
        Assert.assertTrue("显式值清除后应回退默认值", rows.isEmpty());
        Assert.assertEquals("默认值", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("employee_no"));
    }

    @Test
    public void normalizedValueEqualToDefaultIsNotStored() {
        SysDictDefine numberDefine = new SysDictDefine().setId(2L).setType("USER").setCode("amount")
                .setName("金额").setValueType("NUMBER").setMaxValue("100").setDefaultValue("10")
                .setStorageEncrypted(false);
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(numberDefine));
        List<SysDictValue> rows = new ArrayList<>();
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        service.replaceValues("USER", 100L, Collections.singletonMap("amount", "010.0"));
        Assert.assertTrue("规范化后等于默认值不应写显式值", rows.isEmpty());
        Assert.assertEquals("10", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("amount"));

        service.replaceValues("USER", 100L, Collections.singletonMap("amount", "20.0"));
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("20", rows.get(0).getTargetValue());

        service.replaceValues("USER", 100L, Collections.singletonMap("amount", "10.00"));
        Assert.assertTrue("等于默认值的已有显式值应被清除", rows.isEmpty());
        Assert.assertEquals("10", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("amount"));
    }

    @Test
    public void encryptedValuesAndDefaultsAreStoredAsCiphertextAndReadAsPlaintext() {
        SysDictDefine encryptedDefine = textDefine(1L, "USER", "secret", 10)
                .setStorageEncrypted(true).setDefaultValue(encrypted("默认密文"));
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(encryptedDefine));
        List<SysDictValue> rows = new ArrayList<>();
        FakeTextCipher textCipher = new FakeTextCipher();
        DictValueService service = service(defines, rows, null, textCipher);

        Assert.assertEquals("默认密文应解密后返回", "默认密文",
                service.mapValuesByTargets("USER", Collections.singletonList(100L)).get(100L).get("secret"));

        String boundary = "1234567890";
        service.replaceValues("USER", 100L, Collections.singletonMap("secret", boundary));
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals(encrypted(boundary), rows.get(0).getTargetValue());
        Assert.assertNotEquals(boundary, rows.get(0).getTargetValue());
        Assert.assertTrue(rows.get(0).getTargetValue().length() > boundary.length());
        Assert.assertEquals(boundary, service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("secret"));
        Assert.assertTrue(textCipher.encryptCount >= 1);
        Assert.assertTrue(textCipher.decryptCount >= 2);

        assertBizException("文本长度不能超过10",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("secret", "12345678901")));
        Assert.assertEquals("超长明文应在加密前被拒绝", encrypted(boundary), rows.get(0).getTargetValue());
    }

    @Test
    public void customStrategyReceivesCiphertextForEncryptedDefinitionAndMappingReturnsPlaintext() {
        SysDictDefine encryptedDefine = textDefine(1L, "USER", "secret", 64).setStorageEncrypted(true);
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(encryptedDefine));
        DictTestSupport.RecordingStrategy customUser = new DictTestSupport.RecordingStrategy("USER");
        DictValueService service = service(defines, new ArrayList<>(), Collections.singletonList(customUser),
                new FakeTextCipher());

        service.replaceValues("USER", 100L, Collections.singletonMap("secret", "敏感值"));

        String stored = customUser.values.get(100L).get(1L);
        Assert.assertEquals(encrypted("敏感值"), stored);
        Assert.assertNotEquals("敏感值", stored);
        Assert.assertEquals("敏感值", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("secret"));
    }

    @Test
    public void missingTextCipherFailsClosed() {
        SysDictDefine encryptedDefine = textDefine(1L, "USER", "secret", 64).setStorageEncrypted(true)
                .setDefaultValue(encrypted("默认值"));
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(encryptedDefine));
        List<SysDictValue> rows = new ArrayList<>();
        DictValueService service = service(defines, rows, null, null);

        assertBizException("加密服务未配置",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("secret", "明文")));
        assertBizException("加密服务未配置",
                () -> service.mapValuesByTargets("USER", Collections.singletonList(100L)));
        Assert.assertTrue(rows.isEmpty());
    }

    @Test
    public void removedListOptionKeepsOldValueReadableButRejectsResave() {
        SysDictDefine listDefine = new SysDictDefine().setId(3L).setType("USER").setCode("level")
                .setName("职级").setValueType("LIST")
                .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"}]")
                .setStorageEncrypted(false);
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(listDefine));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 3L, 100L, "LOW")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        Assert.assertEquals("LOW", service.mapValuesByTargets("USER", Collections.singletonList(100L))
                .get(100L).get("level"));
        assertBizException("值不在可选列表中",
                () -> service.replaceValues("USER", 100L, Collections.singletonMap("level", "LOW")));
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("LOW", rows.get(0).getTargetValue());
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
        Assert.assertEquals("只应包含有有效 USER 值的对象", 1, userDicts.size());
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
    public void filteredMappingOnlyReadsAndDecryptsRequestedCodes() {
        SysDictDefine visible = textDefine(1L, "USER", "visible", 64).setDefaultValue("默认值");
        SysDictDefine secret = textDefine(2L, "USER", "secret", 64).setStorageEncrypted(true);
        SysDictDefine unrequestedEncrypted = textDefine(3L, "USER", "other_secret", 64)
                .setStorageEncrypted(true).setDefaultValue("不是合法密文");
        SysDictDefine blankDefault = textDefine(4L, "USER", "blank", 64).setDefaultValue("   ");
        SysDictDefine dept = textDefine(10L, "DEPT", "cost_center", 64);
        List<SysDictDefine> defines = new ArrayList<>(
                Arrays.asList(visible, secret, unrequestedEncrypted, blankDefault, dept));
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 2L, 100L, encrypted("敏感值")),
                row(2L, 3L, 100L, encrypted("不应读取")),
                row(3L, 10L, 100L, "D")));
        FakeTextCipher cipher = new FakeTextCipher();
        DictValueService service = service(defines, rows, null, cipher);

        Map<String, String> values = service.mapValuesByTarget("USER", 100L,
                Arrays.asList(" secret ", "visible", "missing", "cost_center", "blank", " "));
        Assert.assertEquals(2, values.size());
        Assert.assertEquals("敏感值", values.get("secret"));
        Assert.assertEquals("默认值", values.get("visible"));
        Assert.assertFalse(values.containsKey("other_secret"));
        Assert.assertFalse(values.containsKey("blank"));
        Assert.assertFalse(values.containsKey("cost_center"));
        Assert.assertEquals("只应解密被请求的加密值", 1, cipher.decryptCount);

        Assert.assertTrue(service.mapValuesByTarget("USER", 100L, Collections.emptyList()).isEmpty());
        Assert.assertTrue(service.mapValuesByTarget("USER", 100L, Arrays.asList(" ", null)).isEmpty());
        Assert.assertTrue(service.mapValuesByTarget("USER", null, Collections.singletonList("secret")).isEmpty());
        assertBizException("字典值解密失败",
                () -> service.mapValuesByTargets("USER", Collections.singletonList(100L)));
    }

    @Test
    public void filteredMappingUsesCustomStrategyAndKeepsTargetOrder() {
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(
                textDefine(1L, "USER", "employee_no", 64),
                textDefine(2L, "USER", "title", 64)));
        DictTestSupport.RecordingStrategy customUser = new DictTestSupport.RecordingStrategy("USER");
        DictValueService service = service(defines, new ArrayList<>(), Collections.singletonList(customUser),
                new FakeTextCipher());
        Map<String, String> input = new LinkedHashMap<>();
        input.put("employee_no", "A001");
        input.put("title", "T");
        service.replaceValues("USER", 100L, input);

        Map<Long, Map<String, String>> filtered = service.mapValuesByTargets(
                "USER", Arrays.asList(100L, 101L), Collections.singletonList("employee_no"));
        Assert.assertEquals(1, filtered.size());
        Assert.assertEquals(Collections.singletonMap("employee_no", "A001"), filtered.get(100L));
        Assert.assertTrue(customUser.calls.contains("list"));
    }

    @Test
    public void displayEncryptedValuesAndDefaultsAreMaskedWhilePlainMethodReturnsPlaintext() {
        SysDictDefine phone = textDefine(1L, "USER", "phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)));
        SysDictDefine defaultPhone = textDefine(2L, "USER", "backup_phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)))
                .setDefaultValue("13900139000");
        SysDictDefine employeeNo = textDefine(3L, "USER", "employee_no", 32);
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(phone, defaultPhone, employeeNo));
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "13812345678"),
                row(2L, 3L, 100L, "A001")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        Map<String, String> masked = service.mapValuesByTarget("USER", 100L,
                Arrays.asList("phone", "backup_phone", "employee_no"));
        Assert.assertEquals("138****5678", masked.get("phone"));
        Assert.assertEquals("默认值也应脱敏", "139****9000", masked.get("backup_phone"));
        Assert.assertEquals("未开启展示加密的保持明文", "A001", masked.get("employee_no"));
        Assert.assertEquals("脱敏默认值不应写入值表", 2, rows.size());

        Map<String, String> plain = plainValues(service, "USER", 100L,
                Arrays.asList("phone", "backup_phone", "employee_no"));
        Assert.assertEquals("13812345678", plain.get("phone"));
        Assert.assertEquals("13900139000", plain.get("backup_phone"));
        Assert.assertEquals("A001", plain.get("employee_no"));
    }

    @Test
    public void storageAndDisplayEncryptedDefinitionDecryptsThenMasks() {
        SysDictDefine secretPhone = textDefine(1L, "USER", "phone", 32)
                .setStorageEncrypted(true)
                .setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)));
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(secretPhone));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(
                row(1L, 1L, 100L, encrypted("13812345678"))));
        FakeTextCipher cipher = new FakeTextCipher();
        DictValueService service = service(defines, rows, null, cipher);

        Assert.assertEquals("详情读取应解密后再脱敏",
                "138****5678", service.mapValuesByTarget("USER", 100L,
                        Collections.singletonList("phone")).get("phone"));
        Assert.assertEquals("本人通道返回解密后的明文",
                "13812345678", plainValues(service, "USER", 100L,
                        Collections.singletonList("phone")).get("phone"));
        Assert.assertTrue(cipher.decryptCount >= 2);
        Assert.assertEquals("值表仍为密文", encrypted("13812345678"), rows.get(0).getTargetValue());
    }

    @Test
    public void updateMaskedEchoOfStoredValueIsKeptAndProtectedFromDeletion() {
        SysDictDefine phone = textDefine(1L, "USER", "phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)));
        SysDictDefine employeeNo = textDefine(2L, "USER", "employee_no", 32);
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(phone, employeeNo));
        List<SysDictValue> rows = new ArrayList<>(Arrays.asList(
                row(1L, 1L, 100L, "13812345678"),
                row(2L, 2L, 100L, "A001")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("phone", "138****5678"));

        Assert.assertEquals("未出现的编码仍按全量替换删除", 1, rows.size());
        Assert.assertEquals("脱敏回写的编码保留原显式值", Long.valueOf(1L), rows.get(0).getDictId());
        Assert.assertEquals("13812345678", rows.get(0).getTargetValue());
        Assert.assertEquals("138****5678", service.mapValuesByTarget("USER", 100L,
                Collections.singletonList("phone")).get("phone"));
    }

    @Test
    public void updateMaskedEchoOfStorageEncryptedValueDecryptsBeforeComparingAndKeepsCiphertext() {
        SysDictDefine phone = textDefine(1L, "USER", "phone", 32).setStorageEncrypted(true)
                .setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)));
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(phone));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(
                row(1L, 1L, 100L, encrypted("13812345678"))));
        FakeTextCipher cipher = new FakeTextCipher();
        DictValueService service = service(defines, rows, null, cipher);

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("phone", "138****5678"));

        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("回写未修改应保留原密文", encrypted("13812345678"), rows.get(0).getTargetValue());
        Assert.assertTrue("比较当前生效值需要先解密", cipher.decryptCount >= 1);
        Assert.assertTrue("未重新加密", cipher.encryptCount == 0);
    }

    @Test
    public void updateMaskedEchoOfDefaultValueLeavesNoExplicitRow() {
        SysDictDefine backupPhone = textDefine(1L, "USER", "backup_phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)))
                .setDefaultValue("13900139000");
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(backupPhone));
        List<SysDictValue> rows = new ArrayList<>();
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("backup_phone", "139****9000"));

        Assert.assertTrue("回写默认值脱敏形态不产生显式值", rows.isEmpty());
        Assert.assertEquals("139****9000", service.mapValuesByTarget("USER", 100L,
                Collections.singletonList("backup_phone")).get("backup_phone"));
        Assert.assertEquals("13900139000", plainValues(service, "USER", 100L,
                Collections.singletonList("backup_phone")).get("backup_phone"));
    }

    @Test
    public void updateMaskedEchoOfNumberSkipsDecimalValidationAndKeepsValue() {
        SysDictDefine bonus = new SysDictDefine().setId(1L).setType("USER").setCode("bonus").setName("奖金")
                .setValueType("NUMBER").setMaxValue("100000").setStorageEncrypted(false)
                .setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("CUSTOM", 2, 1)));
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(bonus));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "12345")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("bonus", "12**5"));
        Assert.assertEquals("NUMBER 脱敏形态回写不触发数字校验错误", "12345", rows.get(0).getTargetValue());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("bonus", "54321"));
        Assert.assertEquals("提交新明文值正常保存", "54321", rows.get(0).getTargetValue());

        assertBizException("数字格式不正确",
                () -> service.replaceValuesOnUpdate("USER", 100L,
                        Collections.singletonMap("bonus", "123**")));
        Assert.assertEquals("非法新值不应覆盖", "54321", rows.get(0).getTargetValue());
    }

    @Test
    public void updateNewPlaintextSavesAndBlankClearsWhileAddPathIsNotEchoProtected() {
        SysDictDefine phone = textDefine(1L, "USER", "phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)));
        SysDictDefine backupPhone = textDefine(2L, "USER", "backup_phone", 32).setDisplayEncrypted(true)
                .setMaskConfig(JsonUtil.toJson(new DictMaskConfig("PHONE", null, null)))
                .setDefaultValue("13900139000");
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(phone, backupPhone));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "13812345678")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("phone", "13900001111"));
        Assert.assertEquals("非脱敏形态按新明文保存", "13900001111", rows.get(0).getTargetValue());

        service.replaceValuesOnUpdate("USER", 100L, Collections.singletonMap("phone", "  "));
        Assert.assertTrue("空白提交仍清除显式值", rows.isEmpty());

        service.replaceValues("USER", 200L, Collections.singletonMap("backup_phone", "139****9000"));
        Assert.assertEquals("新增路径不启用回写保护，字面值按新明文保存", 1, rows.size());
        Assert.assertEquals(Long.valueOf(200L), rows.get(0).getTargetId());
        Assert.assertEquals("139****9000", rows.get(0).getTargetValue());
    }

    @Test
    public void displayEncryptedReadFailsClosedWhenRuleMissingOrUnregistered() {
        SysDictDefine unknownRule = textDefine(1L, "USER", "phone", 32).setDisplayEncrypted(true)
                .setMaskConfig("{\"type\":\"UNKNOWN\",\"prefix\":null,\"suffix\":null}");
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(unknownRule));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(row(1L, 1L, 100L, "13812345678")));
        DictValueService service = service(defines, rows, null, new FakeTextCipher());

        assertBizException("不支持的脱敏规则类型",
                () -> service.mapValuesByTarget("USER", 100L, Collections.singletonList("phone")));
        Assert.assertEquals("本人通道不依赖展示脱敏规则", "13812345678",
                plainValues(service, "USER", 100L, Collections.singletonList("phone")).get("phone"));

        SysDictDefine missingConfig = textDefine(2L, "USER", "email", 32).setDisplayEncrypted(true)
                .setDefaultValue("a@example.com");
        List<SysDictDefine> missingDefines = new ArrayList<>(Collections.singletonList(missingConfig));
        DictValueService missingService = service(missingDefines, rows, null, new FakeTextCipher());
        assertBizException("脱敏规则配置不能为空",
                () -> missingService.mapValuesByTarget("USER", 100L, Collections.singletonList("email")));

        DefaultDictValueStrategy defaultStrategy =
                new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        DictValueService noMaskService = new DictValueServiceImpl(DictTestSupport.defineService(defines),
                defaultStrategy, Collections.singletonList(defaultStrategy), new FakeTextCipher(), null);
        assertBizException("脱敏服务未配置",
                () -> noMaskService.mapValuesByTarget("USER", 100L, Collections.singletonList("phone")));
    }

    @Test
    public void normalServiceDoesNotExposePublicPlaintextReadBypass() {
        boolean exposed = Arrays.stream(DictValueService.class.getMethods())
                .anyMatch(method -> "mapPlainValuesByTarget".equals(method.getName()));
        Assert.assertFalse("普通服务不应公开绕过展示脱敏的入口", exposed);
    }

    @Test
    public void typeConstantValueIsStable() {
        Assert.assertEquals("TEXT", DictValueType.TEXT);
        Assert.assertEquals("NUMBER", DictValueType.NUMBER);
        Assert.assertEquals("LIST", DictValueType.LIST);
        Assert.assertEquals("BOOLEAN", DictValueType.BOOLEAN);
    }
}
