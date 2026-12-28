package com.cu.framework.auth.rbac.model.req;

import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 菜单保存请求：仅声明更新菜单接受的字段与权限集合体
 *
 * @author kewen
 * @since 2023-04-21
 */
@Data
public class MenuApiSaveReq {

    /** 菜单 ID */
    @NotNull(message = "菜单ID不能为空")
    private Long id;

    /** 菜单名称 */
    private String name;

    /** 请求路径（仅用于展示或校验，不在更新白名单内） */
    private String path;

    /** 父菜单 ID */
    private Long parentId;

    /** 备注 */
    private String remark;

    /** 权限类型：1-基于自身权限 2-基于父菜单权限 */
    private Integer authType;

    /** 权限集合体 */
    @NotNull(message = "权限集合体不能为空")
    private SimpleAuthObject authObject;
}
