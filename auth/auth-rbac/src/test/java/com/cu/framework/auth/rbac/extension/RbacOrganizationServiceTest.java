package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.resp.UserDeptResp;
import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.auth.rbac.mp.entity.SysUserDept;
import com.cu.framework.auth.rbac.mp.entity.SysUserRole;
import com.cu.framework.basic.exception.BizException;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 组织机构关联服务的归一化、校验与摘要装配纯逻辑测试
 *
 * @author kewen
 * @since 2026-12-26
 */
public class RbacOrganizationServiceTest {

    private static SysDept dept(long id, String name, long parentId) {
        return new SysDept().setId(id).setName(name).setParentId(parentId);
    }

    private static Map<Long, SysDept> tree() {
        Map<Long, SysDept> tree = new HashMap<>();
        tree.put(1L, dept(1L, "总部", 0L));
        tree.put(2L, dept(2L, "研发部", 1L));
        tree.put(3L, dept(3L, "测试部", 1L));
        tree.put(4L, dept(4L, "前端组", 2L));
        return tree;
    }

    private static Function<Long, SysDept> lookup(Map<Long, SysDept> tree) {
        return tree::get;
    }

    private void assertBizException(String expectedMessagePart, Runnable action) {
        try {
            action.run();
            Assert.fail("预期抛出 BizException");
        } catch (BizException ex) {
            if (expectedMessagePart != null) {
                Assert.assertTrue("异常信息应包含: " + expectedMessagePart + "，实际: " + ex.getMessage(),
                        ex.getMessage() != null && ex.getMessage().contains(expectedMessagePart));
            }
        }
    }

    // ---------------- 用户部门归属归一化 ----------------

    @Test
    public void assignmentDeduplicatesExtrasAndRemovesPrimary() {
        RbacOrganizationService.UserDeptAssignment assignment =
                RbacOrganizationService.normalizeUserDeptAssignment(1L, Arrays.asList(2L, 1L, 2L, 3L));
        Assert.assertEquals(Long.valueOf(1L), assignment.getPrimaryDeptId());
        Assert.assertEquals("兼任部门应去重且剔除主要部门", Arrays.asList(2L, 3L), assignment.getExtraDeptIds());
        Assert.assertEquals("完整集合为主要部门 + 兼任部门", Arrays.asList(1L, 2L, 3L), assignment.allDeptIds());
    }

    @Test
    public void assignmentAllowsNullExtras() {
        RbacOrganizationService.UserDeptAssignment assignment =
                RbacOrganizationService.normalizeUserDeptAssignment(1L, null);
        Assert.assertTrue(assignment.getExtraDeptIds().isEmpty());
        Assert.assertEquals(Collections.singletonList(1L), assignment.allDeptIds());
    }

    @Test
    public void assignmentRejectsMissingPrimary() {
        assertBizException("主要部门不能为空",
                () -> RbacOrganizationService.normalizeUserDeptAssignment(null, Collections.emptyList()));
    }

    @Test
    public void assignmentRejectsNullExtraDeptId() {
        assertBizException("兼任部门ID不能为空",
                () -> RbacOrganizationService.normalizeUserDeptAssignment(1L, Arrays.asList(2L, null)));
    }

    @Test
    public void replacementRowsCoverAllDeptsWithSinglePrimary() {
        RbacOrganizationService.UserDeptAssignment assignment =
                RbacOrganizationService.normalizeUserDeptAssignment(1L, Arrays.asList(2L, 3L, 2L));
        List<SysUserDept> rows = RbacOrganizationService.buildUserDeptRows(9L, assignment);
        Assert.assertEquals("全量替换应包含主要部门与全部兼任部门", 3, rows.size());
        int primaryCount = 0;
        List<Long> deptIds = new ArrayList<>();
        for (SysUserDept row : rows) {
            Assert.assertEquals(Long.valueOf(9L), row.getUserId());
            deptIds.add(row.getDeptId());
            if (Integer.valueOf(1).equals(row.getIsPrimary())) {
                primaryCount++;
                Assert.assertEquals(Long.valueOf(1L), row.getDeptId());
            }
        }
        Assert.assertEquals("恰好一条主要部门记录", 1, primaryCount);
        Assert.assertEquals(Arrays.asList(1L, 2L, 3L), deptIds);
    }

    // ---------------- 角色用户归一化与行生成 ----------------

    @Test
    public void roleUserIdsAreDeduplicatedAndAllowEmpty() {
        Assert.assertEquals(Arrays.asList(2L, 3L),
                RbacOrganizationService.normalizeRoleUserIds(Arrays.asList(2L, 3L, 2L)));
        Assert.assertTrue(RbacOrganizationService.normalizeRoleUserIds(null).isEmpty());
        Assert.assertTrue(RbacOrganizationService.normalizeRoleUserIds(Collections.emptyList()).isEmpty());
    }

    @Test
    public void roleUserIdsRejectNullElement() {
        assertBizException("用户ID不能为空",
                () -> RbacOrganizationService.normalizeRoleUserIds(Arrays.asList(2L, null)));
    }

    @Test
    public void roleRowsUseRoleAndUserIds() {
        List<SysUserRole> rows = RbacOrganizationService.buildUserRoleRows(5L, Arrays.asList(2L, 3L));
        Assert.assertEquals(2, rows.size());
        Assert.assertEquals(Long.valueOf(5L), rows.get(0).getRoleId());
        Assert.assertEquals(Long.valueOf(2L), rows.get(0).getUserId());
        Assert.assertEquals(Long.valueOf(5L), rows.get(1).getRoleId());
        Assert.assertEquals(Long.valueOf(3L), rows.get(1).getUserId());
    }

    // ---------------- 摘要装配 ----------------

    @Test
    public void userDeptRespsSortPrimaryFirstAndSkipMissingDept() {
        Map<Long, SysDept> tree = tree();
        List<SysUserDept> rows = Arrays.asList(
                new SysUserDept().setUserId(9L).setDeptId(3L).setIsPrimary(0),
                new SysUserDept().setUserId(9L).setDeptId(2L).setIsPrimary(0),
                new SysUserDept().setUserId(9L).setDeptId(2L).setIsPrimary(1),
                new SysUserDept().setUserId(9L).setDeptId(404L).setIsPrimary(0)
        );
        List<UserDeptResp> resps = RbacOrganizationService.buildUserDeptResps(rows, lookup(tree));
        Assert.assertEquals("不存在的部门应被忽略且重复部门合并", 2, resps.size());
        Assert.assertEquals("主要部门排首位", Long.valueOf(2L), resps.get(0).getDeptId());
        Assert.assertEquals(Integer.valueOf(1), resps.get(0).getIsPrimary());
        Assert.assertEquals("研发部", resps.get(0).getName());
        Assert.assertEquals(Long.valueOf(1L), resps.get(0).getParentId());
        Assert.assertEquals(Long.valueOf(3L), resps.get(1).getDeptId());
        Assert.assertEquals(Integer.valueOf(0), resps.get(1).getIsPrimary());
    }

    @Test
    public void distinctUserCountsIgnoreDuplicateRowsAndNulls() {
        List<SysUserDept> deptRows = Arrays.asList(
                new SysUserDept().setUserId(1L).setDeptId(10L),
                new SysUserDept().setUserId(1L).setDeptId(10L),
                new SysUserDept().setUserId(2L).setDeptId(10L),
                new SysUserDept().setUserId(1L).setDeptId(20L),
                new SysUserDept().setUserId(null).setDeptId(10L)
        );
        Map<Long, Integer> deptCounts = RbacOrganizationService.countDistinctUsersByDept(deptRows);
        Assert.assertEquals(Integer.valueOf(2), deptCounts.get(10L));
        Assert.assertEquals(Integer.valueOf(1), deptCounts.get(20L));

        List<SysUserRole> roleRows = Arrays.asList(
                new SysUserRole().setRoleId(7L).setUserId(1L),
                new SysUserRole().setRoleId(7L).setUserId(1L),
                new SysUserRole().setRoleId(7L).setUserId(2L),
                new SysUserRole().setRoleId(8L).setUserId(1L),
                new SysUserRole().setRoleId(null).setUserId(1L)
        );
        Map<Long, Integer> roleCounts = RbacOrganizationService.countDistinctUsersByRole(roleRows);
        Assert.assertEquals(Integer.valueOf(2), roleCounts.get(7L));
        Assert.assertEquals(Integer.valueOf(1), roleCounts.get(8L));
    }

    // ---------------- 部门层级校验 ----------------

    @Test
    public void rootOrNullParentIsAllowedForNewAndExistingDept() {
        Map<Long, SysDept> tree = tree();
        RbacOrganizationService.validateDeptParentChange(null, 0L, lookup(tree));
        RbacOrganizationService.validateDeptParentChange(null, null, lookup(tree));
        RbacOrganizationService.validateDeptParentChange(2L, 0L, lookup(tree));
        RbacOrganizationService.validateDeptParentChange(2L, null, lookup(tree));
    }

    @Test
    public void newDeptRequiresExistingParent() {
        Map<Long, SysDept> tree = tree();
        RbacOrganizationService.validateDeptParentChange(null, 1L, lookup(tree));
        assertBizException("上级部门不存在",
                () -> RbacOrganizationService.validateDeptParentChange(null, 404L, lookup(tree)));
    }

    @Test
    public void deptCannotUseItselfAsParent() {
        Map<Long, SysDept> tree = tree();
        assertBizException("不能是自己",
                () -> RbacOrganizationService.validateDeptParentChange(2L, 2L, lookup(tree)));
    }

    @Test
    public void deptCannotUseDescendantAsParent() {
        Map<Long, SysDept> tree = tree();
        assertBizException("不能是自己或自己的下级部门",
                () -> RbacOrganizationService.validateDeptParentChange(1L, 4L, lookup(tree)));
        assertBizException("不能是自己或自己的下级部门",
                () -> RbacOrganizationService.validateDeptParentChange(2L, 4L, lookup(tree)));
    }

    @Test
    public void validReparentToSiblingOrAncestorIsAllowed() {
        Map<Long, SysDept> tree = tree();
        RbacOrganizationService.validateDeptParentChange(4L, 3L, lookup(tree));
        RbacOrganizationService.validateDeptParentChange(2L, 0L, lookup(tree));
    }

    @Test
    public void existingDeptRequiresExistingParent() {
        Map<Long, SysDept> tree = tree();
        assertBizException("上级部门不存在",
                () -> RbacOrganizationService.validateDeptParentChange(4L, 404L, lookup(tree)));
    }

    @Test
    public void deptDeletionRejectsChildrenOrMembersOnly() {
        RbacOrganizationService.ensureDeptDeletable(0, 0);
        assertBizException("存在子部门",
                () -> RbacOrganizationService.ensureDeptDeletable(1, 0));
        assertBizException("部门下存在用户",
                () -> RbacOrganizationService.ensureDeptDeletable(0, 1));
    }

    @Test
    public void singleRootAllowsFirstRootOrNonRootParent() {
        RbacOrganizationService.ensureSingleRootAllowed(0L, 0);
        RbacOrganizationService.ensureSingleRootAllowed(null, 0);
        RbacOrganizationService.ensureSingleRootAllowed(2L, 5);
    }

    @Test
    public void singleRootRejectsSecondRoot() {
        assertBizException("只能保留一个根部门",
                () -> RbacOrganizationService.ensureSingleRootAllowed(0L, 1));
        assertBizException("只能保留一个根部门",
                () -> RbacOrganizationService.ensureSingleRootAllowed(null, 1));
    }
}
