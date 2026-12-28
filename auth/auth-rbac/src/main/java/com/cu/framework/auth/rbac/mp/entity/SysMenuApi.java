package com.cu.framework.auth.rbac.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 菜单表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_menu_api")
public class SysMenuApi extends Model<SysMenuApi> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 请求api名称
     */
    @TableField("name")
    private String name;
    /**
     * 请求路径
     */
    @TableField("path")
    private String path;
    /**
     * 父id
     */
    @TableField("parent_id")
    private Long parentId;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 权限类型 1-基于自身权限 2-基于父权限
     */
    @TableField("auth_type")
    private Integer authType;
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
    /**
     * 是否删除，默认0-未删除
     */
    @TableField("deleted")
    private Boolean deleted;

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
     * 请求api名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 请求路径
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 父id
     */
    public Long getParentId() {
        return this.parentId;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 权限类型 1-基于自身权限 2-基于父权限
     */
    public Integer getAuthType() {
        return this.authType;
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
     * 是否删除，默认0-未删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键id
     * @return {@code this}.
     */
    public SysMenuApi setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 请求api名称
     * @return {@code this}.
     */
    public SysMenuApi setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 请求路径
     * @return {@code this}.
     */
    public SysMenuApi setPath(final String path) {
        this.path = path;
        return this;
    }

    /**
     * 父id
     * @return {@code this}.
     */
    public SysMenuApi setParentId(final Long parentId) {
        this.parentId = parentId;
        return this;
    }

    /**
     * 备注
     * @return {@code this}.
     */
    public SysMenuApi setRemark(final String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 权限类型 1-基于自身权限 2-基于父权限
     * @return {@code this}.
     */
    public SysMenuApi setAuthType(final Integer authType) {
        this.authType = authType;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysMenuApi setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysMenuApi setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    /**
     * 是否删除，默认0-未删除
     * @return {@code this}.
     */
    public SysMenuApi setDeleted(final Boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    @Override
    public String toString() {
        return "SysMenuApi(id=" + this.getId() + ", name=" + this.getName() + ", path=" + this.getPath() + ", parentId=" + this.getParentId() + ", remark=" + this.getRemark() + ", authType=" + this.getAuthType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
