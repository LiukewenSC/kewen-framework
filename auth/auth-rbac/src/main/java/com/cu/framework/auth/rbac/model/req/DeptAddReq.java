package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增部门请求
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class DeptAddReq {

    /** 部门名称 */
    @NotBlank(message = "部门名称不能为空")
    private String name;

    /** 上级部门 ID，为空或 0 表示根部门 */
    private Long parentId;
}
