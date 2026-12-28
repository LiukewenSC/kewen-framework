package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.AuthDataRow;

/**
 * 权限数据行响应模型
 *
 * @param pk         主键
 * @param bizModule  业务功能
 * @param bizDataId  业务数据 ID
 * @param action     操作类型
 * @param authStr    权限字符串
 * @param authDesc   权限描述
 * @author kewen
 * @since 2026-12-26
 */
public record AuthDataRowResp(
        Long pk,
        String bizModule,
        Long bizDataId,
        String action,
        String authStr,
        String authDesc) {

    public static AuthDataRowResp from(AuthDataRow row) {
        return BeanUtil.toBean(row, AuthDataRowResp.class);
    }
}
