package com.cu.framework.dict.service;

import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.strategy.type.DictTypeStrategy;

/**
 * 字典类型策略解析服务接口：按字典类型分发展示配置校验、读取脱敏与回写保护判断。
 *
 * @author kewen
 * @since 2026-12-30
 */
public interface DictTypeService {

    /**
     * 解析字典类型对应策略：类型为空或未注册专属策略时返回兜底策略（不允许展示加密）。
     *
     * @param type 字典类型
     * @return 策略
     */
    DictTypeStrategy resolve(String type);

    /**
     * 定义新增/修改时的展示加密校验入口。
     *
     * @param type             字典类型
     * @param valueType        值类型
     * @param displayEncrypted 是否开启展示加密
     * @param maskConfig       原始脱敏规则配置
     * @return 规范化配置；未开启返回 null
     */
    DictMaskConfig normalizeDisplayConfig(String type, String valueType, boolean displayEncrypted,
                                          DictMaskConfig maskConfig);

    /**
     * 读取路径的展示转换入口。
     *
     * @param define     字典定义
     * @param plainValue 生效明文
     * @return 脱敏后或原样返回值
     */
    String maskForDisplay(SysDictDefine define, String plainValue);

    /**
     * 修改回写保护判断入口。
     *
     * @param define 字典定义
     * @return 启用返回 true
     */
    boolean protectMaskedEcho(SysDictDefine define);
}
