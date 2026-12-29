package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 修改角色请求：ID 必填
 *
 * @param id    角色 ID
 * @param name  角色名称
 * @param dicts 角色扩展字典值，key 为字典 code，value 为文本值；为空时保持原值不变
 * @author kewen
 * @since 2026-12-26
 */
public record RoleUpdateReq(@NotNull(message = "角色ID为空") Long id,
                            String name,
                            Map<String, String> dicts) {
}
