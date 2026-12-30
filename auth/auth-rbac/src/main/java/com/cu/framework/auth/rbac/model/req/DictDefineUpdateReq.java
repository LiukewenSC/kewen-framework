package com.cu.framework.auth.rbac.model.req;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.DictOption;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 修改数据字典定义请求：type、code 与 storageEncrypted 建档后不可修改；
 * 可修改 name、remark、大小限制、options、displayEncrypted、maskConfig 与 defaultValue。
 *
 * @param id               字典定义 ID
 * @param name             字典名称，为空时保持不变
 * @param remark           备注，为 null 时保持不变，空字符串清除
 * @param maxLength        TEXT 最大明文长度，为 null 时保持不变
 * @param maxValue         NUMBER 最大十进制值，为 null 时保持不变
 * @param options          LIST 选项，为 null 时保持不变
 * @param displayEncrypted 是否展示加密，为 null 时保持不变
 * @param maskConfig       展示脱敏规则配置，为 null 时保持不变；关闭展示加密时归一化为 null
 * @param defaultValue     默认值，为 null 时保持不变，空字符串清除
 * @author kewen
 * @since 2026-12-29
 */
public record DictDefineUpdateReq(
        @NotNull(message = "字典定义ID为空") Long id,
        String name,
        String remark,
        Integer maxLength,
        String maxValue,
        List<DictOption> options,
        Boolean displayEncrypted,
        DictMaskConfig maskConfig,
        String defaultValue) {
}
