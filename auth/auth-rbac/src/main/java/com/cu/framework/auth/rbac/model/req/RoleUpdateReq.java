package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改角色请求：ID 必填
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class RoleUpdateReq {

    /** 角色 ID */
    @NotNull(message = "角色ID为空")
    private Long id;

    /** 角色名称 */
    private String name;
}
