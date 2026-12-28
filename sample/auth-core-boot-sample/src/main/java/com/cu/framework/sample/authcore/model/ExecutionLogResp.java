package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.ExecutionLog;

/**
 * 执行日志响应模型
 *
 * @param pk        主键
 * @param apiKey    被调用的接口标识
 * @param bizDataId 本次涉及的业务数据 ID
 * @param memo      备注
 * @param createTime 记录时间
 * @author kewen
 * @since 2026-12-26
 */
public record ExecutionLogResp(
        Long pk,
        String apiKey,
        String bizDataId,
        String memo,
        String createTime) {

    public static ExecutionLogResp from(ExecutionLog log) {
        return BeanUtil.toBean(log, ExecutionLogResp.class);
    }
}
