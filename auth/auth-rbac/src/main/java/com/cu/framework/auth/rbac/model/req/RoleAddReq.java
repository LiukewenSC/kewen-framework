package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增角色请求
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class RoleAddReq {

    /** 角色名称 */
    @NotBlank(message = "角色名称不能为空")
    private String name;
}
