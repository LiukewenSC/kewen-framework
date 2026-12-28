package com.cu.framework.auth.rbac.model.req;

import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import jakarta.validation.constraints.NotNull;

/**
 * 菜单保存请求：仅声明更新菜单接受的字段与权限集合体
 *
 * @param id         菜单 ID
 * @param name       菜单名称
 * @param path       请求路径（仅用于展示或校验，不在更新白名单内）
 * @param parentId   父菜单 ID
 * @param remark     备注
 * @param authType   权限类型：1-基于自身权限 2-基于父菜单权限
 * @param authObject 权限集合体
 * @author kewen
 * @since 2023-04-21
 */
public record MenuApiSaveReq(
        @NotNull(message = "菜单ID不能为空") Long id,
        String name,
        String path,
        Long parentId,
        String remark,
        Integer authType,
        @NotNull(message = "权限集合体不能为空") SimpleAuthObject authObject) {
}
