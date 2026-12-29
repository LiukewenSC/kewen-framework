package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

/**
 * 新增角色请求
 *
 * @param name  角色名称
 * @param dicts 角色扩展字典值，key 为字典 code，value 为文本值，可为空
 * @author kewen
 * @since 2026-12-26
 */
public record RoleAddReq(@NotBlank(message = "角色名称不能为空") String name,
                         Map<String, String> dicts) {
}
