package com.cu.framework.auth.rbac.model;

import com.cu.framework.auth.rbac.composite.model.UserAuthInfo;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.auth.rbac.mp.entity.SysUserCredential;
import org.springframework.lang.Nullable;

/**
 * 用户认证信息聚合
 *
 * @param sysUser           用户基本信息，对应 sys_user 表记录
 * @param sysUserCredential 用户凭证，对应 sys_user_credential 表记录，用户无凭证时为 null
 * @param authInfo          用户权限集合体，含用户/角色/部门及部门角色组合权限，可以为 null
 * @author kewen
 * @since 2024-05-11
 */
public record UserAuthObject(
        SysUser sysUser,
        @Nullable SysUserCredential sysUserCredential,
        UserAuthInfo authInfo) {
}
