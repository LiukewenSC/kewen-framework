package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import com.cu.framework.auth.rbac.mp.entity.SysMenuApi;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;
import java.time.LocalDateTime;
import java.util.List;

/**
 * API 菜单及其权限集合体的响应对象，携带树形子节点与菜单权限对象
 *
 * @author kewen
 * @since 2026-02-12
 */
public class MenuApiAndAuthResp implements TreeUtil.TreeBase<MenuApiAndAuthResp, Long> {
    /**
     * 主键 id，按字符串输出
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 请求 api 名称
     */
    private String name;
    /**
     * 请求路径
     */
    private String path;
    /**
     * 父菜单 ID
     */
    private Long parentId;
    /**
     * 备注
     */
    private String remark;
    /**
     * 权限类型
     */
    private Integer authType;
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
     * 子菜单节点
     */
    protected List<MenuApiAndAuthResp> children;
    /**
     * 该菜单挂载的权限集合体
     */
    private SimpleAuthObject authObject;

    /**
     * 从 SysMenuApi 实体转换为响应对象
     *
     * @param sysMenuRequest 菜单 API 实体
     * @return 响应对象
     */
    public static MenuApiAndAuthResp of(SysMenuApi sysMenuRequest) {
        return BeanUtil.toBean(sysMenuRequest, MenuApiAndAuthResp.class);
    }
    public MenuApiAndAuthResp() {
    }

    /**
     * 主键 id，按字符串输出
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 请求 api 名称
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
     * 父菜单 ID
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
     * 权限类型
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
     * 是否删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 子菜单节点
     */
    public List<MenuApiAndAuthResp> getChildren() {
        return this.children;
    }

    /**
     * 该菜单挂载的权限集合体
     */
    public SimpleAuthObject getAuthObject() {
        return this.authObject;
    }

    /**
     * 主键 id，按字符串输出
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 请求 api 名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 请求路径
     */
    public void setPath(final String path) {
        this.path = path;
    }

    /**
     * 父菜单 ID
     */
    public void setParentId(final Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 备注
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 权限类型
     */
    public void setAuthType(final Integer authType) {
        this.authType = authType;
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
     * 子菜单节点
     */
    public void setChildren(final List<MenuApiAndAuthResp> children) {
        this.children = children;
    }

    /**
     * 该菜单挂载的权限集合体
     */
    public void setAuthObject(final SimpleAuthObject authObject) {
        this.authObject = authObject;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MenuApiAndAuthResp)) return false;
        final MenuApiAndAuthResp other = (MenuApiAndAuthResp) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$authType = this.getAuthType();
        final Object other$authType = other.getAuthType();
        if (this$authType == null ? other$authType != null : !this$authType.equals(other$authType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$path = this.getPath();
        final Object other$path = other.getPath();
        if (this$path == null ? other$path != null : !this$path.equals(other$path)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        final Object this$authObject = this.getAuthObject();
        final Object other$authObject = other.getAuthObject();
        if (this$authObject == null ? other$authObject != null : !this$authObject.equals(other$authObject)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof MenuApiAndAuthResp;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $authType = this.getAuthType();
        result = result * PRIME + ($authType == null ? 43 : $authType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $path = this.getPath();
        result = result * PRIME + ($path == null ? 43 : $path.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        final Object $authObject = this.getAuthObject();
        result = result * PRIME + ($authObject == null ? 43 : $authObject.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MenuApiAndAuthResp(id=" + this.getId() + ", name=" + this.getName() + ", path=" + this.getPath() + ", parentId=" + this.getParentId() + ", remark=" + this.getRemark() + ", authType=" + this.getAuthType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", children=" + this.getChildren() + ", authObject=" + this.getAuthObject() + ")";
    }
}
