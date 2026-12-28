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
 * 应用权限表
 * </p>
 *
 * @author kewen
 * @since 2024-07-29
 */
@TableName("sys_auth_data")
public class SysAuthData extends Model<SysAuthData> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 业务功能
     */
    @TableField("business_function")
    private String businessFunction;
    /**
     * 操作类型 unified modify delete 等,应用可以自定义操作名称
     */
    @TableField("operate")
    private String operate;
    /**
     * 数据ID 应用中业务的主键ID
     */
    @TableField("data_id")
    private Long dataId;
    /**
     * 权限字符串
     */
    @TableField("authority")
    private String authority;
    /**
     * 权限描述
     */
    @TableField("description")
    private String description;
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
     * 主键ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 业务功能
     */
    public String getBusinessFunction() {
        return this.businessFunction;
    }

    /**
     * 操作类型 unified modify delete 等,应用可以自定义操作名称
     */
    public String getOperate() {
        return this.operate;
    }

    /**
     * 数据ID 应用中业务的主键ID
     */
    public Long getDataId() {
        return this.dataId;
    }

    /**
     * 权限字符串
     */
    public String getAuthority() {
        return this.authority;
    }

    /**
     * 权限描述
     */
    public String getDescription() {
        return this.description;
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
     * 主键ID
     * @return {@code this}.
     */
    public SysAuthData setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 业务功能
     * @return {@code this}.
     */
    public SysAuthData setBusinessFunction(final String businessFunction) {
        this.businessFunction = businessFunction;
        return this;
    }

    /**
     * 操作类型 unified modify delete 等,应用可以自定义操作名称
     * @return {@code this}.
     */
    public SysAuthData setOperate(final String operate) {
        this.operate = operate;
        return this;
    }

    /**
     * 数据ID 应用中业务的主键ID
     * @return {@code this}.
     */
    public SysAuthData setDataId(final Long dataId) {
        this.dataId = dataId;
        return this;
    }

    /**
     * 权限字符串
     * @return {@code this}.
     */
    public SysAuthData setAuthority(final String authority) {
        this.authority = authority;
        return this;
    }

    /**
     * 权限描述
     * @return {@code this}.
     */
    public SysAuthData setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysAuthData setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysAuthData setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysAuthData(id=" + this.getId() + ", businessFunction=" + this.getBusinessFunction() + ", operate=" + this.getOperate() + ", dataId=" + this.getDataId() + ", authority=" + this.getAuthority() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
