package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 新增用户请求：携带用户基础字段、主要部门与可选的兼任部门
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserAddReq {

    /** 姓名 */
    private String name;

    /** 用户昵称 */
    private String nickName;

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像文件 ID */
    private Long avatarFileId;

    /** 性别 */
    private Integer gender;

    /** 主要部门 ID，必填 */
    @NotNull(message = "主要部门不能为空")
    private Long primaryDeptId;

    /** 兼任部门 ID 列表，可为空 */
    private List<Long> extraDeptIds;
}
