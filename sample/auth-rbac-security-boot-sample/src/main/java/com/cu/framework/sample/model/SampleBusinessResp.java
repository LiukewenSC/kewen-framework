package com.cu.framework.sample.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.mp.entity.SampleBusiness;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * 示例业务数据响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
public record SampleBusinessResp(
        Long id,
        String name,
        String description,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        @JsonProperty("isDeleted") Boolean deleted) {

    public static SampleBusinessResp from(SampleBusiness business) {
        return BeanUtil.toBean(business, SampleBusinessResp.class);
    }
}
