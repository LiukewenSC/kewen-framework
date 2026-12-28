package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.Asset;
import lombok.Data;

/**
 * 资产响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class AssetResp {

    /** 资产 ID */
    private Long assetId;

    /** 资产名称 */
    private String name;

    /** 所属部门 */
    private String dept;

    public static AssetResp from(Asset asset) {
        return BeanUtil.toBean(asset, AssetResp.class);
    }
}
