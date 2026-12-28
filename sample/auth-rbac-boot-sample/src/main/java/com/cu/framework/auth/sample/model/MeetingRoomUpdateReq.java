package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.core.data.edit.DataIdCarrier;
import com.cu.framework.auth.core.entity.IAuthObject;
import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

/**
 * 编辑会议室的请求体示例，实现 DataIdCarrier 交出业务数据 ID
 * 由 @AuthDataOperation 切面校验编辑权限，并在编辑时通过 AuthDataAdaptor 更新预约权限
 *
 * @author kewen
 * @since 2026-02-12
 */
@Data
public class MeetingRoomUpdateReq implements DataIdCarrier<Long> {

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

    /** 会议室预约权限 */
    private SimpleAuthObject authObject;

    @Override
    public Collection<Long> getDataIds() {
        return id == null ? Collections.emptyList() : Collections.singletonList(id);
    }

    public IAuthObject getAuthObject() {
        return authObject;
    }
}
