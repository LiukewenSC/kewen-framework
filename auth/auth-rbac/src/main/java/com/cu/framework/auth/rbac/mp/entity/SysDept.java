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
 * 部门表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_dept")
public class SysDept extends Model<SysDept> {
    private static final long serialVersionUID = 1L;
    /**
     * 部门id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 部门名
     */
    @TableField("name")
    private String name;
    /**
     * 部门，如果部门为0 则代表根部门
     */
    @TableField("parent_id")
    private Long parentId;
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
     * 部门id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 部门名
     */
    public String getName() {
        return this.name;
    }

    /**
     * 部门，如果部门为0 则代表根部门
     */
    public Long getParentId() {
        return this.parentId;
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
     * 部门id
     * @return {@code this}.
     */
    public SysDept setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 部门名
     * @return {@code this}.
     */
    public SysDept setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 部门，如果部门为0 则代表根部门
     * @return {@code this}.
     */
    public SysDept setParentId(final Long parentId) {
        this.parentId = parentId;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysDept setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysDept setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysDept(id=" + this.getId() + ", name=" + this.getName() + ", parentId=" + this.getParentId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
