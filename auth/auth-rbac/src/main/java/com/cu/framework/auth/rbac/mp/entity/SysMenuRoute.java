package com.cu.framework.auth.rbac.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * <p>
 * 菜单表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName(value = "sys_menu_route", autoResultMap = true)
public class SysMenuRoute extends Model<SysMenuRoute> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    protected Long id;
    /**
     * 路由名
     */
    @TableField("name")
    protected String name;
    /**
     * 父路由id
     */
    @TableField("parent_id")
    protected Long parentId;
    /**
     * 链接或路径
     */
    @TableField("path")
    protected String path;
    /**
     * 重定向路由
     */
    @TableField("redirect")
    protected String redirect;
    /**
     * 组件名
     */
    @TableField("component")
    protected String component;
    /**
     * 元信息
     */
    @TableField(value = "meta", typeHandler = FastjsonTypeHandler.class)
    protected Map<String, Object> meta;
    /**
     * 图片地址
     */
    @TableField("icon")
    protected String icon;
    /**
     * 是否隐藏菜单，隐藏了则只有路由加载，不在菜单列表加载
     */
    @TableField("hidden")
    protected Boolean hidden;
    /**
     * 请求地址id
     */
    @TableField("api_id")
    protected Long apiId;
    /**
     * 类型： 1-菜单 2-按钮 3-外部链接
     */
    @TableField("type")
    protected Integer type;
    /**
     * 描述
     */
    @TableField("description")
    protected String description;
    /**
     * 创建时间
     */
    @TableField("create_time")
    protected LocalDateTime createTime;
    /**
     * 修改时间
     */
    @TableField("update_time")
    protected LocalDateTime updateTime;
    /**
     * 是否删除，默认0-未删除
     */
    @TableField("deleted")
    protected Boolean deleted;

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
     * 路由名
     */
    public String getName() {
        return this.name;
    }

    /**
     * 父路由id
     */
    public Long getParentId() {
        return this.parentId;
    }

    /**
     * 链接或路径
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 重定向路由
     */
    public String getRedirect() {
        return this.redirect;
    }

    /**
     * 组件名
     */
    public String getComponent() {
        return this.component;
    }

    /**
     * 元信息
     */
    public Map<String, Object> getMeta() {
        return this.meta;
    }

    /**
     * 图片地址
     */
    public String getIcon() {
        return this.icon;
    }

    /**
     * 是否隐藏菜单，隐藏了则只有路由加载，不在菜单列表加载
     */
    public Boolean getHidden() {
        return this.hidden;
    }

    /**
     * 请求地址id
     */
    public Long getApiId() {
        return this.apiId;
    }

    /**
     * 类型： 1-菜单 2-按钮 3-外部链接
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 描述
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
     * 是否删除，默认0-未删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键id
     * @return {@code this}.
     */
    public SysMenuRoute setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 路由名
     * @return {@code this}.
     */
    public SysMenuRoute setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 父路由id
     * @return {@code this}.
     */
    public SysMenuRoute setParentId(final Long parentId) {
        this.parentId = parentId;
        return this;
    }

    /**
     * 链接或路径
     * @return {@code this}.
     */
    public SysMenuRoute setPath(final String path) {
        this.path = path;
        return this;
    }

    /**
     * 重定向路由
     * @return {@code this}.
     */
    public SysMenuRoute setRedirect(final String redirect) {
        this.redirect = redirect;
        return this;
    }

    /**
     * 组件名
     * @return {@code this}.
     */
    public SysMenuRoute setComponent(final String component) {
        this.component = component;
        return this;
    }

    /**
     * 元信息
     * @return {@code this}.
     */
    public SysMenuRoute setMeta(final Map<String, Object> meta) {
        this.meta = meta;
        return this;
    }

    /**
     * 图片地址
     * @return {@code this}.
     */
    public SysMenuRoute setIcon(final String icon) {
        this.icon = icon;
        return this;
    }

    /**
     * 是否隐藏菜单，隐藏了则只有路由加载，不在菜单列表加载
     * @return {@code this}.
     */
    public SysMenuRoute setHidden(final Boolean hidden) {
        this.hidden = hidden;
        return this;
    }

    /**
     * 请求地址id
     * @return {@code this}.
     */
    public SysMenuRoute setApiId(final Long apiId) {
        this.apiId = apiId;
        return this;
    }

    /**
     * 类型： 1-菜单 2-按钮 3-外部链接
     * @return {@code this}.
     */
    public SysMenuRoute setType(final Integer type) {
        this.type = type;
        return this;
    }

    /**
     * 描述
     * @return {@code this}.
     */
    public SysMenuRoute setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysMenuRoute setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysMenuRoute setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    /**
     * 是否删除，默认0-未删除
     * @return {@code this}.
     */
    public SysMenuRoute setDeleted(final Boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    @Override
    public String toString() {
        return "SysMenuRoute(id=" + this.getId() + ", name=" + this.getName() + ", parentId=" + this.getParentId() + ", path=" + this.getPath() + ", redirect=" + this.getRedirect() + ", component=" + this.getComponent() + ", meta=" + this.getMeta() + ", icon=" + this.getIcon() + ", hidden=" + this.getHidden() + ", apiId=" + this.getApiId() + ", type=" + this.getType() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
