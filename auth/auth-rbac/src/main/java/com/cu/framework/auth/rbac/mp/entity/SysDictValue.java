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
 * 数据字典值表
 * </p>
 *
 * @author kewen
 * @since 2026-12-29
 */
@TableName("sys_dict_value")
public class SysDictValue extends Model<SysDictValue> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 字典定义id
     */
    @TableField("dict_id")
    private Long dictId;
    /**
     * 目标对象id
     */
    @TableField("target_id")
    private Long targetId;
    /**
     * 文本值
     */
    @TableField("target_value")
    private String targetValue;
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
     * 字典定义id
     */
    public Long getDictId() {
        return this.dictId;
    }

    /**
     * 目标对象id
     */
    public Long getTargetId() {
        return this.targetId;
    }

    /**
     * 文本值
     */
    public String getTargetValue() {
        return this.targetValue;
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
    public SysDictValue setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 字典定义id
     * @return {@code this}.
     */
    public SysDictValue setDictId(final Long dictId) {
        this.dictId = dictId;
        return this;
    }

    /**
     * 目标对象id
     * @return {@code this}.
     */
    public SysDictValue setTargetId(final Long targetId) {
        this.targetId = targetId;
        return this;
    }

    /**
     * 文本值
     * @return {@code this}.
     */
    public SysDictValue setTargetValue(final String targetValue) {
        this.targetValue = targetValue;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysDictValue setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysDictValue setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysDictValue(id=" + this.getId() + ", dictId=" + this.getDictId() + ", targetId=" + this.getTargetId()
                + ", targetValue=" + this.getTargetValue() + ", createTime=" + this.getCreateTime()
                + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
