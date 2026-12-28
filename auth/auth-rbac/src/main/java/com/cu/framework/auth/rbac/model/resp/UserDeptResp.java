package com.cu.framework.auth.rbac.model.resp;

/**
 * 用户所属部门条目（含主要部门标识）
 *
 * @param deptId    部门 ID
 * @param name      部门名
 * @param parentId  上级部门 ID
 * @param isPrimary 是否主要部门：1-主要部门 0-非主要部门
 * @author kewen
 * @since 2026-12-26
 */
public record UserDeptResp(
        Long deptId,
        String name,
        Long parentId,
        Integer isPrimary) {
}
