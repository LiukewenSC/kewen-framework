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
 * 数据字典定义表
 * </p>
 *
 * @author kewen
 * @since 2026-12-29
 */
@TableName("sys_dict_define")
public class SysDictDefine extends Model<SysDictDefine> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 字典类型 USER/DEPT/ROLE
     */
    @TableField("type")
    private String type;
    /**
     * 字典编码
     */
    @TableField("code")
    private String code;
    /**
     * 字典名称
     */
    @TableField("name")
    private String name;
    /**
     * 值类型，目前仅支持 TEXT
     */
    @TableField("value_type")
    private String valueType;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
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
     * 字典类型 USER/DEPT/ROLE
     */
    public String getType() {
        return this.type;
    }

    /**
     * 字典编码
     */
    public String getCode() {
        return this.code;
    }

    /**
     * 字典名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 值类型，目前仅支持 TEXT
     */
    public String getValueType() {
        return this.valueType;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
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
    public SysDictDefine setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 字典类型 USER/DEPT/ROLE
     * @return {@code this}.
     */
    public SysDictDefine setType(final String type) {
        this.type = type;
        return this;
    }

    /**
     * 字典编码
     * @return {@code this}.
     */
    public SysDictDefine setCode(final String code) {
        this.code = code;
        return this;
    }

    /**
     * 字典名称
     * @return {@code this}.
     */
    public SysDictDefine setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 值类型，目前仅支持 TEXT
     * @return {@code this}.
     */
    public SysDictDefine setValueType(final String valueType) {
        this.valueType = valueType;
        return this;
    }

    /**
     * 备注
     * @return {@code this}.
     */
    public SysDictDefine setRemark(final String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysDictDefine setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysDictDefine setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysDictDefine(id=" + this.getId() + ", type=" + this.getType() + ", code=" + this.getCode()
                + ", name=" + this.getName() + ", valueType=" + this.getValueType() + ", remark=" + this.getRemark()
                + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
