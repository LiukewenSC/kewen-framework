package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.model.req.DictDefineAddReq;
import com.cu.framework.auth.rbac.model.req.DictDefineUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DictDefineResp;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.entity.SysDictValue;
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
public class RbacDictServiceTest {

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
        final RbacDictService service;

        Fixture(SysDictDefine... initialDefines) {
            defines.addAll(Arrays.asList(initialDefines));
            DefaultDictValueStrategy defaultStrategy =
                    new DefaultDictValueStrategy(DictTestSupport.valueService(values));
            DictValueService dictValueService = new DictValueService(
                    DictTestSupport.defineService(defines), defaultStrategy,
                    Collections.singletonList(defaultStrategy), textCipher);
            service = new RbacDictService(
                    DictTestSupport.defineService(defines), dictValueService, textCipher);
        }
    }

    private static SysDictDefine textDefine(long id, String type, String code, String name, int maxLength) {
        return new SysDictDefine().setId(id).setType(type).setCode(code).setName(name)
                .setValueType("TEXT").setMaxLength(maxLength).setEncrypted(false);
    }

    private static DictDefineAddReq textAdd(String type, String code, String name, Integer maxLength,
                                            String defaultValue, String remark) {
        return new DictDefineAddReq(type, code, name, "TEXT", maxLength, null, null, false, defaultValue, remark);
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
                new DictDefineAddReq(" USER ", " employee_no ", "工号", null, 64, null, null, null, " A001 ", "备注"));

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
        Assert.assertEquals(Boolean.FALSE, saved.getEncrypted());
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
                false, "LOW", null)));
        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "age", "年龄", "NUMBER", null, "0100.50", null, false, "0010.50", null)));
        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "enabled", "启用", "BOOLEAN", 10, "100", Arrays.asList(
                        new DictOption("x", "X")), false, "true", null)));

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
    public void addRejectsInvalidDefinitionsWithoutPersisting() {
        Fixture fixture = new Fixture();

        assertBizException("不支持的字典类型",
                () -> fixture.service.add(textAdd("PROJECT", "x", "X", 10, null, null)));
        assertBizException("不支持的值类型: DATE",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "DATE", 10, null, null,
                        false, null, null)));
        assertBizException("TEXT最大长度必须为正整数",
                () -> fixture.service.add(textAdd("USER", "x", "X", null, null, null)));
        assertBizException("TEXT最大长度必须为正整数",
                () -> fixture.service.add(textAdd("USER", "x", "X", 0, null, null)));
        assertBizException("最大值为合法十进制数",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "NUMBER", null, "1e3",
                        null, false, null, null)));
        assertBizException("列表选项不能为空",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Collections.emptyList(), false, null, null)));
        assertBizException("列表选项值不能重复: A",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Arrays.asList(new DictOption("A", "甲"), new DictOption("A", "乙")),
                        false, null, null)));
        assertBizException("文本长度不能超过10",
                () -> fixture.service.add(textAdd("USER", "x", "X", 10, "01234567890", null)));
        assertBizException("值不在可选列表中",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "LIST", null, null,
                        Collections.singletonList(new DictOption("A", "甲")), false, "B", null)));
        assertBizException("数字不能超过最大值10",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "NUMBER", null, "10",
                        null, false, "10.1", null)));
        assertBizException("布尔值仅支持true或false",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "X", "BOOLEAN", null, null,
                        null, false, "TRUE", null)));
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
                .setName("旧名称").setValueType("TEXT").setMaxLength(100).setEncrypted(true)
                .setDefaultValue(encrypted("旧默认")).setRemark("旧备注");
        Fixture fixture = new Fixture(existing);

        boolean updated = fixture.service.update(new DictDefineUpdateReq(
                1L, " 新名称 ", "新备注", 200, null, null, "新默认"));

        Assert.assertTrue(updated);
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals("新名称", saved.getName());
        Assert.assertEquals("新备注", saved.getRemark());
        Assert.assertEquals(Integer.valueOf(200), saved.getMaxLength());
        Assert.assertNull(saved.getMaxValue());
        Assert.assertNull(saved.getListOptions());
        Assert.assertEquals("type 与 code 建档后不可改", "USER", saved.getType());
        Assert.assertEquals("type 与 code 建档后不可改", "employee_no", saved.getCode());
        Assert.assertEquals("encrypted 建档后不可改", Boolean.TRUE, saved.getEncrypted());
        Assert.assertNotEquals("新默认", saved.getDefaultValue());
        Assert.assertEquals(encrypted("新默认"), saved.getDefaultValue());
        Assert.assertEquals("新默认", fixture.service.list("USER").get(0).defaultValue());

        Set<String> components = new HashSet<>();
        for (RecordComponent component : DictDefineUpdateReq.class.getRecordComponents()) {
            components.add(component.getName());
        }
        Assert.assertEquals("更新模型不允许提交 type/code/encrypted",
                new HashSet<>(Arrays.asList("id", "name", "remark", "maxLength", "maxValue", "options",
                        "defaultValue")), components);
        assertBizException("字典定义不存在",
                () -> fixture.service.update(new DictDefineUpdateReq(404L, "x", null, null, null, null, null)));
        assertBizException("字典定义ID为空",
                () -> fixture.service.update(new DictDefineUpdateReq(null, "x", null, null, null, null, null)));
    }

    @Test
    public void updateValidatesDefaultAgainstNewConfigAndAllowsClearing() {
        SysDictDefine listDefine = new SysDictDefine().setId(1L).setType("USER").setCode("level")
                .setName("职级").setValueType("LIST")
                .setListOptions("[{\"value\":\"HIGH\",\"label\":\"高级\"},{\"value\":\"LOW\",\"label\":\"低级\"}]")
                .setDefaultValue("LOW").setEncrypted(false);
        Fixture fixture = new Fixture(listDefine);

        assertBizException("值不在可选列表中", () -> fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, Collections.singletonList(new DictOption("HIGH", "高级")), null)));
        Assert.assertEquals("失败后原定义不变", "LOW", fixture.defines.get(0).getDefaultValue());
        Assert.assertTrue(fixture.defines.get(0).getListOptions().contains("LOW"));

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                1L, null, null, null, null, Collections.singletonList(new DictOption("HIGH", "高级")), "HIGH")));
        Assert.assertEquals("HIGH", fixture.defines.get(0).getDefaultValue());
        Assert.assertEquals("[{\"value\":\"HIGH\",\"label\":\"高级\"}]", fixture.defines.get(0).getListOptions());

    }

    @Test
    public void updateTextLimitValidatesDefaultAndAllowsClearing() {
        SysDictDefine textDefine = new SysDictDefine().setId(2L).setType("USER").setCode("note")
                .setName("备注").setValueType("TEXT").setMaxLength(10)
                .setDefaultValue("0123456789").setEncrypted(false);
        Fixture fixture = new Fixture(textDefine);

        assertBizException("文本长度不能超过5", () -> fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, 5, null, null, "0123456")));
        Assert.assertEquals("失败后原定义不变", Integer.valueOf(10), fixture.defines.get(0).getMaxLength());
        Assert.assertEquals("0123456789", fixture.defines.get(0).getDefaultValue());

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, 5, null, null, "01234")));
        Assert.assertEquals(Integer.valueOf(5), fixture.defines.get(0).getMaxLength());
        Assert.assertEquals("01234", fixture.defines.get(0).getDefaultValue());

        Assert.assertTrue(fixture.service.update(new DictDefineUpdateReq(
                2L, null, null, null, null, null, "")));
        Assert.assertNull(fixture.defines.get(0).getDefaultValue());
        Assert.assertNull(fixture.service.list("USER").get(0).defaultValue());
    }

    @Test
    public void encryptedDefaultIsStoredAsCiphertextAndReturnedAsPlaintext() {
        Fixture fixture = new Fixture();

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq(
                "USER", "secret", "敏感信息", "TEXT", 64, null, null, true, "秘密值", null)));
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals(Boolean.TRUE, saved.getEncrypted());
        Assert.assertNotEquals("秘密值", saved.getDefaultValue());
        Assert.assertTrue(saved.getDefaultValue().startsWith("enc:"));
        Assert.assertEquals(1, fixture.textCipher.encryptCount);

        DictDefineResp resp = fixture.service.list("USER").get(0);
        Assert.assertEquals("秘密值", resp.defaultValue());
        Assert.assertEquals(Boolean.TRUE, resp.encrypted());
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
                .setEncrypted(false);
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

    private static String encrypted(String plaintext) {
        return "enc:" + Base64.getEncoder().encodeToString(plaintext.getBytes(StandardCharsets.UTF_8));
    }
}
