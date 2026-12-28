package com.cu.framework.authentication.model;

import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 安全用户模型，Spring Security UserDetails 的实现，同时实现 CurrentUser 与 AuthenticatedPrincipal；
 * 承载当前登录用户的基本信息、账号状态（启用/锁定/凭证过期）与权限对象，供认证与用户上下文使用
 * @author kewen
 * @since 2026-02-12
 */
public class SecurityUser implements UserDetails, AuthenticatedPrincipal, Serializable {
    @Serial
    private static final long serialVersionUID = 5276930894128725384L;
    private String token;
    /**
     * 主键id
     */
    private Long id;
    /**
     * 姓名
     */
    private String name;
    /**
     * 用户昵称
     */
    private String nickName;
    /**
     * 用户名
     */
    private String username;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 头像
     */
    private Long avatarFileId;
    /**
     * 密码
     */
    private String password;
    /**
     * 1-男 2-女 3-..
     * <p>String 而非 Integer：单点登录的子类型要实现 {@code OidcUser}，
     * 而该接口的父接口 StandardClaimAccessor 提供了 {@code String getGender()}，
     * 同名方法返回类型不同会导致无法继承本类
     */
    private String gender;
    /**
     * 权限集合
     */
    private List<SecurityUserAuthority> userAuthorities;
    /**
     * 本次登录时间
     */
    private LocalDateTime loginTime;
    /**
     * 凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定
     */
    private LocalDateTime passwordExpiredTime;
    /**
     * 账号锁定截止时间，为空或早于当前时间则为不锁定
     */
    private LocalDateTime accountLockedDeadline;
    /**
     * 账号是否启用
     */
    private Boolean enabled;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 判断给定时间点是否未到期：为 null（表示不设限）或晚于当前时间视为未到期
     * @param localDateTime 到期时间点
     * @return 未到期返回 true
     */
    private boolean nonExpired(LocalDateTime localDateTime) {
        return localDateTime == null || LocalDateTime.now().isBefore(localDateTime);
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * 账号是否未过期：本实现不做账号过期控制，恒返回 true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 账号是否未锁定：锁定截止时间 accountLockedDeadline 为空或晚于当前时间即为未锁定
     */
    @Override
    public boolean isAccountNonLocked() {
        return nonExpired(this.accountLockedDeadline);
    }

    /**
     * 凭证是否未过期：密码过期时间 passwordExpiredTime 为空或晚于当前时间即为未过期
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return nonExpired(this.passwordExpiredTime);
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Spring Security 需要的授权集合
     * @return 授权集合，userAuthorities 未设置时返回空集合
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return userAuthorities == null ? Collections.emptyList() : userAuthorities;
    }
    public SecurityUser() {
    }
    public String getToken() {
        return this.token;
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 姓名
     */
    public String getName() {
        return this.name;
    }

    /**
     * 用户昵称
     */
    public String getNickName() {
        return this.nickName;
    }

    /**
     * 用户名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 手机号
     */
    public String getPhone() {
        return this.phone;
    }

    /**
     * 邮箱
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 头像
     */
    public Long getAvatarFileId() {
        return this.avatarFileId;
    }

    /**
     * 1-男 2-女 3-..
     * <p>String 而非 Integer：单点登录的子类型要实现 {@code OidcUser}，
     * 而该接口的父接口 StandardClaimAccessor 提供了 {@code String getGender()}，
     * 同名方法返回类型不同会导致无法继承本类
     */
    public String getGender() {
        return this.gender;
    }

    /**
     * 权限集合
     */
    public List<SecurityUserAuthority> getUserAuthorities() {
        return this.userAuthorities;
    }

    /**
     * 本次登录时间
     */
    public LocalDateTime getLoginTime() {
        return this.loginTime;
    }

    /**
     * 凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定
     */
    public LocalDateTime getPasswordExpiredTime() {
        return this.passwordExpiredTime;
    }

    /**
     * 账号锁定截止时间，为空或早于当前时间则为不锁定
     */
    public LocalDateTime getAccountLockedDeadline() {
        return this.accountLockedDeadline;
    }

    /**
     * 账号是否启用
     */
    public Boolean getEnabled() {
        return this.enabled;
    }

    /**
     * 创建时间
     */
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    /**
     * @return {@code this}.
     */
    public SecurityUser setToken(final String token) {
        this.token = token;
        return this;
    }

    /**
     * 主键id
     * @return {@code this}.
     */
    public SecurityUser setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 姓名
     * @return {@code this}.
     */
    public SecurityUser setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 用户昵称
     * @return {@code this}.
     */
    public SecurityUser setNickName(final String nickName) {
        this.nickName = nickName;
        return this;
    }

    /**
     * 用户名
     * @return {@code this}.
     */
    public SecurityUser setUsername(final String username) {
        this.username = username;
        return this;
    }

    /**
     * 手机号
     * @return {@code this}.
     */
    public SecurityUser setPhone(final String phone) {
        this.phone = phone;
        return this;
    }

    /**
     * 邮箱
     * @return {@code this}.
     */
    public SecurityUser setEmail(final String email) {
        this.email = email;
        return this;
    }

    /**
     * 头像
     * @return {@code this}.
     */
    public SecurityUser setAvatarFileId(final Long avatarFileId) {
        this.avatarFileId = avatarFileId;
        return this;
    }

    /**
     * 密码
     * @return {@code this}.
     */
    public SecurityUser setPassword(final String password) {
        this.password = password;
        return this;
    }

    /**
     * 1-男 2-女 3-..
     * <p>String 而非 Integer：单点登录的子类型要实现 {@code OidcUser}，
     * 而该接口的父接口 StandardClaimAccessor 提供了 {@code String getGender()}，
     * 同名方法返回类型不同会导致无法继承本类
     * @return {@code this}.
     */
    public SecurityUser setGender(final String gender) {
        this.gender = gender;
        return this;
    }

    /**
     * 权限集合
     * @return {@code this}.
     */
    public SecurityUser setUserAuthorities(final List<SecurityUserAuthority> userAuthorities) {
        this.userAuthorities = userAuthorities;
        return this;
    }

    /**
     * 本次登录时间
     * @return {@code this}.
     */
    public SecurityUser setLoginTime(final LocalDateTime loginTime) {
        this.loginTime = loginTime;
        return this;
    }

    /**
     * 凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定
     * @return {@code this}.
     */
    public SecurityUser setPasswordExpiredTime(final LocalDateTime passwordExpiredTime) {
        this.passwordExpiredTime = passwordExpiredTime;
        return this;
    }

    /**
     * 账号锁定截止时间，为空或早于当前时间则为不锁定
     * @return {@code this}.
     */
    public SecurityUser setAccountLockedDeadline(final LocalDateTime accountLockedDeadline) {
        this.accountLockedDeadline = accountLockedDeadline;
        return this;
    }

    /**
     * 账号是否启用
     * @return {@code this}.
     */
    public SecurityUser setEnabled(final Boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SecurityUser setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SecurityUser setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SecurityUser)) return false;
        final SecurityUser other = (SecurityUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$avatarFileId = this.getAvatarFileId();
        final Object other$avatarFileId = other.getAvatarFileId();
        if (this$avatarFileId == null ? other$avatarFileId != null : !this$avatarFileId.equals(other$avatarFileId)) return false;
        final Object this$enabled = this.getEnabled();
        final Object other$enabled = other.getEnabled();
        if (this$enabled == null ? other$enabled != null : !this$enabled.equals(other$enabled)) return false;
        final Object this$token = this.getToken();
        final Object other$token = other.getToken();
        if (this$token == null ? other$token != null : !this$token.equals(other$token)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$nickName = this.getNickName();
        final Object other$nickName = other.getNickName();
        if (this$nickName == null ? other$nickName != null : !this$nickName.equals(other$nickName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$phone = this.getPhone();
        final Object other$phone = other.getPhone();
        if (this$phone == null ? other$phone != null : !this$phone.equals(other$phone)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$userAuthorities = this.getUserAuthorities();
        final Object other$userAuthorities = other.getUserAuthorities();
        if (this$userAuthorities == null ? other$userAuthorities != null : !this$userAuthorities.equals(other$userAuthorities)) return false;
        final Object this$loginTime = this.getLoginTime();
        final Object other$loginTime = other.getLoginTime();
        if (this$loginTime == null ? other$loginTime != null : !this$loginTime.equals(other$loginTime)) return false;
        final Object this$passwordExpiredTime = this.getPasswordExpiredTime();
        final Object other$passwordExpiredTime = other.getPasswordExpiredTime();
        if (this$passwordExpiredTime == null ? other$passwordExpiredTime != null : !this$passwordExpiredTime.equals(other$passwordExpiredTime)) return false;
        final Object this$accountLockedDeadline = this.getAccountLockedDeadline();
        final Object other$accountLockedDeadline = other.getAccountLockedDeadline();
        if (this$accountLockedDeadline == null ? other$accountLockedDeadline != null : !this$accountLockedDeadline.equals(other$accountLockedDeadline)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SecurityUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $avatarFileId = this.getAvatarFileId();
        result = result * PRIME + ($avatarFileId == null ? 43 : $avatarFileId.hashCode());
        final Object $enabled = this.getEnabled();
        result = result * PRIME + ($enabled == null ? 43 : $enabled.hashCode());
        final Object $token = this.getToken();
        result = result * PRIME + ($token == null ? 43 : $token.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $nickName = this.getNickName();
        result = result * PRIME + ($nickName == null ? 43 : $nickName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $phone = this.getPhone();
        result = result * PRIME + ($phone == null ? 43 : $phone.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $userAuthorities = this.getUserAuthorities();
        result = result * PRIME + ($userAuthorities == null ? 43 : $userAuthorities.hashCode());
        final Object $loginTime = this.getLoginTime();
        result = result * PRIME + ($loginTime == null ? 43 : $loginTime.hashCode());
        final Object $passwordExpiredTime = this.getPasswordExpiredTime();
        result = result * PRIME + ($passwordExpiredTime == null ? 43 : $passwordExpiredTime.hashCode());
        final Object $accountLockedDeadline = this.getAccountLockedDeadline();
        result = result * PRIME + ($accountLockedDeadline == null ? 43 : $accountLockedDeadline.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SecurityUser(id=" + this.getId() + ", name=" + this.getName() + ", nickName=" + this.getNickName() + ", username=" + this.getUsername() + ", phone=" + this.getPhone() + ", email=" + this.getEmail() + ", avatarFileId=" + this.getAvatarFileId() + ", gender=" + this.getGender() + ", userAuthorities=" + this.getUserAuthorities() + ", loginTime=" + this.getLoginTime() + ", passwordExpiredTime=" + this.getPasswordExpiredTime() + ", accountLockedDeadline=" + this.getAccountLockedDeadline() + ", enabled=" + this.getEnabled() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
