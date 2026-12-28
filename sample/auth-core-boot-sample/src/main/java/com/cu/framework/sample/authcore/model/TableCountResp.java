package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.TableCount;
import lombok.Data;

/**
 * 表行数响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class TableCountResp {

    /** 表名 */
    private String tableName;

    /** 行数 */
    private Integer rowCount;

    public static TableCountResp from(TableCount count) {
        return BeanUtil.toBean(count, TableCountResp.class);
    }
}
