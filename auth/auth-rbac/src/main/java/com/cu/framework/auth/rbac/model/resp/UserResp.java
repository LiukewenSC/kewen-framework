package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户响应：用户基础字段加所属部门与角色摘要
 *
 * @author kewen
 * @since 2026-12-26
 */
public record UserResp(
        Long id,
        String name,
        String nickName,
        String username,
        String phone,
        String email,
        Long avatarFileId,
        Integer gender,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        List<UserDeptResp> depts,
        List<RoleBasicResp> roles) {

    /**
     * 从用户实体转换详情响应基础字段
     *
     * @param user 用户实体
     * @return 详情响应
     */
    public static UserResp from(SysUser user) {
        return BeanUtil.toBean(user, UserResp.class);
    }

    public UserResp withDepts(List<UserDeptResp> depts) {
        return new UserResp(id, name, nickName, username, phone, email, avatarFileId, gender,
                createTime, updateTime, depts, roles);
    }

    public UserResp withRoles(List<RoleBasicResp> roles) {
        return new UserResp(id, name, nickName, username, phone, email, avatarFileId, gender,
                createTime, updateTime, depts, roles);
    }
}
