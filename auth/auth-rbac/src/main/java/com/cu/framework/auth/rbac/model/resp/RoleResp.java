package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysRole;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色响应：在角色基础字段上附带关联用户数
 *
 * @author kewen
 * @since 2026-12-26
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleResp extends SysRole {

    /** 关联用户数 */
    private Integer userCount = 0;
}
