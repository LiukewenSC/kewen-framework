package com.cu.framework.sample.mp.entity;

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
 * @since 2024-08-06
 */
@TableName("security_sample_meeting_room")
public class MeetingRoom extends Model<MeetingRoom> {
    private static final long serialVersionUID = 1L;
    /**
     * 会议室主键，数据库自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 会议室名字
     */
    @TableField("name")
    private String name;
    /**
     * 会议室容纳人数
     */
    @TableField("user_count")
    private Integer userCount;
    /**
     * 位置
     */
    @TableField("place")
    private String place;
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    /**
     * 是否有电视屏幕
     */
    @TableField("is_video")
    private Integer isVideo;
    /**
     * 是否有投影仪
     */
    @TableField("is_projector")
    private Integer isProjector;
    /**
     * 是否有座机电话
     */
    @TableField("is_phone")
    private Integer isPhone;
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

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 会议室主键，数据库自增
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 会议室名字
     */
    public String getName() {
        return this.name;
    }

    /**
     * 会议室容纳人数
     */
    public Integer getUserCount() {
        return this.userCount;
    }

    /**
     * 位置
     */
    public String getPlace() {
        return this.place;
    }

    /**
     * 备注
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 是否有电视屏幕
     */
    public Integer getIsVideo() {
        return this.isVideo;
    }

    /**
     * 是否有投影仪
     */
    public Integer getIsProjector() {
        return this.isProjector;
    }

    /**
     * 是否有座机电话
     */
    public Integer getIsPhone() {
        return this.isPhone;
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
     * 会议室主键，数据库自增
     * @return {@code this}.
     */
    public MeetingRoom setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 会议室名字
     * @return {@code this}.
     */
    public MeetingRoom setName(final String name) {
        this.name = name;
        return this;
    }

    /**
     * 会议室容纳人数
     * @return {@code this}.
     */
    public MeetingRoom setUserCount(final Integer userCount) {
        this.userCount = userCount;
        return this;
    }

    /**
     * 位置
     * @return {@code this}.
     */
    public MeetingRoom setPlace(final String place) {
        this.place = place;
        return this;
    }

    /**
     * 备注
     * @return {@code this}.
     */
    public MeetingRoom setRemark(final String remark) {
        this.remark = remark;
        return this;
    }

    /**
     * 是否有电视屏幕
     * @return {@code this}.
     */
    public MeetingRoom setIsVideo(final Integer isVideo) {
        this.isVideo = isVideo;
        return this;
    }

    /**
     * 是否有投影仪
     * @return {@code this}.
     */
    public MeetingRoom setIsProjector(final Integer isProjector) {
        this.isProjector = isProjector;
        return this;
    }

    /**
     * 是否有座机电话
     * @return {@code this}.
     */
    public MeetingRoom setIsPhone(final Integer isPhone) {
        this.isPhone = isPhone;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public MeetingRoom setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 更新时间
     * @return {@code this}.
     */
    public MeetingRoom setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "MeetingRoom(id=" + this.getId() + ", name=" + this.getName() + ", userCount=" + this.getUserCount() + ", place=" + this.getPlace() + ", remark=" + this.getRemark() + ", isVideo=" + this.getIsVideo() + ", isProjector=" + this.getIsProjector() + ", isPhone=" + this.getIsPhone() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
