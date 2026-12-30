package com.cu.framework.auth.rbac.model.req;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictOption;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * 新增数据字典定义请求
 *
 * @param type            字典类型 USER/DEPT/ROLE
 * @param code            字典编码
 * @param name            字典名称
 * @param valueType       值类型 TEXT/NUMBER/LIST/BOOLEAN，为空时默认 TEXT
 * @param maxLength       TEXT 最大明文长度，TEXT 必填正整数
 * @param maxValue        NUMBER 最大十进制值，NUMBER 必填
 * @param options         LIST 选项，LIST 必填且 value 唯一
 * @param storageEncrypted 是否落库加密，缺省 false
 * @param displayEncrypted 是否展示加密，缺省 false，仅 USER 的 TEXT/NUMBER 支持
 * @param maskConfig      展示脱敏规则配置，开启展示加密时必填
 * @param defaultValue    默认值，可为空
 * @param remark          备注
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineAddReq(
        @NotBlank(message = "字典类型不能为空") String type,
        @NotBlank(message = "字典编码不能为空") String code,
        @NotBlank(message = "字典名称不能为空") String name,
        String valueType,
        Integer maxLength,
        String maxValue,
        List<DictOption> options,
        Boolean storageEncrypted,
        Boolean displayEncrypted,
        DictMaskConfig maskConfig,
        String defaultValue,
        String remark) {
}
