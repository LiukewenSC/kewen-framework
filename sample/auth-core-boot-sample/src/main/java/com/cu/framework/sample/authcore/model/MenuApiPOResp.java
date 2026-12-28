package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.MenuApiPO;

/**
 * 菜单 API 行响应模型
 *
 * @param id       主键
 * @param path     请求路径
 * @param name     菜单显示名称
 * @param parentId 父节点 ID
 * @param remark   备注
 * @author kewen
 * @since 2026-12-26
 */
public record MenuApiPOResp(Long id, String path, String name, Long parentId, String remark) {

    public static MenuApiPOResp from(MenuApiPO po) {
        return BeanUtil.toBean(po, MenuApiPOResp.class);
    }
}
