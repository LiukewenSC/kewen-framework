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
 * 
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_user_role")
public class SysUserRole extends Model<SysUserRole> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;
    /**
     * 角色id
     */
    @TableField("role_id")
    private Long roleId;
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
     * 主键id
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
     * 角色id
     */
    public Long getRoleId() {
        return this.roleId;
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
     * 主键id
     * @return {@code this}.
     */
    public SysUserRole setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 用户id
     * @return {@code this}.
     */
    public SysUserRole setUserId(final Long userId) {
        this.userId = userId;
        return this;
    }

    /**
     * 角色id
     * @return {@code this}.
     */
    public SysUserRole setRoleId(final Long roleId) {
        this.roleId = roleId;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysUserRole setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysUserRole setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysUserRole(id=" + this.getId() + ", userId=" + this.getUserId() + ", roleId=" + this.getRoleId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
