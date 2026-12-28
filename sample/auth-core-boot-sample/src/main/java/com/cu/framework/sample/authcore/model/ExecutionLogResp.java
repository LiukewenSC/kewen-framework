package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.ExecutionLog;
import lombok.Data;

/**
 * 执行日志响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class ExecutionLogResp {

    /** 主键 */
    private Long pk;

    /** 被调用的接口标识 */
    private String apiKey;

    /** 本次涉及的业务数据 ID */
    private String bizDataId;

    /** 备注 */
    private String memo;

    /** 记录时间 */
    private String createTime;

    public static ExecutionLogResp from(ExecutionLog log) {
        return BeanUtil.toBean(log, ExecutionLogResp.class);
    }
}
