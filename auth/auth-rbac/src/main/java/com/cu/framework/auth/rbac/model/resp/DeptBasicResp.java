package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;

/**
 * 部门轻量响应：仅包含部门基础字段，用于列表与分页接口
 *
 * @author kewen
 * @since 2026-12-26
 */
public record DeptBasicResp(
        Long id,
        String name,
        Long parentId,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    /**
     * 从部门实体转换轻量响应
     *
     * @param dept 部门实体
     * @return 轻量响应
     */
    public static DeptBasicResp from(SysDept dept) {
        return BeanUtil.toBean(dept, DeptBasicResp.class);
    }
}
