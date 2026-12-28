package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.TableCount;

/**
 * 表行数响应模型
 *
 * @param tableName 表名
 * @param rowCount  行数
 * @author kewen
 * @since 2026-12-26
 */
public record TableCountResp(String tableName, Integer rowCount) {

    public static TableCountResp from(TableCount count) {
        return BeanUtil.toBean(count, TableCountResp.class);
    }
}
