package com.cu.framework.sample.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.mp.entity.MeetingRoom;

import java.time.LocalDateTime;

/**
 * 会议室响应模型（不含数据权限对象）
 *
 * @author kewen
 * @since 2026-12-26
 */
public record MeetingRoomResp(
        Long id,
        String name,
        Integer userCount,
        String place,
        String remark,
        Integer isVideo,
        Integer isProjector,
        Integer isPhone,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    public static MeetingRoomResp from(MeetingRoom meetingRoom) {
        return BeanUtil.toBean(meetingRoom, MeetingRoomResp.class);
    }
}
