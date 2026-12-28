package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysMenuApi;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.basic.utils.TreeUtil;
import lombok.Data;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜单 API 响应对象
 *
 * @author kewen
 * @since 2022-12-01
 */
@Data
public class MenuApiResp implements TreeUtil.TreeBase<MenuApiResp, Long> {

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
    protected List<MenuApiResp> children;

    /**
     * 转换为 SysMenuApi 实体
     *
     * @return 菜单 API 实体
     */
    public SysMenuApi toSysMenuRequest() {
        return BeanUtil.toBean(this, SysMenuApi.class);
    }
}
