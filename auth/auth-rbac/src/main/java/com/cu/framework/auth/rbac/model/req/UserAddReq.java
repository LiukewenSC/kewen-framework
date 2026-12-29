package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/**
 * 新增用户请求：携带用户基础字段、主要部门与可选的兼任部门、可选的用户扩展字典值
 *
 * @param name          姓名
 * @param nickName      用户昵称
 * @param username      用户名
 * @param phone         手机号
 * @param email         邮箱
 * @param avatarFileId  头像文件 ID
 * @param gender        性别
 * @param primaryDeptId 主要部门 ID，必填
 * @param extraDeptIds  兼任部门 ID 列表，可为空
 * @param dicts         用户扩展字典值，key 为字典 code，value 为文本值，可为空
 * @author kewen
 * @since 2026-12-26
 */
public record UserAddReq(
        String name,
        String nickName,
        @NotBlank(message = "用户名不能为空") String username,
        String phone,
        String email,
        Long avatarFileId,
        Integer gender,
        @NotNull(message = "主要部门不能为空") Long primaryDeptId,
        List<Long> extraDeptIds,
        Map<String, String> dicts) {
}
