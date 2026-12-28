package com.cu.framework.auth.sample.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author kewen
 * @since 2023-12-26
 */
@TableName("testauth_annotation_business")
public class TestauthAnnotationBusiness extends Model<TestauthAnnotationBusiness> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键，数据库自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 名称
     */
    @TableField("name")
    private String name;
    /**
     * 描述信息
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
    @TableField("is_deleted")
    private Boolean deleted;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键，数据库自增
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 描述信息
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
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键，数据库自增
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setId(final Integer id) {
        this.id = id;
        return this;
    }

    /**
     * 名称
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 描述信息
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 更新时间
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    /**
     * @return {@code this}.
     */
    public TestauthAnnotationBusiness setDeleted(final Boolean deleted) {
        this.deleted = deleted;
        return this;
    }

    @Override
    public String toString() {
        return "TestauthAnnotationBusiness(id=" + this.getId() + ", name=" + this.getName() + ", description=" + this.getDescription() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
