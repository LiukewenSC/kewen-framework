package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.sample.mp.entity.TestauthAnnotationBusiness;
import com.cu.framework.basic.utils.BeanUtil;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * 权限测试业务数据响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
public record TestauthAnnotationBusinessResp(
        Integer id,
        String name,
        String description,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        @JsonProperty("isDeleted") Boolean deleted) {

    public static TestauthAnnotationBusinessResp from(TestauthAnnotationBusiness business) {
        return BeanUtil.toBean(business, TestauthAnnotationBusinessResp.class);
    }
}
