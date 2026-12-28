package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysMenuRoute;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 菜单路由响应对象
 *
 * @author kewen
 * @since 2022-12-01
 */
public class MenuRouteResp implements TreeUtil.TreeBase<MenuRouteResp, Long> {
    /**
     * 主键 id
     */
    private Long id;
    /**
     * 路由名称
     */
    private String name;
    /**
     * 父路由 ID
     */
    private Long parentId;
    /**
     * 链接或路径
     */
    private String path;
    /**
     * 重定向路径
     */
    private String redirect;
    /**
     * 组件名
     */
    private String component;
    /**
     * 元信息
     */
    private Map<String, Object> meta;
    /**
     * 图片地址
     */
    private String icon;
    /**
     * 是否隐藏菜单
     */
    private Boolean hidden;
    /**
     * 请求地址 ID
     */
    private Long apiId;
    /**
     * 类型：1-菜单 2-按钮 3-外部链接
     */
    private Integer type;
    /**
     * 描述
     */
    private String description;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
    /**
     * 是否删除
     */
    private Boolean deleted;
    /**
     * 子路由节点
     */
    protected List<MenuRouteResp> children;

    /**
     * 从 SysMenuRoute 实体转换为路由响应对象
     *
     * @param sysMenuRoute 菜单路由实体
     * @return 路由响应对象
     */
    public static MenuRouteResp from(SysMenuRoute sysMenuRoute) {
        return BeanUtil.toBean(sysMenuRoute, MenuRouteResp.class);
    }
    public MenuRouteResp() {
    }

    /**
     * 主键 id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 路由名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 父路由 ID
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
     * 重定向路径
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
     * 是否隐藏菜单
     */
    public Boolean getHidden() {
        return this.hidden;
    }

    /**
     * 请求地址 ID
     */
    public Long getApiId() {
        return this.apiId;
    }

    /**
     * 类型：1-菜单 2-按钮 3-外部链接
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
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 子路由节点
     */
    public List<MenuRouteResp> getChildren() {
        return this.children;
    }

    /**
     * 主键 id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 路由名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 父路由 ID
     */
    public void setParentId(final Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 链接或路径
     */
    public void setPath(final String path) {
        this.path = path;
    }

    /**
     * 重定向路径
     */
    public void setRedirect(final String redirect) {
        this.redirect = redirect;
    }

    /**
     * 组件名
     */
    public void setComponent(final String component) {
        this.component = component;
    }

    /**
     * 元信息
     */
    public void setMeta(final Map<String, Object> meta) {
        this.meta = meta;
    }

    /**
     * 图片地址
     */
    public void setIcon(final String icon) {
        this.icon = icon;
    }

    /**
     * 是否隐藏菜单
     */
    public void setHidden(final Boolean hidden) {
        this.hidden = hidden;
    }

    /**
     * 请求地址 ID
     */
    public void setApiId(final Long apiId) {
        this.apiId = apiId;
    }

    /**
     * 类型：1-菜单 2-按钮 3-外部链接
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 描述
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * 修改时间
     */
    public void setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 子路由节点
     */
    public void setChildren(final List<MenuRouteResp> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MenuRouteResp)) return false;
        final MenuRouteResp other = (MenuRouteResp) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$hidden = this.getHidden();
        final Object other$hidden = other.getHidden();
        if (this$hidden == null ? other$hidden != null : !this$hidden.equals(other$hidden)) return false;
        final Object this$apiId = this.getApiId();
        final Object other$apiId = other.getApiId();
        if (this$apiId == null ? other$apiId != null : !this$apiId.equals(other$apiId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$path = this.getPath();
        final Object other$path = other.getPath();
        if (this$path == null ? other$path != null : !this$path.equals(other$path)) return false;
        final Object this$redirect = this.getRedirect();
        final Object other$redirect = other.getRedirect();
        if (this$redirect == null ? other$redirect != null : !this$redirect.equals(other$redirect)) return false;
        final Object this$component = this.getComponent();
        final Object other$component = other.getComponent();
        if (this$component == null ? other$component != null : !this$component.equals(other$component)) return false;
        final Object this$meta = this.getMeta();
        final Object other$meta = other.getMeta();
        if (this$meta == null ? other$meta != null : !this$meta.equals(other$meta)) return false;
        final Object this$icon = this.getIcon();
        final Object other$icon = other.getIcon();
        if (this$icon == null ? other$icon != null : !this$icon.equals(other$icon)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof MenuRouteResp;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $hidden = this.getHidden();
        result = result * PRIME + ($hidden == null ? 43 : $hidden.hashCode());
        final Object $apiId = this.getApiId();
        result = result * PRIME + ($apiId == null ? 43 : $apiId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $path = this.getPath();
        result = result * PRIME + ($path == null ? 43 : $path.hashCode());
        final Object $redirect = this.getRedirect();
        result = result * PRIME + ($redirect == null ? 43 : $redirect.hashCode());
        final Object $component = this.getComponent();
        result = result * PRIME + ($component == null ? 43 : $component.hashCode());
        final Object $meta = this.getMeta();
        result = result * PRIME + ($meta == null ? 43 : $meta.hashCode());
        final Object $icon = this.getIcon();
        result = result * PRIME + ($icon == null ? 43 : $icon.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MenuRouteResp(id=" + this.getId() + ", name=" + this.getName() + ", parentId=" + this.getParentId() + ", path=" + this.getPath() + ", redirect=" + this.getRedirect() + ", component=" + this.getComponent() + ", meta=" + this.getMeta() + ", icon=" + this.getIcon() + ", hidden=" + this.getHidden() + ", apiId=" + this.getApiId() + ", type=" + this.getType() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", children=" + this.getChildren() + ")";
    }
}
