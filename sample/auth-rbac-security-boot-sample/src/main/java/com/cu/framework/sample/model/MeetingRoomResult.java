package com.cu.framework.sample.model;

import com.cu.framework.auth.core.entity.IAuthObject;
import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.mp.entity.MeetingRoom;

import java.time.LocalDateTime;

/**
 * 会议室查询结果响应模型
 *
 * @author kewen
 * @since 2024-08-19
 */
public record MeetingRoomResult(
        Long id,
        String name,
        Integer userCount,
        String place,
        String remark,
        Integer isVideo,
        Integer isProjector,
        Integer isPhone,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        IAuthObject authObject) {

    public static MeetingRoomResult from(MeetingRoom meetingRoom) {
        MeetingRoomResult result = BeanUtil.toBean(meetingRoom, MeetingRoomResult.class);
        if (result.authObject() != null) {
            return result;
        }
        return new MeetingRoomResult(
                result.id(),
                result.name(),
                result.userCount(),
                result.place(),
                result.remark(),
                result.isVideo(),
                result.isProjector(),
                result.isPhone(),
                result.createTime(),
                result.updateTime(),
                new SimpleAuthObject());
    }
}
