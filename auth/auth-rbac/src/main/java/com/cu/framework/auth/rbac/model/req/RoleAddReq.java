package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;

/**
 * 新增角色请求
 *
 * @param name 角色名称
 * @author kewen
 * @since 2026-12-26
 */
public record RoleAddReq(@NotBlank(message = "角色名称不能为空") String name) {
}
