package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;

/**
 * 用户轻量响应：仅包含用户基础字段，用于列表与分页接口
 *
 * @author kewen
 * @since 2026-12-26
 */
public record UserBasicResp(
        Long id,
        String name,
        String nickName,
        String username,
        String phone,
        String email,
        Long avatarFileId,
        Integer gender,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    /**
     * 从用户实体转换轻量响应
     *
     * @param user 用户实体
     * @return 轻量响应
     */
    public static UserBasicResp from(SysUser user) {
        return BeanUtil.toBean(user, UserBasicResp.class);
    }
}
