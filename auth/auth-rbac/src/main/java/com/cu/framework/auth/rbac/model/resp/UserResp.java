package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysUser;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户响应：用户基础字段加所属部门与角色摘要
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserResp {

    /** 用户 ID */
    private Long id;

    /** 姓名 */
    private String name;

    /** 用户昵称 */
    private String nickName;

    /** 用户名 */
    private String username;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像文件 ID */
    private Long avatarFileId;

    /** 性别 */
    private Integer gender;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 所属部门集合，主要部门排在首位 */
    private List<UserDeptResp> depts;

    /** 关联角色集合 */
    private List<RoleBasicResp> roles;

    /**
     * 从用户实体转换详情响应基础字段
     *
     * @param user 用户实体
     * @return 详情响应
     */
    public static UserResp from(SysUser user) {
        return com.cu.framework.basic.utils.BeanUtil.toBean(user, UserResp.class);
    }
}
