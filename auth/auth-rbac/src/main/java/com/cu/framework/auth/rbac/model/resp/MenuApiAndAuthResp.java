package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import com.cu.framework.auth.rbac.mp.entity.SysMenuApi;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import lombok.Data;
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
@Data
public class MenuApiAndAuthResp implements TreeUtil.TreeBase<MenuApiAndAuthResp, Long> {

    /** 主键 id，按字符串输出 */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 请求 api 名称 */
    private String name;

    /** 请求路径 */
    private String path;

    /** 父菜单 ID */
    private Long parentId;

    /** 备注 */
    private String remark;

    /** 权限类型 */
    private Integer authType;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime updateTime;

    /** 是否删除 */
    private Boolean deleted;

    /** 子菜单节点 */
    protected List<MenuApiAndAuthResp> children;

    /** 该菜单挂载的权限集合体 */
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
}
