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
     * 值类型 TEXT/NUMBER/LIST/BOOLEAN
     */
    @TableField("value_type")
    private String valueType;
    /**
     * TEXT 最大明文长度
     */
    @TableField("max_length")
    private Integer maxLength;
    /**
     * NUMBER 最大十进制值（规范化字符串）
     */
    @TableField("max_value")
    private String maxValue;
    /**
     * LIST 选项 JSON 数组 [{value,label}]
     */
    @TableField("list_options")
    private String listOptions;
    /**
     * 是否落库加密
     */
    @TableField("storage_encrypted")
    private Boolean storageEncrypted;
    /**
     * 是否展示加密
     */
    @TableField("display_encrypted")
    private Boolean displayEncrypted;
    /**
     * 展示脱敏规则 JSON {type,prefix,suffix}
     */
    @TableField("mask_config")
    private String maskConfig;
    /**
     * 默认值（存储加密定义存密文）
     */
    @TableField("default_value")
    private String defaultValue;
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
     * 值类型 TEXT/NUMBER/LIST/BOOLEAN
     */
    public String getValueType() {
        return this.valueType;
    }

    /**
     * TEXT 最大明文长度
     */
    public Integer getMaxLength() {
        return this.maxLength;
    }

    /**
     * NUMBER 最大十进制值（规范化字符串）
     */
    public String getMaxValue() {
        return this.maxValue;
    }

    /**
     * LIST 选项 JSON 数组 [{value,label}]
     */
    public String getListOptions() {
        return this.listOptions;
    }

    /**
     * 是否落库加密
     */
    public Boolean getStorageEncrypted() {
        return this.storageEncrypted;
    }

    /**
     * 是否展示加密
     */
    public Boolean getDisplayEncrypted() {
        return this.displayEncrypted;
    }

    /**
     * 展示脱敏规则 JSON {type,prefix,suffix}
     */
    public String getMaskConfig() {
        return this.maskConfig;
    }

    /**
     * 默认值（存储加密定义存密文）
     */
    public String getDefaultValue() {
        return this.defaultValue;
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
     */
    public SysDictDefine setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 字典类型 USER/DEPT/ROLE
     */
    public SysDictDefine setType(final String type) {
        this.type = type;
        return this;
    }

    /**
     * 字典编码
     */
    public SysDictDefine setCode(final String code) {
        this.code = code;
        return this;
    }

    /**
     * 字典名称
     */
    public SysDictDefine setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 值类型 TEXT/NUMBER/LIST/BOOLEAN
     */
    public SysDictDefine setValueType(final String valueType) {
        this.valueType = valueType;
        return this;
    }

    /**
     * TEXT 最大明文长度
     */
    public SysDictDefine setMaxLength(final Integer maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    /**
     * NUMBER 最大十进制值（规范化字符串）
     */
    public SysDictDefine setMaxValue(final String maxValue) {
        this.maxValue = maxValue;
        return this;
    }

    /**
     * LIST 选项 JSON 数组 [{value,label}]
     */
    public SysDictDefine setListOptions(final String listOptions) {
        this.listOptions = listOptions;
        return this;
    }

    /**
     * 是否落库加密
     */
    public SysDictDefine setStorageEncrypted(final Boolean storageEncrypted) {
        this.storageEncrypted = storageEncrypted;
        return this;
    }

    /**
     * 是否展示加密
     */
    public SysDictDefine setDisplayEncrypted(final Boolean displayEncrypted) {
        this.displayEncrypted = displayEncrypted;
        return this;
    }

    /**
     * 展示脱敏规则 JSON {type,prefix,suffix}
     */
    public SysDictDefine setMaskConfig(final String maskConfig) {
        this.maskConfig = maskConfig;
        return this;
    }

    /**
     * 默认值（存储加密定义存密文）
     */
    public SysDictDefine setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    /**
     * 备注
     */
    public SysDictDefine setRemark(final String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 创建时间
     */
    public SysDictDefine setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     */
    public SysDictDefine setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysDictDefine(id=" + this.getId() + ", type=" + this.getType() + ", code=" + this.getCode()
                + ", name=" + this.getName() + ", valueType=" + this.getValueType()
                + ", maxLength=" + this.getMaxLength() + ", maxValue=" + this.getMaxValue()
                + ", listOptions=" + this.getListOptions()
                + ", storageEncrypted=" + this.getStorageEncrypted()
                + ", displayEncrypted=" + this.getDisplayEncrypted()
                + ", maskConfig=" + this.getMaskConfig()
                + ", defaultValue=" + this.getDefaultValue() + ", remark=" + this.getRemark()
                + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
