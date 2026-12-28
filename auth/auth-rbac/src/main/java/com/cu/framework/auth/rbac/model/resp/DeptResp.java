package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDept;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门响应：部门基础字段加直属成员数
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class DeptResp {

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

    /** 直属成员数（主要部门或兼任部门为该部门的去重用户数） */
    private Integer userCount;

    /**
     * 从部门实体转换详情响应基础字段
     *
     * @param dept 部门实体
     * @return 详情响应
     */
    public static DeptResp from(SysDept dept) {
        return BeanUtil.toBean(dept, DeptResp.class);
    }
}
