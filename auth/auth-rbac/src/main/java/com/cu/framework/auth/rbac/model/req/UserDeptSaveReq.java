package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 保存用户部门归属请求：全量替换该用户的部门关联
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class UserDeptSaveReq {

    /** 用户 ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 主要部门 ID，必填 */
    @NotNull(message = "主要部门不能为空")
    private Long primaryDeptId;

    /** 兼任部门 ID 列表，可空 */
    private List<Long> extraDeptIds;
}
