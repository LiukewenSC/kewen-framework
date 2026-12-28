package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.AuthDataRow;
import lombok.Data;

/**
 * 权限数据行响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class AuthDataRowResp {

    /** 主键 */
    private Long pk;

    /** 业务功能 */
    private String bizModule;

    /** 业务数据 ID */
    private Long bizDataId;

    /** 操作类型 */
    private String action;

    /** 权限字符串 */
    private String authStr;

    /** 权限描述 */
    private String authDesc;

    public static AuthDataRowResp from(AuthDataRow row) {
        return BeanUtil.toBean(row, AuthDataRowResp.class);
    }
}
