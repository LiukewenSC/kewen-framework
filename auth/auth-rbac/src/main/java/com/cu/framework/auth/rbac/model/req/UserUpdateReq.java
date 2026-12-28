package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改用户请求：ID 必填，其余字段为待修改的用户基础资料
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserUpdateReq {

    /** 用户 ID */
    @NotNull(message = "用户ID为空")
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
}
