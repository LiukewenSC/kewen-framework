package com.cu.framework.authentication.response;

import com.cu.framework.authentication.model.SecurityUser;
import com.cu.framework.authentication.model.SecurityUserAuthority;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * 登录成功响应体
 *
 * @param token         会话 token，取值为当前 Session ID
 * @param name          姓名
 * @param nickName      用户昵称
 * @param username      用户名
 * @param phone         手机号
 * @param email         邮箱
 * @param avatarFileId  头像文件 ID
 * @param password      密码（响应中始终为空）
 * @param gender        1-男 2-女 3-..
 * @param authorities   权限集合
 * @param loginTime     本次登录时间
 * @author kewen
 * @since 2026-02-22
 */
public record LoginSuccessResult(
        String token,
        String name,
        String nickName,
        String username,
        String phone,
        String email,
        Long avatarFileId,
        String password,
        String gender,
        Collection<SecurityUserAuthority> authorities,
        LocalDateTime loginTime) {

    /**
     * 由统一认证主体投影出登录成功响应体，不含密码；token 与 loginTime 沿用主体上的值
     *
     * @param securityUser 当前认证主体
     * @return 登录成功响应体
     */
    public static LoginSuccessResult of(SecurityUser securityUser) {
        return of(securityUser, null, securityUser.getLoginTime());
    }

    /**
     * 按指定会话标识与登录时间构造登录成功响应体
     *
     * @param securityUser 当前认证主体
     * @param token        会话 token
     * @param loginTime    登录时间
     * @return 登录成功响应体
     */
    public static LoginSuccessResult of(SecurityUser securityUser, String token, LocalDateTime loginTime) {
        return new LoginSuccessResult(
                token,
                securityUser.getName(),
                securityUser.getNickName(),
                securityUser.getUsername(),
                securityUser.getPhone(),
                securityUser.getEmail(),
                securityUser.getAvatarFileId(),
                null,
                securityUser.getGender(),
                securityUser.getUserAuthorities(),
                loginTime);
    }
}
