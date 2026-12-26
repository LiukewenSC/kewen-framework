package com.cu.framework.auth.rbac.model.req;

import com.cu.framework.auth.rbac.mp.entity.SysUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 新增用户请求：在用户基础字段之外必须携带主要部门，可携带兼任部门
 *
 * @author kewen
 * @since 2026-12-26
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserAddReq extends SysUser {

    /** 主要部门 ID，必填 */
    private Long primaryDeptId;

    /** 兼任部门 ID 列表，可空 */
    private List<Long> extraDeptIds;
}
