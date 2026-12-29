package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

/**
 * 新增部门请求
 *
 * @param name     部门名称
 * @param parentId 上级部门 ID，为空或 0 表示根部门
 * @param dicts    部门扩展字典值，key 为字典 code，value 为文本值，可为空
 * @author kewen
 * @since 2026-12-26
 */
public record DeptAddReq(@NotBlank(message = "部门名称不能为空") String name,
                         Long parentId,
                         Map<String, String> dicts) {
}
