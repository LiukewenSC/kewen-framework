package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户轻量响应：仅包含用户基础字段，用于列表与分页接口
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserBasicResp {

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

    /**
     * 从用户实体转换轻量响应
     *
     * @param user 用户实体
     * @return 轻量响应
     */
    public static UserBasicResp from(SysUser user) {
        return BeanUtil.toBean(user, UserBasicResp.class);
    }
}
