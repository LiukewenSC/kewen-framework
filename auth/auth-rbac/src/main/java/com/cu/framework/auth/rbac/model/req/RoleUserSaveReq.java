package com.cu.framework.auth.rbac.model.req;

import lombok.Data;

import java.util.List;

/**
 * 保存角色关联用户请求：全量替换该角色的用户关联
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class RoleUserSaveReq {

    /** 角色 ID */
    private Long roleId;

    /** 关联用户 ID 列表，可为空集合 */
    private List<Long> userIds;
}
