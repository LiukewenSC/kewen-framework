package com.cu.framework.sample.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.mp.entity.SampleBusiness;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 示例业务数据响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class SampleBusinessResp {

    /** 主键 */
    private Long id;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标记 */
        @JsonProperty("isDeleted")
    private Boolean deleted;

    public static SampleBusinessResp from(SampleBusiness business) {
        return BeanUtil.toBean(business, SampleBusinessResp.class);
    }
}
