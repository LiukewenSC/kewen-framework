package com.cu.framework.auth.rbac.extension;

import com.cu.framework.auth.rbac.model.DictMaskConfig;
import com.cu.framework.auth.rbac.mp.entity.SysDictDefine;

/**
 * 字典类型策略：按字典类型（USER/DEPT/ROLE 或宿主自定义类型）分离类型专属规则，
 * 例如是否允许展示加密、展示配置校验、读取脱敏与回写保护开关；
 * 避免通用字典服务随类型专属逻辑增加而膨胀。
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictTypeStrategy {

    /**
     * 支持的字典类型
     *
     * @return 字典类型
     */
    String type();

    /**
     * 指定值类型是否允许开启展示加密
     *
     * @param valueType 值类型
     * @return 允许返回 true
     */
    boolean supportsDisplayEncryption(String valueType);

    /**
     * 校验并规范化该类型的展示加密配置
     *
     * @param valueType        值类型
     * @param displayEncrypted 是否开启展示加密
     * @param maskConfig       原始脱敏规则配置
     * @return 规范化后的规则配置；未开启返回 null
     */
    DictMaskConfig normalizeDisplayConfig(String valueType, boolean displayEncrypted, DictMaskConfig maskConfig);

    /**
     * 读取时把生效明文转换为对外返回值
     *
     * @param define     字典定义
     * @param plainValue 生效明文（已保存值解密后或默认值）
     * @return 脱敏后或原样的返回值
     */
    String maskForDisplay(SysDictDefine define, String plainValue);

    /**
     * 修改回写时是否对该定义启用脱敏回写保护
     *
     * @param define 字典定义
     * @return 启用返回 true
     */
    boolean protectMaskedEcho(SysDictDefine define);
}
