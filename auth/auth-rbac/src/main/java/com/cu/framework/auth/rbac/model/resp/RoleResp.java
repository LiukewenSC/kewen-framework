package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色响应：角色基础字段加关联用户数
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class RoleResp {

    /** 角色 ID */
    private Long id;

    /** 角色名称 */
    private String name;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 关联用户数 */
    private Integer userCount;

    /**
     * 从角色实体转换详情响应基础字段
     *
     * @param role 角色实体
     * @return 详情响应
     */
    public static RoleResp from(SysRole role) {
        return BeanUtil.toBean(role, RoleResp.class);
    }
}
