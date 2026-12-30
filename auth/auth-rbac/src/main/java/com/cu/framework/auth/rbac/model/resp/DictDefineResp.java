package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictOption;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据字典定义响应
 *
 * @param id               字典定义 ID
 * @param type             字典类型 USER/DEPT/ROLE
 * @param code             字典编码
 * @param name             字典名称
 * @param valueType        值类型 TEXT/NUMBER/LIST/BOOLEAN
 * @param maxLength        TEXT 最大明文长度
 * @param maxValue         NUMBER 规范化最大十进制值
 * @param options          LIST 选项，非 LIST 为 null
 * @param storageEncrypted 是否落库加密
 * @param displayEncrypted 是否展示加密
 * @param maskConfig       展示脱敏规则配置，未开启展示加密为 null
 * @param defaultValue     解密后的默认值，未配置为 null
 * @param remark           备注
 * @param createTime       创建时间
 * @param updateTime       修改时间
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineResp(
        Long id,
        String type,
        String code,
        String name,
        String valueType,
        Integer maxLength,
        String maxValue,
        List<DictOption> options,
        Boolean storageEncrypted,
        Boolean displayEncrypted,
        DictMaskConfig maskConfig,
        String defaultValue,
        String remark,
        LocalDateTime createTime,
        LocalDateTime updateTime) {

    /**
     * 从字典定义实体转换响应，选项、脱敏规则与默认值由服务层解析和解密后传入
     *
     * @param define       字典定义实体
     * @param options      LIST 选项，非 LIST 传 null
     * @param maskConfig   展示脱敏规则配置，未开启展示加密传 null
     * @param defaultValue 解密后的默认值
     * @return 定义响应
     */
    public static DictDefineResp from(SysDictDefine define, List<DictOption> options,
                                      DictMaskConfig maskConfig, String defaultValue) {
        return new DictDefineResp(
                define.getId(),
                define.getType(),
                define.getCode(),
                define.getName(),
                define.getValueType(),
                define.getMaxLength(),
                define.getMaxValue(),
                options,
                Boolean.TRUE.equals(define.getStorageEncrypted()),
                Boolean.TRUE.equals(define.getDisplayEncrypted()),
                maskConfig,
                defaultValue,
                define.getRemark(),
                define.getCreateTime(),
                define.getUpdateTime());
    }
}
