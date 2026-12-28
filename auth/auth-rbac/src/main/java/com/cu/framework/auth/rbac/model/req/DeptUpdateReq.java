package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改部门请求：ID 必填
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class DeptUpdateReq {

    /** 部门 ID */
    @NotNull(message = "部门ID为空")
    private Long id;

    /** 部门名称 */
    private String name;

    /** 上级部门 ID，为空或 0 表示根部门 */
    private Long parentId;
}
