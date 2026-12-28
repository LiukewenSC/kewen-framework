package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 保存角色关联用户请求：全量替换该角色的用户关联
 *
 * @param roleId  角色 ID
 * @param userIds 关联用户 ID 列表，可为空集合
 * @author kewen
 * @since 2026-12-26
 */
public record RoleUserSaveReq(
        @NotNull(message = "角色ID不能为空") Long roleId,
        List<Long> userIds) {
}
