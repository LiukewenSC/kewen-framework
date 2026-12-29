package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 修改部门请求：ID 必填
 *
 * @param id       部门 ID
 * @param name     部门名称
 * @param parentId 上级部门 ID，为空或 0 表示根部门
 * @param dicts    部门扩展字典值，key 为字典 code，value 为文本值；为空时保持原值不变
 * @author kewen
 * @since 2026-12-26
 */
public record DeptUpdateReq(
        @NotNull(message = "部门ID为空") Long id,
        String name,
        Long parentId,
        Map<String, String> dicts) {
}
