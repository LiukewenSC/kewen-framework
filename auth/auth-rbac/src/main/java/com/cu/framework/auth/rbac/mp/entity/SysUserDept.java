package com.cu.framework.auth.rbac.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户部门关联表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_user_dept")
public class SysUserDept extends Model<SysUserDept> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;
    /**
     * 部门id
     */
    @TableField("dept_id")
    private Long deptId;
    /**
     * 是否主要归属部门 0-非主要部门 1-主要部门
     */
    @TableField("is_primary")
    private Integer isPrimary;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 部门id
     */
    public Long getDeptId() {
        return this.deptId;
    }

    /**
     * 是否主要归属部门 0-非主要部门 1-主要部门
     */
    public Integer getIsPrimary() {
        return this.isPrimary;
    }

    /**
     * 创建时间
     */
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 主键
     * @return {@code this}.
     */
    public SysUserDept setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 用户id
     * @return {@code this}.
     */
    public SysUserDept setUserId(final Long userId) {
        this.userId = userId;
        return this;
    }

    /**
     * 部门id
     * @return {@code this}.
     */
    public SysUserDept setDeptId(final Long deptId) {
        this.deptId = deptId;
        return this;
    }

    /**
     * 是否主要归属部门 0-非主要部门 1-主要部门
     * @return {@code this}.
     */
    public SysUserDept setIsPrimary(final Integer isPrimary) {
        this.isPrimary = isPrimary;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysUserDept setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysUserDept setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysUserDept(id=" + this.getId() + ", userId=" + this.getUserId() + ", deptId=" + this.getDeptId() + ", isPrimary=" + this.getIsPrimary() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
