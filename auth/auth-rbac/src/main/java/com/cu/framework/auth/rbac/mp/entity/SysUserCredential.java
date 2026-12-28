package com.cu.framework.auth.rbac.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户凭证表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_user_credential")
public class SysUserCredential extends Model<SysUserCredential> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 用户表的id
     */
    @TableField("user_id")
    private Long userId;
    /**
     * 用户密码,可以为空，为拓展免密登录做准备
     */
    @TableField("password")
    private String password;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定
     */
    @TableField("password_expired_time")
    private LocalDateTime passwordExpiredTime;
    /**
     * 账号锁定截止时间，为空或早于当前时间则为不锁定
     */
    @TableField("account_locked_deadline")
    private LocalDateTime accountLockedDeadline;
    /**
     * 账号是否启用
     */
    @TableField("enabled")
    private Boolean enabled;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 用户表的id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 用户密码,可以为空，为拓展免密登录做准备
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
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
     * 主键id
     * @return {@code this}.
     */
    public SysUserCredential setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 用户表的id
     * @return {@code this}.
     */
    public SysUserCredential setUserId(final Long userId) {
        this.userId = userId;
        return this;
    }

    /**
     * 用户密码,可以为空，为拓展免密登录做准备
     * @return {@code this}.
     */
    public SysUserCredential setPassword(final String password) {
        this.password = password;
        return this;
    }

    /**
     * 备注
     * @return {@code this}.
     */
    public SysUserCredential setRemark(final String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 凭证过期时间 每次修改密码应修改过期时间 ， 为空表示系统无过期时间设定
     * @return {@code this}.
     */
    public SysUserCredential setPasswordExpiredTime(final LocalDateTime passwordExpiredTime) {
        this.passwordExpiredTime = passwordExpiredTime;
        return this;
    }

    /**
     * 账号锁定截止时间，为空或早于当前时间则为不锁定
     * @return {@code this}.
     */
    public SysUserCredential setAccountLockedDeadline(final LocalDateTime accountLockedDeadline) {
        this.accountLockedDeadline = accountLockedDeadline;
        return this;
    }

    /**
     * 账号是否启用
     * @return {@code this}.
     */
    public SysUserCredential setEnabled(final Boolean enabled) {
        this.enabled = enabled;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysUserCredential setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysUserCredential setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysUserCredential(id=" + this.getId() + ", userId=" + this.getUserId() + ", remark=" + this.getRemark() + ", passwordExpiredTime=" + this.getPasswordExpiredTime() + ", accountLockedDeadline=" + this.getAccountLockedDeadline() + ", enabled=" + this.getEnabled() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
