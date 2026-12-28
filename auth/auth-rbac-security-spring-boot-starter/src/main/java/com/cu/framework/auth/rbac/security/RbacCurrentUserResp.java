package com.cu.framework.auth.rbac.security;

import com.cu.framework.authentication.model.SecurityUser;
import com.cu.framework.authentication.model.SecurityUserAuthority;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 当前登录用户接口的响应体：只暴露页面需要的身份字段，不包含密码或密码哈希。
 *
 * @author kewen
 * @since 2026-10-27
 */
public record RbacCurrentUserResp(
        Long id,
        String name,
        String nickName,
        String username,
        String phone,
        String email,
        Long avatarFileId,
        String gender,
        List<SecurityUserAuthority> authorities,
        LocalDateTime loginTime) {

    /**
     * 从统一认证主体投影出当前用户响应，不复制 password 字段
     *
     * @param user 当前认证主体
     * @return 当前用户响应
     */
    public static RbacCurrentUserResp of(SecurityUser user) {
        return new RbacCurrentUserResp(
                user.getId(),
                user.getName(),
                user.getNickName(),
                user.getUsername(),
                user.getPhone(),
                user.getEmail(),
                user.getAvatarFileId(),
                user.getGender(),
                user.getUserAuthorities(),
                user.getLoginTime());
    }
}
