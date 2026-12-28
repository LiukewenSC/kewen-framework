package com.cu.framework.auth.core.menu;

import java.util.Objects;

/**
 * @author kewen
 * @since 2024-08-09
 */
public class MenuApiEntity<T> {
    /**
     * 菜单API主键ID，入库前由 MenuApiService#generateId 生成
     */
    T id;
    /**
     * 请求路径，菜单API的唯一标识，equals / hashCode 基于此字段
     */
    String path;
    /**
     * 菜单名称，方法级菜单为 控制器名>方法菜单名 形式
     */
    String name;
    /**
     * 上级菜单ID，根据 parentPath 对应的菜单取得，无上级时为根节点ID
     */
    T parentId;
    /**
     * 上级菜单路径，主要用于根据此路径来寻找父id
     */
    String parentPath;

    /**
     * 创建不带上级路径的菜单API实体
     * @param path 请求路径
     * @param name 菜单名称
     * @return 菜单API实体
     */
    public static MenuApiEntity of(String path, String name) {
        return of(path, name, null);
    }

    /**
     * 创建菜单API实体
     * @param path 请求路径
     * @param name 菜单名称
     * @param parentPath 上级菜单路径，可为 null
     * @return 菜单API实体
     */
    public static MenuApiEntity of(String path, String name, String parentPath) {
        MenuApiEntity apiEntity = new MenuApiEntity();
        apiEntity.setPath(path);
        apiEntity.setName(name);
        apiEntity.setParentPath(parentPath);
        return apiEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MenuApiEntity apiEntity = (MenuApiEntity) o;
        return Objects.equals(path, apiEntity.path);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(path);
    }
    public MenuApiEntity() {
    }

    /**
     * 菜单API主键ID，入库前由 MenuApiService#generateId 生成
     */
    public T getId() {
        return this.id;
    }

    /**
     * 请求路径，菜单API的唯一标识，equals / hashCode 基于此字段
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 菜单名称，方法级菜单为 控制器名>方法菜单名 形式
     */
    public String getName() {
        return this.name;
    }

    /**
     * 上级菜单ID，根据 parentPath 对应的菜单取得，无上级时为根节点ID
     */
    public T getParentId() {
        return this.parentId;
    }

    /**
     * 上级菜单路径，主要用于根据此路径来寻找父id
     */
    public String getParentPath() {
        return this.parentPath;
    }

    /**
     * 菜单API主键ID，入库前由 MenuApiService#generateId 生成
     * @return {@code this}.
     */
    public MenuApiEntity<T> setId(final T id) {
        this.id = id;
        return this;
    }

    /**
     * 请求路径，菜单API的唯一标识，equals / hashCode 基于此字段
     * @return {@code this}.
     */
    public MenuApiEntity<T> setPath(final String path) {
        this.path = path;
        return this;
    }

    /**
     * 菜单名称，方法级菜单为 控制器名>方法菜单名 形式
     * @return {@code this}.
     */
    public MenuApiEntity<T> setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 上级菜单ID，根据 parentPath 对应的菜单取得，无上级时为根节点ID
     * @return {@code this}.
     */
    public MenuApiEntity<T> setParentId(final T parentId) {
        this.parentId = parentId;
        return this;
    }

    /**
     * 上级菜单路径，主要用于根据此路径来寻找父id
     * @return {@code this}.
     */
    public MenuApiEntity<T> setParentPath(final String parentPath) {
        this.parentPath = parentPath;
        return this;
    }

    @Override
    public String toString() {
        return "MenuApiEntity(id=" + this.getId() + ", path=" + this.getPath() + ", name=" + this.getName() + ", parentId=" + this.getParentId() + ", parentPath=" + this.getParentPath() + ")";
    }
}
