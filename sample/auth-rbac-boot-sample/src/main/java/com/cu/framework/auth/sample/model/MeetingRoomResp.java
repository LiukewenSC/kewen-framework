package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.sample.mp.entity.MeetingRoom;
import com.cu.framework.basic.utils.BeanUtil;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室响应模型（不含数据权限对象）
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class MeetingRoomResp {

    /** 会议室主键 */
    private Long id;

    /** 会议室名称 */
    private String name;

    /** 会议室容纳人数 */
    private Integer userCount;

    /** 位置 */
    private String place;

    /** 备注 */
    private String remark;

    /** 是否有电视屏幕 */
    private Integer isVideo;

    /** 是否有投影仪 */
    private Integer isProjector;

    /** 是否有座机电话 */
    private Integer isPhone;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    public static MeetingRoomResp from(MeetingRoom meetingRoom) {
        return BeanUtil.toBean(meetingRoom, MeetingRoomResp.class);
    }
}
