package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

/**
 * 修改角色请求：ID 必填
 *
 * @param id   角色 ID
 * @param name 角色名称
 * @author kewen
 * @since 2026-12-26
 */
public record RoleUpdateReq(@NotNull(message = "角色ID为空") Long id, String name) {
}
