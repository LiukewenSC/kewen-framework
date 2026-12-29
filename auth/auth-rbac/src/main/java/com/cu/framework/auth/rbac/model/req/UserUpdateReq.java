package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 修改用户请求：ID 必填，其余字段为待修改的用户基础资料与可选的扩展字典值
 *
 * @param id           用户 ID
 * @param name         姓名
 * @param nickName     用户昵称
 * @param username     用户名
 * @param phone        手机号
 * @param email        邮箱
 * @param avatarFileId 头像文件 ID
 * @param gender       性别
 * @param dicts        用户扩展字典值，key 为字典 code，value 为文本值；为空时保持原值不变
 * @author kewen
 * @since 2026-12-26
 */
public record UserUpdateReq(
        @NotNull(message = "用户ID为空") Long id,
        String name,
        String nickName,
        String username,
        String phone,
        String email,
        Long avatarFileId,
        Integer gender,
        Map<String, String> dicts) {
}
