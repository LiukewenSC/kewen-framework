package com.cu.framework.auth.rbac.model.resp;

import lombok.Data;

/**
 * 用户所属部门条目（含主要部门标识）
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserDeptResp {

    /** 部门 ID */
    private Long deptId;

    /** 部门名 */
    private String name;

    /** 上级部门 ID */
    private Long parentId;

    /** 是否主要部门：1-主要部门 0-非主要部门 */
    private Integer isPrimary;
}
