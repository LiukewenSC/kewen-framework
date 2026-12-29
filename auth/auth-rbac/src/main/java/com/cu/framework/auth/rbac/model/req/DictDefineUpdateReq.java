package com.cu.framework.auth.rbac.model.req;

import jakarta.validation.constraints.NotNull;

/**
 * 修改数据字典定义请求：type 与 code 建档后不可修改，只允许修改名称与备注
 *
 * @param id     字典定义 ID
 * @param name   字典名称，为空时保持不变
 * @param remark 备注，为空时保持不变
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineUpdateReq(
        @NotNull(message = "字典定义ID为空") Long id,
        String name,
        String remark) {
}
