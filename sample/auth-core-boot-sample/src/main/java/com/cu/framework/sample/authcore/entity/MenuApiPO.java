package com.cu.framework.sample.authcore.entity;

/**
 * 示例业务表 demo_menu_api 的行，也是示例自己实现的 MenuApiService 的存储载体
 *
 * @author kewen
 * @since 2026-10-20
 */
public class MenuApiPO {
    /**
     * 主键，由示例用雪花算法生成
     */
    private Long id;
    /**
     * 请求路径，菜单行的唯一标识
     */
    private String path;
    /**
     * 菜单显示名称
     */
    private String name;
    /**
     * 父节点ID，根为 0
     */
    private Long parentId;
    /**
     * 备注，供使用者手工改写以验证启动过程不覆写已有行
     */
    private String remark;
    public MenuApiPO() {
    }

    /**
     * 主键，由示例用雪花算法生成
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 请求路径，菜单行的唯一标识
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 菜单显示名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 父节点ID，根为 0
     */
    public Long getParentId() {
        return this.parentId;
    }

    /**
     * 备注，供使用者手工改写以验证启动过程不覆写已有行
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 主键，由示例用雪花算法生成
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 请求路径，菜单行的唯一标识
     */
    public void setPath(final String path) {
        this.path = path;
    }

    /**
     * 菜单显示名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 父节点ID，根为 0
     */
    public void setParentId(final Long parentId) {
        this.parentId = parentId;
    }

    /**
     * 备注，供使用者手工改写以验证启动过程不覆写已有行
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MenuApiPO)) return false;
        final MenuApiPO other = (MenuApiPO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$path = this.getPath();
        final Object other$path = other.getPath();
        if (this$path == null ? other$path != null : !this$path.equals(other$path)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof MenuApiPO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $path = this.getPath();
        result = result * PRIME + ($path == null ? 43 : $path.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MenuApiPO(id=" + this.getId() + ", path=" + this.getPath() + ", name=" + this.getName() + ", parentId=" + this.getParentId() + ", remark=" + this.getRemark() + ")";
    }
}
