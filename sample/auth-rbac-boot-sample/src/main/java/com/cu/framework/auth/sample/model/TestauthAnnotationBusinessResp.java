package com.cu.framework.auth.sample.model;

import com.cu.framework.auth.sample.mp.entity.TestauthAnnotationBusiness;
import com.cu.framework.basic.utils.BeanUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限测试业务数据响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class TestauthAnnotationBusinessResp {

    /** 主键 */
    private Integer id;

    /** 名称 */
    private String name;

    /** 描述信息 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除标记 */
        @JsonProperty("isDeleted")
    private Boolean deleted;

    public static TestauthAnnotationBusinessResp from(TestauthAnnotationBusiness business) {
        return BeanUtil.toBean(business, TestauthAnnotationBusinessResp.class);
    }
}
