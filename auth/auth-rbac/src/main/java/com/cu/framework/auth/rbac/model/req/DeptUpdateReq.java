package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

/**
 * 修改部门请求：ID 必填
 *
 * @param id       部门 ID
 * @param name     部门名称
 * @param parentId 上级部门 ID，为空或 0 表示根部门
 * @author kewen
 * @since 2026-12-26
 */
public record DeptUpdateReq(
        @NotNull(message = "部门ID为空") Long id,
        String name,
        Long parentId) {
}
