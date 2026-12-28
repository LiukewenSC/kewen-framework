package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;

/**
 * 部门响应：部门基础字段加直属成员数
 *
 * @author kewen
 * @since 2026-12-26
 */
public record DeptResp(
        Long id,
        String name,
        Long parentId,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        Integer userCount) {

    /**
     * 从部门实体转换详情响应基础字段
     *
     * @param dept 部门实体
     * @return 详情响应
     */
    public static DeptResp from(SysDept dept) {
        return BeanUtil.toBean(dept, DeptResp.class);
    }

    public DeptResp withUserCount(Integer userCount) {
        return new DeptResp(id, name, parentId, createTime, updateTime, userCount);
    }
}
