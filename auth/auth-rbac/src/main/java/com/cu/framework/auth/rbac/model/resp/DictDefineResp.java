package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;
import com.cu.framework.basic.utils.BeanUtil;

import java.time.LocalDateTime;

/**
 * 数据字典定义响应
 *
 * @param id         字典定义 ID
 * @param type       字典类型 USER/DEPT/ROLE
 * @param code       字典编码
 * @param name       字典名称
 * @param valueType  值类型
 * @param remark     备注
 * @param createTime 创建时间
 * @param updateTime 修改时间
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineResp(
        Long id,
        String type,
        String code,
        String name,
        String valueType,
        String remark,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    /**
     * 从字典定义实体转换响应
     *
     * @param define 字典定义实体
     * @return 定义响应
     */
    public static DictDefineResp from(SysDictDefine define) {
        return BeanUtil.toBean(define, DictDefineResp.class);
    }
}
