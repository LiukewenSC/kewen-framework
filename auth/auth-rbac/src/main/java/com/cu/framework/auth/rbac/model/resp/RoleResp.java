package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysRole;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 角色响应：角色基础字段加关联用户数与扩展字典值
 *
 * @author kewen
 * @since 2026-12-26
 */
public record RoleResp(
        Long id,
        String name,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        Integer userCount,
        Map<String, String> dicts) {

    /**
     * 从角色实体转换详情响应基础字段
     *
     * @param role 角色实体
     * @return 详情响应
     */
    public static RoleResp from(SysRole role) {
        return BeanUtil.toBean(role, RoleResp.class);
    }

    public RoleResp withUserCount(Integer userCount) {
        return new RoleResp(id, name, createTime, updateTime, userCount, dicts);
    }

    public RoleResp withDicts(Map<String, String> dicts) {
        return new RoleResp(id, name, createTime, updateTime, userCount, dicts);
    }
}
