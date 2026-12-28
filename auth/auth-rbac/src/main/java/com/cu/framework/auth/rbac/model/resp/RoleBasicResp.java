package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色轻量响应：仅包含角色基础字段，用于列表、分页及用户详情中的角色摘要
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class RoleBasicResp {

    /** 角色 ID */
    private Long id;

    /** 角色名称 */
    private String name;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /**
     * 从角色实体转换轻量响应
     *
     * @param role 角色实体
     * @return 轻量响应
     */
    public static RoleBasicResp from(SysRole role) {
        return BeanUtil.toBean(role, RoleBasicResp.class);
    }
}
