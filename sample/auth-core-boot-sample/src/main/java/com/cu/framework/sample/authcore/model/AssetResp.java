package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.Asset;

/**
 * 资产响应模型
 *
 * @param assetId 资产 ID
 * @param name    资产名称
 * @param dept    所属部门
 * @author kewen
 * @since 2026-12-26
 */
public record AssetResp(Long assetId, String name, String dept) {

    public static AssetResp from(Asset asset) {
        return BeanUtil.toBean(asset, AssetResp.class);
    }
}
