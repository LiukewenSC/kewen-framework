package com.cu.framework.sample.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

/**
 * 示例业务数据，只用于演示数据范围与行级数据操作权限。
 *
 * @author kewen
 * @since 2026-10-30
 */
@TableName("security_sample_business")
public class SampleBusiness {
    /**
     * 主键，数据库自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 名称
     */
    @TableField("name")
    private String name;
    /**
     * 描述
     */
    @TableField("description")
    private String description;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
    /**
     * 逻辑删除标记
     */
    @TableField("is_deleted")
    private Boolean deleted;

    /**
     * 主键，数据库自增
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 描述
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
     * 更新时间
     */
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除标记
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键，数据库自增
     * @return {@code this}.
     */
    public SampleBusiness setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 名称
     * @return {@code this}.
     */
    public SampleBusiness setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 描述
     * @return {@code this}.
     */
    public SampleBusiness setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SampleBusiness setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 更新时间
     * @return {@code this}.
     */
    public SampleBusiness setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    /**
     * 逻辑删除标记
     * @return {@code this}.
     */
    public SampleBusiness setDeleted(final Boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    @Override
    public String toString() {
        return "SampleBusiness(id=" + this.getId() + ", name=" + this.getName() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
