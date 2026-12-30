package com.cu.framework.dict;

import com.cu.framework.dict.service.impl.DictDefineServiceImpl;
import com.cu.framework.dict.service.impl.DictValueServiceImpl;

import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.service.DictDefineService;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.model.DictOption;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.req.DictDefineUpdateReq;
import com.cu.framework.dict.model.resp.DictDefineResp;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 字典定义管理服务测试：四种值类型配置、默认值加解密、编辑规则、删除级联与列表分页
 *
 * @author kewen
 * @since 2026-12-29
 */
public class DictDefineServiceTest {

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

    private static final class Fixture {
        final List<SysDictDefine> defines = new ArrayList<>();
        final List<SysDictValue> values = new ArrayList<>();
        final FakeTextCipher textCipher = new FakeTextCipher();
        final DictDefineService service;

        Fixture(SysDictDefine... initialDefines) {
            defines.addAll(Arrays.asList(initialDefines));
            DefaultDictValueStrategy defaultStrategy =
                    new DefaultDictValueStrategy(DictTestSupport.valueService(values));
            DictMaskService maskService = DictTestSupport.maskService();
            DictTypeService typeService = DictTestSupport.typeService(maskService);
            DictValueService dictValueService = new DictValueServiceImpl(
                    DictTestSupport.defineService(defines), defaultStrategy,
                    Collections.singletonList(defaultStrategy), textCipher, typeService);
            service = new DictDefineServiceImpl(
                    DictTestSupport.defineService(defines), dictValueService, textCipher,
                    maskService, typeService);
        }
    }

    private static SysDictDefine textDefine(long id, String type, String code, String name, int maxLength) {
        return new SysDictDefine().setId(id).setType(type).setCode(code).setName(name)
                .setValueType("TEXT").setMaxLength(maxLength).setStorageEncrypted(false)
                .setDisplayEncrypted(false);
    }

    private static DictDefineAddReq textAdd(String type, String code, String name, Integer maxLength,
                                            String defaultValue, String remark) {
        return new DictDefineAddReq(type, code, name, "TEXT", maxLength, null, null, false, null, null,
                defaultValue, remark);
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
    public void addPersistsTextDefinitionWithLimitAndDefault() {
        Fixture fixture = new Fixture();

        boolean added = fixture.service.add(
                new DictDefineAddReq(" USER ", " employee_no ", "工号", null, 64, null, null, null, null, null,
                        " A001 ", "备注"));

        Assert.assertTrue(added);
        Assert.assertEquals(1, fixture.defines.size());
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertNotNull(saved.getId());
        Assert.assertEquals("USER", saved.getType());
        Assert.assertEquals("employee_no", saved.getCode());
        Assert.assertEquals("工号", saved.getName());
        Assert.assertEquals("TEXT", saved.getValueType());
        Assert.assertEquals(Integer.valueOf(64), saved.getMaxLength());
        Assert.assertNull(saved.getMaxValue());
        Assert.assertNull(saved.getListOptions());
        Assert.assertEquals(Boolean.FALSE, saved.getStorageEncrypted());
        Assert.assertEquals(Boolean.FALSE, saved.getDisplayEncrypted());
        Assert.assertNull(saved.getMaskConfig());
        Assert.assertEquals(" A001 ", saved.getDefaultValue());
        Assert.assertEquals("备注", saved.getRemark());
        Assert.assertEquals(0, fixture.textCipher.encryptCount);
    }

    @Test
    public void addPersistsTypeSpecificConfigurations() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "level", "职级", "LIST", 99, "100", Arrays.asList(
                        new DictOption("HIGH", "高级"), new DictOption("LOW", "低级")),
                false, null, null, "LOW", null)));
        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "age", "年龄", "NUMBER", null, "0100.50", null, false, null, null, "0010.50", null)));
        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "enabled", "启用", "BOOLEAN", 10, "100", Arrays.asList(
                        new DictOption("x", "X")), false, null, null, "true", null)));

        SysDictDefine listDefine = fixture.defines.get(0);
        Assert.assertEquals("LIST", listDefine.getValueType());
        Assert.assertNull(listDefine.getMaxLength());
        Assert.assertNull(listDefine.getMaxValue());
        Assert.assertEquals("[{\"value\":\"HIGH\",\"label\":\"高级\"},{\"value\":\"LOW\",\"label\":\"低级\"}]",
                listDefine.getListOptions());
        Assert.assertEquals("LOW", listDefine.getDefaultValue());

        SysDictDefine numberDefine = fixture.defines.get(1);
        Assert.assertEquals("NUMBER", numberDefine.getValueType());
        Assert.assertNull(numberDefine.getMaxLength());
        Assert.assertEquals("100.5", numberDefine.getMaxValue());
        Assert.assertEquals("10.5", numberDefine.getDefaultValue());

        SysDictDefine booleanDefine = fixture.defines.get(2);
        Assert.assertEquals("BOOLEAN", booleanDefine.getValueType());
        Assert.assertNull(booleanDefine.getMaxLength());
        Assert.assertNull(booleanDefine.getMaxValue());
        Assert.assertNull(booleanDefine.getListOptions());
        Assert.assertEquals("true", booleanDefine.getDefaultValue());
    }

    @Test
    public void openTypeDefinitionCanBeCreatedWithoutRegisteringStrategy() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(textAdd("ORDER", "channel", "订单渠道", 32, null, null)));

        Assert.assertEquals(1, fixture.defines.size());
        Assert.assertEquals("ORDER", fixture.defines.get(0).getType());
        Assert.assertEquals("channel", fixture.defines.get(0).getCode());
    }

    @Test
    public void addRejectsInvalidDefinitionsWithoutPersisting() {
        Fixture fixture = new Fixture();

        assertBizException("字典类型不能为空",
                () -> fixture.service.add(textAdd(" ", "x", "X", 10, null, null)));
        assertBizException("不支持的值类型: DATE",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "DATE", 10, null, null,
                        false, null, null, null, null)));
        assertBizException("TEXT最大长度必须为正整数",
                () -> fixture.service.add(textAdd("USER", "x", "X", null, null, null)));
        assertBizException("TEXT最大长度必须为正整数",
                () -> fixture.service.add(textAdd("USER", "x", "X", 0, null, null)));
        assertBizException("最大值为合法十进制数",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "NUMBER", null, "1e3",
                        null, false, null, null, null, null)));
        assertBizException("列表选项不能为空",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Collections.emptyList(), false, null, null, null, null)));
        assertBizException("列表选项值不能重复: A",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Arrays.asList(new DictOption("A", "甲"), new DictOption("A", "乙")),
                        false, null, null, null, null)));
        assertBizException("文本长度不能超过10",
                () -> fixture.service.add(textAdd("USER", "x", "X", 10, "01234567890", null)));
        assertBizException("值不在可选列表中",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Collections.singletonList(new DictOption("A", "甲")), false, null, null, "B", null)));
        assertBizException("数字不能超过最大值10",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "NUMBER", null, "10",
                        null, false, null, null, "10.1", null)));
        assertBizException("布尔值仅支持true或false",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "BOOLEAN", null, null,
                        null, false, null, null, "TRUE", null)));
        assertBizException("字典名称不能为空",
                () -> fixture.service.add(textAdd("USER", "x", "  ", 10, null, null)));
        assertBizException("字典定义信息不能为空", () -> fixture.service.add(null));

        Assert.assertTrue(fixture.defines.isEmpty());
    }

    @Test
    public void addRejectsDuplicateTypeAndCodeButAllowsSameCodeForOtherType() {
        Fixture fixture = new Fixture(textDefine(1L, "USER", "employee_no", "工号", 64));

        assertBizException("字典编码已存在",
                () -> fixture.service.add(textAdd("USER", "employee_no", "另一个工号", 64, null, null)));
        Assert.assertEquals(1, fixture.defines.size());

        Assert.assertTrue(fixture.service.add(textAdd("DEPT", "employee_no", "部门工号", 64, null, null)));
        Assert.assertEquals(2, fixture.defines.size());
    }

    @Test
    public void updateChangesEditableFieldsWhileTypeCodeAndEncryptedStayImmutable() throws Exception {
        SysDictDefine existing = new SysDictDefine().setId(1L).setType("USER").setCode("employee_no")
                .setName("旧名称").setValueType("TEXT").setMaxLength(100).setStorageEncrypted(true)
                .setDefaultValue(encrypted("旧默认")).setRemark("旧备注");
        Fixture fixture = new Fixture(existing);

        boolean updated = fixture.service.update(new DictDefineUpdateReq(
                1L, " 新名称 ", "新备注", 200, null, null, null, null, "新默认"));

        Assert.assertTrue(updated);
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals("新名称", saved.getName());
        Assert.assertEquals("新备注", saved.getRemark());
        Assert.assertEquals(Integer.valueOf(200), saved.getMaxLength());
        Assert.assertNull(saved.getMaxValue());
        Assert.assertNull(saved.getListOptions());
        Assert.assertEquals("type 与 code 建档后不可改", "USER", saved.getType());
        Assert.assertEquals("type 与 code 建档后不可改", "employee_no", saved.getCode());
        Assert.assertEquals("storageEncrypted 建档后不可改", Boolean.TRUE, saved.getStorageEncrypted());
        Assert.assertNotEquals("新默认", saved.getDefaultValue());
        Assert.assertEquals(encrypted("新默认"), saved.getDefaultValue());
        Assert.assertEquals("新默认", fixture.service.list("USER").get(0).defaultValue());

        Set<String> components = new HashSet<>();
        for (RecordComponent component : DictDefineUpdateReq.class.getRecordComponents()) {
            components.add(component.getName());
        }
        Assert.assertEquals("更新模型不允许提交 type/code/storageEncrypted",
                new HashSet<>(Arrays.asList("id", "name", "remark", "maxLength", "maxValue", "options",
                        "displayEncrypted", "maskConfig", "defaultValue")), components);
        assertBizException("字典定义不存在",
                () -> fixture.service.update(new DictDefineUpdateReq(404L, "x", null, null, null, null,
                        null, null, null)));
        assertBizException("字典定义ID为空",
                () -> fixture.service.update(new DictDefineUpdateReq(null, "x", null, null, null, null,
                        null, null, null)));
    }

    @Test
    public void updateValidatesDefaultAgainstNewConfigAndAllowsClearing() {
        SysDictDefine listDefine = new SysDictDefine().setId(1L).setType("USER").setCode("level")
                .setName("职级").setValueType("LIST")
                .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"},{\"value\":\"LOW\",\"label\":\"低级\"}]")
                .setDefaultValue("LOW").setStorageEncrypted(false);
        Fixture fixture = new Fixture(listDefine);

        assertBizException("值不在可选列表中", () -> fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, Collections.singletonList(new DictOption("HIGH", "高级")),
                null, null, null)));
        Assert.assertEquals("失败后原定义不变", "LOW", fixture.defines.get(0).getDefaultValue());
        Assert.assertTrue(fixture.defines.get(0).getListOptions().contains("LOW"));

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, Collections.singletonList(new DictOption("HIGH", "高级")),
                null, null, "HIGH")));
        Assert.assertEquals("HIGH", fixture.defines.get(0).getDefaultValue());
        Assert.assertEquals("[{\"value\":\"HIGH\",\"label\":\"高级\"}]", fixture.defines.get(0).getListOptions());

    }

    @Test
    public void updateTextLimitValidatesDefaultAndAllowsClearing() {
        SysDictDefine textDefine = new SysDictDefine().setId(2L).setType("USER").setCode("note")
                .setName("备注").setValueType("TEXT").setMaxLength(10)
                .setDefaultValue("0123456789").setStorageEncrypted(false);
        Fixture fixture = new Fixture(textDefine);

        assertBizException("文本长度不能超过5", () -> fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, 5, null, null, null, null, "0123456")));
        Assert.assertEquals("失败后原定义不变", Integer.valueOf(10), fixture.defines.get(0).getMaxLength());
        Assert.assertEquals("0123456789", fixture.defines.get(0).getDefaultValue());

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, 5, null, null, null, null, "01234")));
        Assert.assertEquals(Integer.valueOf(5), fixture.defines.get(0).getMaxLength());
        Assert.assertEquals("01234", fixture.defines.get(0).getDefaultValue());

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, null, null, null, null, null, "")));
        Assert.assertNull(fixture.defines.get(0).getDefaultValue());
        Assert.assertNull(fixture.service.list("USER").get(0).defaultValue());
    }

    @Test
    public void encryptedDefaultIsStoredAsCiphertextAndReturnedAsPlaintext() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "secret", "敏感信息", "TEXT", 64, null, null, true, null, null, "秘密值", null)));
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals(Boolean.TRUE, saved.getStorageEncrypted());
        Assert.assertNotEquals("秘密值", saved.getDefaultValue());
        Assert.assertTrue(saved.getDefaultValue().startsWith("enc:"));
        Assert.assertEquals(1, fixture.textCipher.encryptCount);

        DictDefineResp resp = fixture.service.list("USER").get(0);
        Assert.assertEquals("秘密值", resp.defaultValue());
        Assert.assertEquals(Boolean.TRUE, resp.storageEncrypted());
        Assert.assertTrue(fixture.textCipher.decryptCount >= 1);

        PageReq pageReq = new PageReq();
        pageReq.setPage(1);
        pageReq.setSize(10);
        PageResult<DictDefineResp> page = fixture.service.page(pageReq, "USER");
        Assert.assertEquals("秘密值", page.getData().get(0).defaultValue());
    }

    @Test
    public void deleteCascadesValuesAndLeavesOtherDefinitionsUntouched() {
        SysDictDefine userDefine = textDefine(1L, "USER", "employee_no", "工号", 64);
        SysDictDefine deptDefine = textDefine(2L, "DEPT", "cost_center", "成本中心", 64);
        Fixture fixture = new Fixture(userDefine, deptDefine);
        fixture.values.add(new SysDictValue().setId(1L).setDictId(1L).setTargetId(100L).setTargetValue("A"));
        fixture.values.add(new SysDictValue().setId(2L).setDictId(1L).setTargetId(101L).setTargetValue("B"));
        fixture.values.add(new SysDictValue().setId(3L).setDictId(2L).setTargetId(100L).setTargetValue("C"));

        Assert.assertTrue(fixture.service.delete(1L));

        Assert.assertEquals(1, fixture.defines.size());
        Assert.assertEquals(Long.valueOf(2L), fixture.defines.get(0).getId());
        Assert.assertEquals("应删除被删定义的全部值", 1, fixture.values.size());
        Assert.assertEquals(Long.valueOf(2L), fixture.values.get(0).getDictId());
        Assert.assertEquals("C", fixture.values.get(0).getTargetValue());

        assertBizException("字典定义不存在", () -> fixture.service.delete(404L));
        assertBizException("字典定义ID不能为空", () -> fixture.service.delete(null));
    }

    @Test
    public void listAndPageFilterByTypeInIdOrderAndReturnOptions() {
        SysDictDefine listDefine = new SysDictDefine().setId(2L).setType("USER").setCode("title").setName("职级")
                .setValueType("LIST")
                .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"}]")
                .setStorageEncrypted(false);
        Fixture fixture = new Fixture(
                textDefine(3L, "DEPT", "cost_center", "成本中心", 64),
                textDefine(1L, "USER", "employee_no", "工号", 64),
                listDefine,
                textDefine(4L, "ROLE", "level", "级别", 64));

        List<DictDefineResp> all = fixture.service.list(null);
        Assert.assertEquals(4, all.size());
        Assert.assertEquals(Long.valueOf(1L), all.get(0).id());

        List<DictDefineResp> userDefines = fixture.service.list("USER");
        Assert.assertEquals(2, userDefines.size());
        Assert.assertEquals("employee_no", userDefines.get(0).code());
        Assert.assertNull(userDefines.get(0).options());
        Assert.assertEquals("title", userDefines.get(1).code());
        Assert.assertEquals(Collections.singletonList(new DictOption("HIGH", "高级")), userDefines.get(1).options());

        Assert.assertTrue(fixture.service.list("UNKNOWN").isEmpty());

        PageReq pageReq = new PageReq();
        pageReq.setPage(1);
        pageReq.setSize(10);
        PageResult<DictDefineResp> page = fixture.service.page(pageReq, "DEPT");
        Assert.assertEquals(1, page.getData().size());
        Assert.assertEquals("cost_center", page.getData().get(0).code());
        Assert.assertEquals(1, page.getTotal().intValue());
    }

    @Test
    public void addPersistsDisplayMaskConfigForUserTextAndNumber() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true,
                new DictMaskConfig(" phone ", null, null), null, null)));
        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "bonus", "奖金", "NUMBER", null, "100000", null, false, true,
                new DictMaskConfig("CUSTOM", 2, 1), null, null)));

        SysDictDefine phone = fixture.defines.get(0);
        Assert.assertEquals(Boolean.TRUE, phone.getDisplayEncrypted());
        Assert.assertEquals(Boolean.FALSE, phone.getStorageEncrypted());
        Assert.assertTrue(phone.getMaskConfig().contains("PHONE"));
        Assert.assertNull("展示加密不影响默认值明文存储", phone.getDefaultValue());

        SysDictDefine bonus = fixture.defines.get(1);
        Assert.assertEquals(Boolean.TRUE, bonus.getDisplayEncrypted());
        Assert.assertTrue(bonus.getMaskConfig().contains("CUSTOM"));

        DictDefineResp phoneResp = fixture.service.list("USER").get(0);
        Assert.assertEquals(Boolean.FALSE, phoneResp.storageEncrypted());
        Assert.assertEquals(Boolean.TRUE, phoneResp.displayEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null), phoneResp.maskConfig());

        DictDefineResp bonusResp = fixture.service.list("USER").get(1);
        Assert.assertEquals(new DictMaskConfig("CUSTOM", 2, 1), bonusResp.maskConfig());
        Assert.assertEquals("CUSTOM", bonusResp.maskConfig().type());
    }

    @Test
    public void addRejectsDisplayEncryptionOnNonUserOrUnsupportedValueTypes() {
        Fixture fixture = new Fixture();
        DictMaskConfig phone = new DictMaskConfig("PHONE", null, null);

        assertBizException("不支持的展示加密类型", () -> fixture.service.add(new DictDefineAddReq(
                "DEPT", "phone", "部门电话", "TEXT", 20, null, null, false, true, phone, null, null)));
        assertBizException("不支持的展示加密类型", () -> fixture.service.add(new DictDefineAddReq(
                "ROLE", "phone", "角色电话", "TEXT", 20, null, null, false, true, phone, null, null)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "level", "职级", "LIST", null, null,
                Collections.singletonList(new DictOption("HIGH", "高级")), false, true, phone, null, null)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "enabled", "启用", "BOOLEAN", null, null, null, false, true, phone, null, null)));

        Assert.assertTrue(fixture.defines.isEmpty());
    }

    @Test
    public void addRejectsDisplayEncryptionWithoutValidMaskConfig() {
        Fixture fixture = new Fixture();

        assertBizException("展示加密必须配置脱敏规则", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true, null, null, null)));
        assertBizException("不支持的脱敏规则类型", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true,
                new DictMaskConfig("BANK_CARD", null, null), null, null)));
        assertBizException("非负prefix与suffix", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true,
                new DictMaskConfig("CUSTOM", 0, 0), null, null)));
        assertBizException("不支持prefix或suffix", () -> fixture.service.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true,
                new DictMaskConfig("PHONE", 1, 1), null, null)));

        Assert.assertTrue(fixture.defines.isEmpty());
    }

    @Test
    public void updateAllowsTogglingDisplayEncryptionAndClearsMaskWhenDisabled() {
        SysDictDefine existing = textDefine(1L, "USER", "phone", "手机号", 20);
        Fixture fixture = new Fixture(existing);

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, null, true, new DictMaskConfig("phone", null, null), null)));
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals(Boolean.TRUE, saved.getDisplayEncrypted());
        Assert.assertEquals(Boolean.FALSE, saved.getStorageEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null),
                fixture.service.list("USER").get(0).maskConfig());

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                1L, "新名称", null, null, null, null, null, null, null)));
        Assert.assertEquals("未提交展示加密字段时保持不变", Boolean.TRUE, saved.getDisplayEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null),
                fixture.service.list("USER").get(0).maskConfig());

        assertBizException("不支持的脱敏规则类型", () -> fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, null, true, new DictMaskConfig("UNKNOWN", null, null), null)));
        Assert.assertEquals("校验失败不改原定义", Boolean.TRUE, saved.getDisplayEncrypted());
        Assert.assertTrue(saved.getMaskConfig().contains("PHONE"));

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, null, false, null, null)));
        Assert.assertEquals(Boolean.FALSE, saved.getDisplayEncrypted());
        Assert.assertNull(saved.getMaskConfig());
        Assert.assertNull(fixture.service.list("USER").get(0).maskConfig());
        Assert.assertEquals("关闭展示加密不改落库加密", Boolean.FALSE, saved.getStorageEncrypted());

        assertBizException("展示加密必须配置脱敏规则", () -> fixture.service.update(
                new DictDefineUpdateReq(1L, null, null, null, null, null, true, null, null)));
        Assert.assertEquals("缺少规则配置校验失败不改原定义", Boolean.FALSE, saved.getDisplayEncrypted());
    }

    @Test
    public void updateRejectsDisplayEncryptionForNonUserOrUnsupportedType() {
        SysDictDefine dept = textDefine(1L, "DEPT", "phone", "部门电话", 20);
        SysDictDefine list = new SysDictDefine().setId(2L).setType("USER").setCode("level").setName("职级")
                .setValueType("LIST")
                .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"}]")
                .setStorageEncrypted(false).setDisplayEncrypted(false);
        Fixture fixture = new Fixture(dept, list);

        assertBizException("不支持的展示加密类型", () -> fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, null, true,
                new DictMaskConfig("PHONE", null, null), null)));
        assertBizException("仅TEXT与NUMBER类型支持展示加密", () -> fixture.service.update(
                new DictDefineUpdateReq(2L, null, null, null, null, null, true,
                        new DictMaskConfig("PHONE", null, null), null)));
        Assert.assertEquals(Boolean.FALSE, fixture.defines.get(0).getDisplayEncrypted());
        Assert.assertEquals(Boolean.FALSE, fixture.defines.get(1).getDisplayEncrypted());
    }

    @Test
    public void displayAndStorageEncryptionAreIndependent() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "both", "叠加", "TEXT", 20, null, null, true, true,
                new DictMaskConfig("PHONE", null, null), "13800138000", null)));
        SysDictDefine both = fixture.defines.get(0);
        Assert.assertEquals(Boolean.TRUE, both.getStorageEncrypted());
        Assert.assertEquals(Boolean.TRUE, both.getDisplayEncrypted());
        Assert.assertEquals(encrypted("13800138000"), both.getDefaultValue());
        DictDefineResp resp = fixture.service.list("USER").get(0);
        Assert.assertEquals("默认值仍返回可读明文", "13800138000", resp.defaultValue());
        Assert.assertEquals(Boolean.TRUE, resp.storageEncrypted());
        Assert.assertEquals(Boolean.TRUE, resp.displayEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null), resp.maskConfig());
    }

    private static String encrypted(String plaintext) {
        return "enc:" + Base64.getEncoder().encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));
    }
}
