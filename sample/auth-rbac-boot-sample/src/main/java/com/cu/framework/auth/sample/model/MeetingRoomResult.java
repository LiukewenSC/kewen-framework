package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.core.entity.IAuthObject;
import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.auth.sample.mp.entity.MeetingRoom;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * 会议室查询结果响应模型
 *
 * @author kewen
 * @since 2024-08-19
 */
@Data
public class MeetingRoomResult {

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

    /** 会议室的数据权限对象，查询列表时由 AuthDataAdaptor.fillDataAuths 回填 */
    private IAuthObject authObject;

    /**
     * 将会议室实体属性拷贝为结果对象，不做额外处理
     *
     * @param meetingRoom 待转换的会议室实体
     * @return 转换后的会议室结果对象
     */
    public static MeetingRoomResult from(MeetingRoom meetingRoom) {
        return from(meetingRoom, null);
    }

    /**
     * 将会议室实体属性拷贝为结果对象，并可通过回调对结果做额外加工（如回填数据权限）
     *
     * @param meetingRoom 待转换的会议室实体
     * @param consumer 转换完成后的回调处理器，可为 null
     * @return 转换后的会议室结果对象
     */
    public static MeetingRoomResult from(MeetingRoom meetingRoom, Consumer<MeetingRoomResult> consumer) {
        MeetingRoomResult result = BeanUtil.toBean(meetingRoom, MeetingRoomResult.class);
        if (result.getAuthObject() == null) {
            result.setAuthObject(new SimpleAuthObject());
        }
        if (consumer != null) {
            consumer.accept(result);
        }
        return result;
    }
}
