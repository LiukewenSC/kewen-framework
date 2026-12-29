package com.cu.framework.auth.rbac;

import com.cu.framework.auth.rbac.model.req.DeptAddReq;
import com.cu.framework.auth.rbac.model.req.DeptUpdateReq;
import com.cu.framework.auth.rbac.model.req.MenuApiSaveReq;
import com.cu.framework.auth.rbac.model.req.RoleAddReq;
import com.cu.framework.auth.rbac.model.req.RoleUpdateReq;
import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.req.UserUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DeptBasicResp;
import com.cu.framework.auth.rbac.model.resp.DeptResp;
import com.cu.framework.auth.rbac.model.resp.MenuApiAndAuthResp;
import com.cu.framework.auth.rbac.model.resp.MenuApiResp;
import com.cu.framework.auth.rbac.model.resp.MenuRouteResp;
import com.cu.framework.auth.rbac.model.resp.RoleBasicResp;
import com.cu.framework.auth.rbac.model.resp.RoleResp;
import com.cu.framework.auth.rbac.model.resp.UserBasicResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.auth.rbac.mp.entity.SysMenuApi;
import com.cu.framework.auth.rbac.mp.entity.SysMenuRoute;
import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import org.junit.Assert;
import org.junit.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

/**
 * 接口响应模型兼容性测试：字段集合与改造前的实体响应保持一致
 *
 * @author kewen
 * @since 2026-12-26
 */
public class ApiJsonContractTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    public void responseModelsAreNotEntitySubclasses() {
        Assert.assertFalse(SysUser.class.isAssignableFrom(UserBasicResp.class));
        Assert.assertFalse(SysUser.class.isAssignableFrom(UserResp.class));
        Assert.assertFalse(SysDept.class.isAssignableFrom(DeptBasicResp.class));
        Assert.assertFalse(SysDept.class.isAssignableFrom(DeptResp.class));
        Assert.assertFalse(SysRole.class.isAssignableFrom(RoleBasicResp.class));
        Assert.assertFalse(SysRole.class.isAssignableFrom(RoleResp.class));
        Assert.assertFalse(SysMenuApi.class.isAssignableFrom(MenuApiAndAuthResp.class));
        Assert.assertFalse(SysMenuApi.class.isAssignableFrom(MenuApiResp.class));
        Assert.assertFalse(SysMenuRoute.class.isAssignableFrom(MenuRouteResp.class));
        Assert.assertFalse(SysUser.class.isAssignableFrom(UserAddReq.class));
        Assert.assertFalse(SysMenuApi.class.isAssignableFrom(MenuApiSaveReq.class));
    }

    @Test
    public void pureResponseModelsAreRecords() {
        Assert.assertTrue(UserBasicResp.class.isRecord());
        Assert.assertTrue(UserResp.class.isRecord());
        Assert.assertTrue(DeptBasicResp.class.isRecord());
        Assert.assertTrue(DeptResp.class.isRecord());
        Assert.assertTrue(RoleBasicResp.class.isRecord());
        Assert.assertTrue(RoleResp.class.isRecord());
        Assert.assertTrue(UserAddReq.class.isRecord());
        Assert.assertTrue(MenuApiSaveReq.class.isRecord());
    }

    @Test
    public void userListResponseFieldsMatchOriginalEntityResponse() throws Exception {
        Assert.assertEquals(fieldNames(new SysUser()), recordFields(UserBasicResp.class));
    }

    @Test
    public void deptAndRoleListResponseFieldsMatchOriginalEntityResponse() throws Exception {
        Assert.assertEquals(fieldNames(new SysDept()), recordFields(DeptBasicResp.class));
        Assert.assertEquals(fieldNames(new SysRole()), recordFields(RoleBasicResp.class));
        Assert.assertFalse("轻量用户列表响应不得包含 dicts", recordFields(UserBasicResp.class).contains("dicts"));
        Assert.assertFalse("轻量部门列表响应不得包含 dicts", recordFields(DeptBasicResp.class).contains("dicts"));
        Assert.assertFalse("轻量角色列表响应不得包含 dicts", recordFields(RoleBasicResp.class).contains("dicts"));
    }

    @Test
    public void detailResponseFieldsKeepOriginalNestedSummaryShape() throws Exception {
        Set<String> userFields = recordFields(UserResp.class);
        Set<String> expectedUserFields = new TreeSet<>(fieldNames(new SysUser()));
        expectedUserFields.addAll(Arrays.asList("depts", "roles", "dicts"));
        Assert.assertEquals(expectedUserFields, userFields);

        Set<String> deptFields = recordFields(DeptResp.class);
        Set<String> expectedDeptFields = new TreeSet<>(fieldNames(new SysDept()));
        expectedDeptFields.addAll(Arrays.asList("userCount", "dicts"));
        Assert.assertEquals(expectedDeptFields, deptFields);

        Set<String> roleFields = recordFields(RoleResp.class);
        Set<String> expectedRoleFields = new TreeSet<>(fieldNames(new SysRole()));
        expectedRoleFields.addAll(Arrays.asList("userCount", "dicts"));
        Assert.assertEquals(expectedRoleFields, roleFields);
    }

    @Test
    public void menuResponseKeepsIdAsStringAndTreeFields() throws Exception {
        MenuApiAndAuthResp resp = new MenuApiAndAuthResp();
        resp.setId(1234567890123456789L);
        resp.setChildren(Arrays.asList(new MenuApiAndAuthResp()));
        String json = mapper.writeValueAsString(resp);
        JsonNode node = mapper.readTree(json);

        Assert.assertTrue(node.get("id").isString());
        Assert.assertEquals("1234567890123456789", node.get("id").asString());
        Assert.assertTrue(node.has("children"));
        Assert.assertTrue(node.has("authObject"));

        Set<String> apiFields = fieldNames(new MenuApiAndAuthResp());
        Set<String> expectedApiFields = new TreeSet<>(fieldNames(new SysMenuApi()));
        expectedApiFields.addAll(Arrays.asList("children", "authObject"));
        Assert.assertEquals(expectedApiFields, apiFields);

        Set<String> routeFields = fieldNames(new MenuRouteResp());
        Set<String> expectedRouteFields = new TreeSet<>(fieldNames(new SysMenuRoute()));
        expectedRouteFields.add("children");
        Assert.assertEquals(expectedRouteFields, routeFields);
    }

    @Test
    public void requestModelsDeclareOnlyContractFields() {
        Set<String> userFields = fields(UserAddReq.class);
        Assert.assertTrue(userFields.containsAll(Arrays.asList("name", "username", "primaryDeptId", "extraDeptIds", "dicts")));
        Assert.assertFalse(userFields.contains("createTime"));
        Assert.assertFalse(userFields.contains("updateTime"));

        Set<String> updateFields = fields(UserUpdateReq.class);
        Assert.assertTrue(updateFields.containsAll(Arrays.asList("id", "dicts")));
        Assert.assertFalse(updateFields.contains("createTime"));

        Set<String> deptAddFields = fields(DeptAddReq.class);
        Assert.assertTrue(deptAddFields.containsAll(Arrays.asList("name", "parentId", "dicts")));
        Assert.assertTrue(fields(DeptUpdateReq.class).contains("id"));
        Assert.assertTrue(fields(DeptUpdateReq.class).contains("dicts"));
        Assert.assertTrue(fields(RoleAddReq.class).containsAll(Arrays.asList("name", "dicts")));
        Assert.assertTrue(fields(RoleUpdateReq.class).contains("id"));
        Assert.assertTrue(fields(RoleUpdateReq.class).contains("dicts"));
        Assert.assertFalse(fields(MenuApiSaveReq.class).contains("deleted"));
    }

    private Set<String> fieldNames(Object value) throws Exception {
        return fieldNames(mapper.readTree(mapper.writeValueAsString(value)));
    }

    private Set<String> recordFields(Class<?> recordType) {
        Set<String> fields = new TreeSet<>();
        for (java.lang.reflect.RecordComponent component : recordType.getRecordComponents()) {
            fields.add(component.getName());
        }
        return fields;
    }

    private Set<String> fieldNames(JsonNode node) {
        Set<String> fields = new TreeSet<>();
        fields.addAll(node.propertyNames());
        return fields;
    }

    private Set<String> fields(Class<?> type) {
        Set<String> fields = new TreeSet<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            for (java.lang.reflect.Field field : current.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        && !field.isSynthetic()) {
                    fields.add(field.getName());
                }
            }
            current = current.getSuperclass();
        }
        return fields;
    }
}
