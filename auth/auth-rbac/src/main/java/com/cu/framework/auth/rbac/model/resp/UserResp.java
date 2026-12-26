package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户响应：在用户基础字段上附带所属部门与角色摘要
 *
 * @author kewen
 * @since 2026-12-26
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserResp extends SysUser {

    /** 所属部门集合，主要部门排在首位 */
    private List<UserDeptResp> depts = new ArrayList<>();

    /** 关联角色集合 */
    private List<SysRole> roles = new ArrayList<>();
}
