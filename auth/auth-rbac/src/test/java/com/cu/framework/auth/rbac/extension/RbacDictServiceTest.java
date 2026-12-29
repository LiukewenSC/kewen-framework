package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.req.DictDefineAddReq;
import com.cu.framework.auth.rbac.model.req.DictDefineUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DictDefineResp;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.auth.rbac.mp.entity.SysDictValue;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 字典定义管理服务测试：新增校验、唯一约束、定义不可变、删除级联清值与列表/分页过滤
 *
 * @author kewen
 * @since 2026-12-29
 */
public class RbacDictServiceTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    private static final class Fixture {
        final List<SysDictDefine> defines = new ArrayList<>();
        final List<SysDictValue> values = new ArrayList<>();
        final RbacDictService service;

        Fixture(SysDictDefine... initialDefines) {
            defines.addAll(Arrays.asList(initialDefines));
            DefaultDictValueStrategy defaultStrategy =
                    new DefaultDictValueStrategy(DictTestSupport.valueService(values));
            DictValueService dictValueService = new DictValueService(
                    DictTestSupport.defineService(defines), defaultStrategy,
                    java.util.Collections.singletonList(defaultStrategy));
            service = new RbacDictService(DictTestSupport.defineService(defines), dictValueService);
        }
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
    public void addPersistsDefinitionWithTextDefaultAndTrimsCode() {
        Fixture fixture = new Fixture();

        boolean added = fixture.service.add(new DictDefineAddReq(" USER ", " employee_no ", "工号", null, "备注"));

        Assert.assertTrue(added);
        Assert.assertEquals(1, fixture.defines.size());
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertNotNull(saved.getId());
        Assert.assertEquals("USER", saved.getType());
        Assert.assertEquals("employee_no", saved.getCode());
        Assert.assertEquals("工号", saved.getName());
        Assert.assertEquals("TEXT", saved.getValueType());
        Assert.assertEquals("备注", saved.getRemark());
    }

    @Test
    public void addRejectsDuplicateTypeAndCodeButAllowsSameCodeForOtherType() {
        Fixture fixture = new Fixture(
                new SysDictDefine().setId(1L).setType("USER").setCode("employee_no").setName("工号").setValueType("TEXT"));

        assertBizException("字典编码已存在",
                () -> fixture.service.add(new DictDefineAddReq("USER", "employee_no", "另一个工号", "TEXT", null)));
        Assert.assertEquals(1, fixture.defines.size());

        Assert.assertTrue(fixture.service.add(new DictDefineAddReq("DEPT", "employee_no", "部门工号", "TEXT", null)));
        Assert.assertEquals(2, fixture.defines.size());
    }

    @Test
    public void addRejectsUnsupportedValueTypeAndUnsupportedTargetType() {
        Fixture fixture = new Fixture();

        assertBizException("值类型仅支持TEXT",
                () -> fixture.service.add(new DictDefineAddReq("USER", "employee_no", "工号", "NUMBER", null)));
        assertBizException("不支持的字典类型",
                () -> fixture.service.add(new DictDefineAddReq("PROJECT", "x", "X", "TEXT", null)));
        assertBizException("字典名称不能为空",
                () -> fixture.service.add(new DictDefineAddReq("USER", "x", "  ", "TEXT", null)));
        assertBizException("字典定义信息不能为空", () -> fixture.service.add(null));

        Assert.assertTrue(fixture.defines.isEmpty());
    }

    @Test
    public void updateOnlyChangesNameAndRemarkWhileTypeAndCodeStayImmutable() throws Exception {
        Fixture fixture = new Fixture(
                new SysDictDefine().setId(1L).setType("USER").setCode("employee_no")
                        .setName("旧名称").setValueType("TEXT").setRemark("旧备注"));

        boolean updated = fixture.service.update(new DictDefineUpdateReq(1L, " 新名称 ", "新备注"));

        Assert.assertTrue(updated);
        SysDictDefine saved = fixture.defines.get(0);
        Assert.assertEquals("新名称", saved.getName());
        Assert.assertEquals("新备注", saved.getRemark());
        Assert.assertEquals("type 与 code 建档后不可改", "USER", saved.getType());
        Assert.assertEquals("type 与 code 建档后不可改", "employee_no", saved.getCode());

        Set<String> components = new HashSet<>();
        for (RecordComponent component : DictDefineUpdateReq.class.getRecordComponents()) {
            components.add(component.getName());
        }
        Assert.assertEquals("更新模型只允许提交 id/name/remark",
                new HashSet<>(Arrays.asList("id", "name", "remark")), components);
        assertBizException("字典定义不存在",
                () -> fixture.service.update(new DictDefineUpdateReq(404L, "x", null)));
    }

    @Test
    public void deleteCascadesValuesAndLeavesOtherDefinitionsUntouched() {
        SysDictDefine userDefine = new SysDictDefine()
                .setId(1L).setType("USER").setCode("employee_no").setName("工号").setValueType("TEXT");
        SysDictDefine deptDefine = new SysDictDefine()
                .setId(2L).setType("DEPT").setCode("cost_center").setName("成本中心").setValueType("TEXT");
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
    public void listAndPageFilterByTypeInIdOrder() {
        Fixture fixture = new Fixture(
                new SysDictDefine().setId(3L).setType("DEPT").setCode("cost_center").setName("成本中心").setValueType("TEXT"),
                new SysDictDefine().setId(1L).setType("USER").setCode("employee_no").setName("工号").setValueType("TEXT"),
                new SysDictDefine().setId(4L).setType("ROLE").setCode("level").setName("级别").setValueType("TEXT"),
                new SysDictDefine().setId(2L).setType("USER").setCode("title").setName("职级").setValueType("TEXT"));

        List<DictDefineResp> all = fixture.service.list(null);
        Assert.assertEquals(4, all.size());
        Assert.assertEquals(Long.valueOf(1L), all.get(0).id());

        List<DictDefineResp> userDefines = fixture.service.list("USER");
        Assert.assertEquals(2, userDefines.size());
        Assert.assertEquals("employee_no", userDefines.get(0).code());
        Assert.assertEquals("title", userDefines.get(1).code());

        Assert.assertTrue(fixture.service.list("UNKNOWN").isEmpty());

        PageReq pageReq = new PageReq();
        pageReq.setPage(1);
        pageReq.setSize(10);
        PageResult<DictDefineResp> page = fixture.service.page(pageReq, "DEPT");
        Assert.assertEquals(1, page.getData().size());
        Assert.assertEquals("cost_center", page.getData().get(0).code());
        Assert.assertEquals(1, page.getTotal().intValue());
    }
}
