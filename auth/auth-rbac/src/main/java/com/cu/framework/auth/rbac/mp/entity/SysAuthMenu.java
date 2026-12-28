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
 * 菜单权限表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_auth_menu")
public class SysAuthMenu extends Model<SysAuthMenu> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 菜单请求id
     */
    @TableField("api_id")
    private Long apiId;
    /**
     * 权限字符串
     */
    @TableField("authority")
    private String authority;
    /**
     * 权限描述
     */
    @TableField("description")
    private String description;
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
     * 菜单请求id
     */
    public Long getApiId() {
        return this.apiId;
    }

    /**
     * 权限字符串
     */
    public String getAuthority() {
        return this.authority;
    }

    /**
     * 权限描述
     */
    public String getDescription() {
        return this.description;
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
    public SysAuthMenu setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 菜单请求id
     * @return {@code this}.
     */
    public SysAuthMenu setApiId(final Long apiId) {
        this.apiId = apiId;
        return this;
    }

    /**
     * 权限字符串
     * @return {@code this}.
     */
    public SysAuthMenu setAuthority(final String authority) {
        this.authority = authority;
        return this;
    }

    /**
     * 权限描述
     * @return {@code this}.
     */
    public SysAuthMenu setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysAuthMenu setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysAuthMenu setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysAuthMenu(id=" + this.getId() + ", apiId=" + this.getApiId() + ", authority=" + this.getAuthority() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
