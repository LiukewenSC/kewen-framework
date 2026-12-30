package com.cu.framework.auth.rbac.extension;

import com.cu.framework.dict.service.impl.DictDefineServiceImpl;
import com.cu.framework.dict.service.impl.DictValueServiceImpl;

import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.service.DictDefineService;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.req.DeptAddReq;
import com.cu.framework.auth.rbac.model.req.DeptUpdateReq;
import com.cu.framework.auth.rbac.model.req.RoleAddReq;
import com.cu.framework.auth.rbac.model.req.RoleUpdateReq;
import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.req.UserUpdateReq;
import com.cu.framework.auth.rbac.model.resp.DeptResp;
import com.cu.framework.dict.model.resp.DictDefineResp;
import com.cu.framework.auth.rbac.model.resp.RoleResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.auth.rbac.mp.entity.SysUserDept;
import com.cu.framework.auth.rbac.mp.entity.SysUserRole;
import com.cu.framework.auth.rbac.mp.service.SysDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysRoleMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserCredentialMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserRoleMpService;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.utils.JsonUtil;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 组织机构服务接入数据字典测试：新增/修改写值、删除清值与详情批量装配
 *
 * @author kewen
 * @since 2026-12-29
 */
public class RbacOrganizationDictionaryTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    private static final class RecordingDictValueService extends DictValueServiceImpl {
        final List<String> replaceCalls = new ArrayList<>();
        final List<String> deleteCalls = new ArrayList<>();
        final List<String> mapCalls = new ArrayList<>();
        final Map<Long, Map<String, String>> detailValues = new HashMap<>();
        String lastReplaceType;
        Long lastReplaceTarget;
        Map<String, String> lastReplaceDicts;
        boolean lastReplaceProtected;
        String lastDeleteType;
        Long lastDeleteTarget;

        RecordingDictValueService() {
            super(null, null, null, null, null);
        }

        @Override
        public void replaceValues(String type, Long targetId, Map<String, String> dicts) {
            recordReplace(type, targetId, dicts, false);
        }

        @Override
        public void replaceValuesOnUpdate(String type, Long targetId, Map<String, String> dicts) {
            recordReplace(type, targetId, dicts, true);
        }

        private void recordReplace(String type, Long targetId, Map<String, String> dicts, boolean protect) {
            replaceCalls.add(type + ":" + targetId);
            lastReplaceType = type;
            lastReplaceTarget = targetId;
            lastReplaceDicts = dicts;
            lastReplaceProtected = protect;
        }

        @Override
        public void deleteByTarget(String type, Long targetId) {
            deleteCalls.add(type + ":" + targetId);
            lastDeleteType = type;
            lastDeleteTarget = targetId;
        }

        @Override
        public Map<Long, Map<String, String>> mapValuesByTargets(String type, Collection<Long> targetIds) {
            mapCalls.add(type + ":" + targetIds);
            Map<Long, Map<String, String>> result = new HashMap<>();
            for (Long targetId : targetIds) {
                if (detailValues.containsKey(targetId)) {
                    result.put(targetId, detailValues.get(targetId));
                }
            }
            return result;
        }
    }

    private static SysUserMpService userService(Consumer<SysUser> onSave, boolean updateResult,
                                                boolean removeResult, List<SysUser> listed) {
        return DictTestSupport.proxy(SysUserMpService.class, (name, args) -> switch (name) {
            case "save" -> {
                if (onSave != null) {
                    onSave.accept((SysUser) args[0]);
                }
                yield true;
            }
            case "updateById" -> updateResult;
            case "removeById" -> removeResult;
            case "list" -> listed == null ? Collections.emptyList() : listed;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysDeptMpService deptService(List<SysDept> listed, SysDept byId,
                                                Consumer<SysDept> onSave, boolean updateResult,
                                                boolean removeResult, long countResult) {
        return DictTestSupport.proxy(SysDeptMpService.class, (name, args) -> switch (name) {
            case "list" -> listed == null ? Collections.emptyList() : listed;
            case "getById" -> byId;
            case "count" -> countResult;
            case "save" -> {
                if (onSave != null) {
                    onSave.accept((SysDept) args[0]);
                }
                yield true;
            }
            case "updateById" -> updateResult;
            case "removeById" -> removeResult;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysRoleMpService roleService(List<SysRole> listed, SysRole byId,
                                                Consumer<SysRole> onSave, boolean updateResult,
                                                boolean removeResult) {
        return DictTestSupport.proxy(SysRoleMpService.class, (name, args) -> switch (name) {
            case "list" -> listed == null ? Collections.emptyList() : listed;
            case "getById" -> byId;
            case "save" -> {
                if (onSave != null) {
                    onSave.accept((SysRole) args[0]);
                }
                yield true;
            }
            case "updateById" -> updateResult;
            case "removeById" -> removeResult;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysUserDeptMpService userDeptService(List<SysUserDept> listed, long countResult) {
        return DictTestSupport.proxy(SysUserDeptMpService.class, (name, args) -> switch (name) {
            case "list" -> listed == null ? Collections.emptyList() : listed;
            case "count" -> countResult;
            case "remove" -> true;
            case "saveBatch" -> true;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysUserRoleMpService userRoleService(List<SysUserRole> listed) {
        return DictTestSupport.proxy(SysUserRoleMpService.class, (name, args) -> switch (name) {
            case "list" -> listed == null ? Collections.emptyList() : listed;
            case "remove" -> true;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static SysUserCredentialMpService credentialService() {
        return DictTestSupport.proxy(SysUserCredentialMpService.class, (name, args) -> switch (name) {
            case "remove" -> true;
            default -> throw new UnsupportedOperationException(name);
        });
    }

    private static RbacOrganizationService organizationService(SysUserMpService userService,
                                                               SysRoleMpService roleService,
                                                               SysDeptMpService deptService,
                                                               SysUserDeptMpService userDeptService,
                                                               SysUserRoleMpService userRoleService,
                                                               DictValueService dictValueService) {
        return new RbacOrganizationService(userService, roleService, deptService, userDeptService,
                userRoleService, credentialService(), null, dictValueService);
    }

    private static void assertBizException(String part, Runnable action) {
        try {
            action.run();
            Assert.fail("预期抛出 BizException");
        } catch (BizException ex) {
            Assert.assertTrue("异常信息应包含: " + part + "，实际: " + ex.getMessage(),
                    ex.getMessage() != null && ex.getMessage().contains(part));
        }
    }

    @Test
    public void addUserWithDeptsReplacesUserDictsWithNewUserId() {
        RecordingDictValueService dict = new RecordingDictValueService();
        SysDept primaryDept = new SysDept().setId(2L).setName("研发部").setParentId(0L);
        SysUserMpService userService = userService(user -> user.setId(100L), true, true, null);
        SysDeptMpService deptService = deptService(Collections.singletonList(primaryDept), null, null, true, true, 0L);
        SysUserDeptMpService userDeptService = userDeptService(null, 0L);
        RbacOrganizationService service = organizationService(
                userService, null, deptService, userDeptService, null, dict);
        Map<String, String> dicts = Collections.singletonMap("employee_no", "A001");

        boolean saved = service.addUserWithDepts(new UserAddReq(
                "张三", "zhangsan", "zhangsan", null, null, null, 1, 2L, null, dicts));

        Assert.assertTrue(saved);
        Assert.assertEquals(Collections.singletonList("USER:100"), dict.replaceCalls);
        Assert.assertEquals(dicts, dict.lastReplaceDicts);
        Assert.assertFalse("新增路径不启用脱敏回写保护", dict.lastReplaceProtected);
    }

    @Test
    public void updateUserPassesDictsForReplaceAndNullLeavesToServiceNoOp() {
        RecordingDictValueService dict = new RecordingDictValueService();
        SysUserMpService userService = userService(null, true, true, null);
        RbacOrganizationService service = organizationService(userService, null, null, null, null, dict);
        Map<String, String> dicts = Collections.singletonMap("employee_no", "A002");

        Assert.assertTrue(service.updateUser(new UserUpdateReq(
                100L, "张三", null, null, null, null, null, 1, dicts)));
        Assert.assertEquals(Collections.singletonList("USER:100"), dict.replaceCalls);
        Assert.assertEquals("USER", dict.lastReplaceType);
        Assert.assertEquals(dicts, dict.lastReplaceDicts);
        Assert.assertTrue("用户修改路径启用脱敏回写保护", dict.lastReplaceProtected);

        Assert.assertTrue(service.updateUser(new UserUpdateReq(
                100L, "张三", null, null, null, null, null, 1, null)));
        Assert.assertEquals(2, dict.replaceCalls.size());
        Assert.assertNull("未提供 dicts 时透传 null 由 DictValueService 保持原值", dict.lastReplaceDicts);
        Assert.assertTrue(dict.lastReplaceProtected);
    }

    @Test
    public void updateUserWithoutAffectingRowDoesNotTouchDicts() {
        RecordingDictValueService dict = new RecordingDictValueService();
        SysUserMpService userService = userService(null, false, true, null);
        RbacOrganizationService service = organizationService(userService, null, null, null, null, dict);

        Assert.assertFalse(service.updateUser(new UserUpdateReq(
                404L, "n", null, null, null, null, null, null,
                Collections.singletonMap("employee_no", "X"))));
        Assert.assertTrue(dict.replaceCalls.isEmpty());
    }

    @Test
    public void organizationMethodsDeclareTransactionalRollback() throws Exception {
        for (String method : new String[]{"addUserWithDepts", "updateUser", "addDept", "updateDept",
                "addRole", "updateRole", "deleteUser", "deleteDept", "deleteRole"}) {
            Transactional transactional = null;
            for (java.lang.reflect.Method candidate : RbacOrganizationService.class.getDeclaredMethods()) {
                if (candidate.getName().equals(method)) {
                    transactional = candidate.getAnnotation(Transactional.class);
                    break;
                }
            }
            Assert.assertNotNull(method + " 应声明事务", transactional);
            Assert.assertTrue(method + " 应对 Exception 回滚",
                    Arrays.asList(transactional.rollbackFor()).contains(Exception.class));
        }
    }

    @Test
    public void addUserWithUnknownDictCodeThrowsBizExceptionWithoutWritingDictValues() {
        List<SysDictDefine> defines = new ArrayList<>(Collections.singletonList(
                new SysDictDefine().setId(1L).setType("USER").setCode("employee_no").setName("工号")
                        .setValueType("TEXT").setMaxLength(64)));
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy defaultStrategy = new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        DictValueService realDictService = new DictValueServiceImpl(
                DictTestSupport.defineService(defines), defaultStrategy, Collections.singletonList(defaultStrategy),
                null, DictTestSupport.typeService(DictTestSupport.maskService()));
        SysDept primaryDept = new SysDept().setId(2L).setName("研发部").setParentId(0L);
        RbacOrganizationService service = organizationService(
                userService(user -> user.setId(100L), true, true, null),
                null,
                deptService(Collections.singletonList(primaryDept), null, null, true, true, 0L),
                userDeptService(null, 0L),
                null,
                realDictService);

        assertBizException("不存在或类型不匹配", () -> service.addUserWithDepts(new UserAddReq(
                "张三", "zs", "zhangsan", null, null, null, 1, 2L, null,
                Collections.singletonMap("missing_code", "X"))));
        Assert.assertTrue("校验失败不应写入任何字典值", rows.isEmpty());
    }

    @Test
    public void addAndUpdateDeptReplaceDeptDicts() {
        RecordingDictValueService dict = new RecordingDictValueService();
        SysDept existing = new SysDept().setId(5L).setName("研发部").setParentId(0L);
        SysDeptMpService deptService = deptService(null, existing,
                dept -> dept.setId(5L), true, true, 0L);
        RbacOrganizationService service = organizationService(null, null, deptService, null, null, dict);
        Map<String, String> dicts = Collections.singletonMap("cost_center", "C1");

        Assert.assertTrue(service.addDept(new DeptAddReq("研发部", null, dicts)));
        Assert.assertEquals(Collections.singletonList("DEPT:5"), dict.replaceCalls);
        Assert.assertEquals(DictTypeConstant.DEPT, dict.lastReplaceType);
        Assert.assertEquals(dicts, dict.lastReplaceDicts);

        Map<String, String> updated = Collections.singletonMap("cost_center", "C2");
        Assert.assertTrue(service.updateDept(new DeptUpdateReq(5L, "新研发部", null, updated)));
        Assert.assertEquals(2, dict.replaceCalls.size());
        Assert.assertEquals("DEPT:5", dict.replaceCalls.get(1));
        Assert.assertEquals(updated, dict.lastReplaceDicts);
    }

    @Test
    public void addAndUpdateRoleReplaceRoleDicts() {
        RecordingDictValueService dict = new RecordingDictValueService();
        SysRole role = new SysRole().setId(7L).setName("管理员");
        SysRoleMpService roleService = roleService(null, role, r -> r.setId(7L), true, true);
        RbacOrganizationService service = organizationService(null, roleService, null, null, null, dict);
        Map<String, String> dicts = Collections.singletonMap("level", "L1");

        Assert.assertTrue(service.addRole(new RoleAddReq("管理员", dicts)));
        Assert.assertEquals(Collections.singletonList("ROLE:7"), dict.replaceCalls);
        Assert.assertEquals(DictTypeConstant.ROLE, dict.lastReplaceType);
        Assert.assertEquals(dicts, dict.lastReplaceDicts);

        Map<String, String> updated = Collections.singletonMap("level", "L2");
        Assert.assertTrue(service.updateRole(new RoleUpdateReq(7L, "管理员", updated)));
        Assert.assertEquals(2, dict.replaceCalls.size());
        Assert.assertEquals("ROLE:7", dict.replaceCalls.get(1));
        Assert.assertEquals(updated, dict.lastReplaceDicts);
    }

    @Test
    public void deleteUserAndRoleDeleteCorrespondingDictValues() {
        RecordingDictValueService dict = new RecordingDictValueService();
        RbacOrganizationService service = organizationService(
                userService(null, true, true, null),
                roleService(null, null, null, true, true),
                null, userDeptService(null, 0L), userRoleService(null), dict);

        Assert.assertTrue(service.deleteUser(100L));
        Assert.assertTrue(service.deleteRole(7L));

        Assert.assertEquals(Arrays.asList("USER:100", "ROLE:7"), dict.deleteCalls);
        Assert.assertTrue(dict.replaceCalls.isEmpty());
    }

    @Test
    public void deleteDeptDeletesDictValuesOnlyAfterGuardsPass() {
        RecordingDictValueService dict = new RecordingDictValueService();
        RbacOrganizationService childBlocked = organizationService(null, null,
                deptService(null, null, null, true, true, 1L), userDeptService(null, 0L), null, dict);
        assertBizException("存在子部门", () -> childBlocked.deleteDept(5L));
        Assert.assertTrue("存在子部门时不得清理字典值", dict.deleteCalls.isEmpty());

        RbacOrganizationService memberBlocked = organizationService(null, null,
                deptService(null, null, null, true, true, 0L), userDeptService(null, 1L), null, dict);
        assertBizException("部门下存在用户", () -> memberBlocked.deleteDept(5L));
        Assert.assertTrue("部门下有成员时不得清理字典值", dict.deleteCalls.isEmpty());

        RbacOrganizationService success = organizationService(null, null,
                deptService(null, null, null, true, true, 0L), userDeptService(null, 0L), null, dict);
        Assert.assertTrue(success.deleteDept(5L));
        Assert.assertEquals(Collections.singletonList("DEPT:5"), dict.deleteCalls);
    }

    @Test
    public void detailReadsMaskDisplayEncryptedUserValuesForEveryoneWhileDefinitionDefaultStaysPlaintext() {
        String phoneMask = JsonUtil.toJson(new DictMaskConfig("PHONE", null, null));
        SysDictDefine phone = new SysDictDefine().setId(1L).setType("USER").setCode("phone").setName("手机号")
                .setValueType("TEXT").setMaxLength(32).setStorageEncrypted(false).setDisplayEncrypted(true)
                .setMaskConfig(phoneMask);
        SysDictDefine backupPhone = new SysDictDefine().setId(2L).setType("USER").setCode("backup_phone")
                .setName("备用手机").setValueType("TEXT").setMaxLength(32).setStorageEncrypted(false)
                .setDisplayEncrypted(true).setMaskConfig(phoneMask).setDefaultValue("13900139000");
        List<SysDictDefine> defines = new ArrayList<>(Arrays.asList(phone, backupPhone));
        List<SysDictValue> rows = new ArrayList<>(Collections.singletonList(
                new SysDictValue().setId(1L).setDictId(1L).setTargetId(1L).setTargetValue("13812345678")));
        DefaultDictValueStrategy strategy = new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        DictMaskService maskService = DictTestSupport.maskService();
        DictTypeService typeService = DictTestSupport.typeService(maskService);
        DictValueService realDict = new DictValueServiceImpl(DictTestSupport.defineService(defines), strategy,
                Collections.singletonList(strategy), null, typeService);

        SysUser user1 = new SysUser().setId(1L).setUsername("u1");
        SysUser user2 = new SysUser().setId(2L).setUsername("u2");
        SysDept dept = new SysDept().setId(10L).setName("研发部").setParentId(0L);
        SysRole role = new SysRole().setId(20L).setName("管理员");
        SysUserDept userDeptRow = new SysUserDept().setUserId(1L).setDeptId(10L).setIsPrimary(1);
        SysUserRole userRoleRow = new SysUserRole().setUserId(1L).setRoleId(20L);
        RbacOrganizationService service = organizationService(
                userService(null, true, true, Arrays.asList(user1, user2)),
                roleService(Collections.singletonList(role), role, null, true, true),
                deptService(Collections.singletonList(dept), dept, null, true, true, 0L),
                userDeptService(Collections.singletonList(userDeptRow), 0L),
                userRoleService(Collections.singletonList(userRoleRow)),
                realDict);

        List<UserResp> userResps = service.toUserResps(Arrays.asList(user1, user2));
        Assert.assertEquals("已存值在用户详情中脱敏", "138****5678", userResps.get(0).dicts().get("phone"));
        Assert.assertFalse("用户详情不得出现明文", userResps.get(0).dicts().containsValue("13812345678"));
        Assert.assertEquals("默认值在用户详情中也脱敏", "139****9000",
                userResps.get(0).dicts().get("backup_phone"));
        Assert.assertEquals("139****9000", userResps.get(1).dicts().get("backup_phone"));
        Assert.assertFalse("无默认值的未保存定义不出现", userResps.get(1).dicts().containsKey("phone"));

        List<UserResp> deptUsers = service.listDeptUsers(10L);
        UserResp deptMember = deptUsers.stream().filter(u -> Long.valueOf(1L).equals(u.id())).findFirst().orElse(null);
        Assert.assertNotNull(deptMember);
        Assert.assertEquals("138****5678", deptMember.dicts().get("phone"));

        List<UserResp> roleUsers = service.listRoleUsers(20L);
        UserResp roleMember = roleUsers.stream().filter(u -> Long.valueOf(1L).equals(u.id())).findFirst().orElse(null);
        Assert.assertNotNull(roleMember);
        Assert.assertEquals("138****5678", roleMember.dicts().get("phone"));
        Assert.assertEquals("详情接口与管理端成员列表对所有调用者一致脱敏",
                "138****5678", service.toUserResps(Collections.singletonList(user1)).get(0).dicts().get("phone"));

        DictDefineService dictService = new DictDefineServiceImpl(DictTestSupport.defineService(defines),
                realDict, null, maskService, typeService);
        DictDefineResp backupResp = dictService.list("USER").get(1);
        Assert.assertEquals("定义管理查询仍返回可读默认值", "13900139000", backupResp.defaultValue());
        Assert.assertEquals(Boolean.TRUE, backupResp.displayEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null), backupResp.maskConfig());
    }

    @Test
    public void detailResponsesCarryBatchDictsByTypeAndMemberListsIncludeUserDicts() {
        RecordingDictValueService dict = new RecordingDictValueService();
        dict.detailValues.put(1L, Collections.singletonMap("employee_no", "A001"));
        dict.detailValues.put(2L, Collections.singletonMap("employee_no", "A002"));
        SysUser user1 = new SysUser().setId(1L).setUsername("u1");
        SysUser user2 = new SysUser().setId(2L).setUsername("u2");
        SysUser user3 = new SysUser().setId(3L).setUsername("u3");
        SysDept dept = new SysDept().setId(10L).setName("研发部").setParentId(0L);
        SysRole role = new SysRole().setId(20L).setName("管理员");
        SysUserDept userDeptRow = new SysUserDept().setUserId(1L).setDeptId(10L).setIsPrimary(1);
        SysUserRole userRoleRow = new SysUserRole().setUserId(1L).setRoleId(20L);
        List<SysUserDept> userDeptRows = Collections.singletonList(userDeptRow);
        List<SysUserRole> userRoleRows = Collections.singletonList(userRoleRow);
        SysUserMpService userService = userService(null, true, true, Arrays.asList(user1, user2, user3));
        RbacOrganizationService service = organizationService(
                userService,
                roleService(Collections.singletonList(role), role, null, true, true),
                deptService(Collections.singletonList(dept), dept, null, true, true, 0L),
                userDeptService(userDeptRows, 0L),
                userRoleService(userRoleRows),
                dict);

        List<UserResp> userResps = service.toUserResps(Arrays.asList(user1, user2, user3));
        Assert.assertEquals(Collections.singletonMap("employee_no", "A001"), userResps.get(0).dicts());
        Assert.assertEquals(Collections.singletonMap("employee_no", "A002"), userResps.get(1).dicts());
        Assert.assertTrue("无值的对象 dicts 应为空映射", userResps.get(2).dicts().isEmpty());
        Assert.assertTrue("用户详情应按 USER 类型批量装配", dict.mapCalls.get(0).startsWith("USER:"));

        List<UserResp> deptUsers = service.listDeptUsers(10L);
        UserResp deptMember = deptUsers.stream().filter(u -> Long.valueOf(1L).equals(u.id())).findFirst().orElse(null);
        Assert.assertNotNull("部门成员列表应包含用户 1", deptMember);
        Assert.assertEquals("A001", deptMember.dicts().get("employee_no"));

        List<UserResp> roleUsers = service.listRoleUsers(20L);
        UserResp roleMember = roleUsers.stream().filter(u -> Long.valueOf(1L).equals(u.id())).findFirst().orElse(null);
        Assert.assertNotNull("角色用户列表应包含用户 1", roleMember);
        Assert.assertEquals("A001", roleMember.dicts().get("employee_no"));

        Map<String, String> deptDicts = new HashMap<>();
        deptDicts.put("cost_center", "C1");
        dict.detailValues.put(10L, deptDicts);
        Map<String, String> roleDicts = new HashMap<>();
        roleDicts.put("level", "L1");
        dict.detailValues.put(20L, roleDicts);

        List<DeptResp> deptResps = service.toDeptResps(Collections.singletonList(dept));
        Assert.assertEquals("C1", deptResps.get(0).dicts().get("cost_center"));
        List<RoleResp> roleResps = service.toRoleResps(Collections.singletonList(role));
        Assert.assertEquals("L1", roleResps.get(0).dicts().get("level"));
        Assert.assertTrue(dict.mapCalls.stream().anyMatch(call -> call.startsWith("DEPT:")));
        Assert.assertTrue(dict.mapCalls.stream().anyMatch(call -> call.startsWith("ROLE:")));
    }
}
