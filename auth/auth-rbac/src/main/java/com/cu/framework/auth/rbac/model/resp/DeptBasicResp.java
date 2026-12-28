package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门轻量响应：仅包含部门基础字段，用于列表与分页接口
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class DeptBasicResp {

    /** 部门 ID */
    private Long id;

    /** 部门名称 */
    private String name;

    /** 上级部门 ID，0 表示根部门 */
    private Long parentId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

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
