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
 * 用户表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_user")
public class SysUser extends Model<SysUser> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 姓名
     */
    @TableField("name")
    private String name;
    /**
     * 用户昵称
     */
    @TableField("nick_name")
    private String nickName;
    /**
     * 用户名
     */
    @TableField("username")
    private String username;
    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;
    /**
     * 邮箱
     */
    @TableField("email")
    private String email;
    /**
     * 头像
     */
    @TableField("avatar_file_id")
    private Long avatarFileId;
    /**
     * 1-男 2-女 3-..
     */
    @TableField("gender")
    private Integer gender;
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
     */
    public Integer getGender() {
        return this.gender;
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
    public SysUser setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 姓名
     * @return {@code this}.
     */
    public SysUser setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 用户昵称
     * @return {@code this}.
     */
    public SysUser setNickName(final String nickName) {
        this.nickName = nickName;
        return this;
    }

    /**
     * 用户名
     * @return {@code this}.
     */
    public SysUser setUsername(final String username) {
        this.username = username;
        return this;
    }

    /**
     * 手机号
     * @return {@code this}.
     */
    public SysUser setPhone(final String phone) {
        this.phone = phone;
        return this;
    }

    /**
     * 邮箱
     * @return {@code this}.
     */
    public SysUser setEmail(final String email) {
        this.email = email;
        return this;
    }

    /**
     * 头像
     * @return {@code this}.
     */
    public SysUser setAvatarFileId(final Long avatarFileId) {
        this.avatarFileId = avatarFileId;
        return this;
    }

    /**
     * 1-男 2-女 3-..
     * @return {@code this}.
     */
    public SysUser setGender(final Integer gender) {
        this.gender = gender;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysUser setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysUser setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysUser(id=" + this.getId() + ", name=" + this.getName() + ", nickName=" + this.getNickName() + ", username=" + this.getUsername() + ", phone=" + this.getPhone() + ", email=" + this.getEmail() + ", avatarFileId=" + this.getAvatarFileId() + ", gender=" + this.getGender() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
