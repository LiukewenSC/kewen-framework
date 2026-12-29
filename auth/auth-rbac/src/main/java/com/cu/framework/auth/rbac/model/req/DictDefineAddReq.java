package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotBlank;

/**
 * 新增数据字典定义请求
 *
 * @param type      字典类型 USER/DEPT/ROLE
 * @param code      字典编码
 * @param name      字典名称
 * @param valueType 值类型，目前仅支持 TEXT，为空时默认 TEXT
 * @param remark    备注
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineAddReq(
        @NotBlank(message = "字典类型不能为空") String type,
        @NotBlank(message = "字典编码不能为空") String code,
        @NotBlank(message = "字典名称不能为空") String name,
        String valueType,
        String remark) {
}
