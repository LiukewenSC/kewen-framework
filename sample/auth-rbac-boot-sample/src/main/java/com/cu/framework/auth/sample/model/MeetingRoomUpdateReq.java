package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.core.data.edit.DataIdCarrier;
import com.cu.framework.auth.rbac.composite.model.SimpleAuthObject;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

/**
 * 编辑会议室的请求体示例，实现 DataIdCarrier 交出业务数据 ID。
 * 由 @AuthDataOperation 切面校验编辑权限，并在编辑时通过 AuthDataAdaptor 更新预约权限
 *
 * @author kewen
 * @since 2026-02-12
 */
public record MeetingRoomUpdateReq(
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
        SimpleAuthObject authObject) implements DataIdCarrier<Long> {

    @Override
    public Collection<Long> getDataIds() {
        return id == null ? Collections.emptyList() : Collections.singletonList(id);
    }
}
