package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 保存用户部门归属请求：全量替换该用户的部门关联
 *
 * @param userId        用户 ID
 * @param primaryDeptId 主要部门 ID，必填
 * @param extraDeptIds  兼任部门 ID 列表，可为空
 * @author kewen
 * @since 2026-12-26
 */
public record UserDeptSaveReq(
        @NotNull(message = "用户ID不能为空") Long userId,
        @NotNull(message = "主要部门不能为空") Long primaryDeptId,
        List<Long> extraDeptIds) {
}
