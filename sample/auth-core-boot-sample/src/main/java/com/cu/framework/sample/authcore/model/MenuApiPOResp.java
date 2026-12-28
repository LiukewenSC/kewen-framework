package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.MenuApiPO;
import lombok.Data;

/**
 * 菜单 API 行响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class MenuApiPOResp {

    /** 主键 */
    private Long id;

    /** 请求路径 */
    private String path;

    /** 菜单显示名称 */
    private String name;

    /** 父节点 ID */
    private Long parentId;

    /** 备注 */
    private String remark;

    public static MenuApiPOResp from(MenuApiPO po) {
        return BeanUtil.toBean(po, MenuApiPOResp.class);
    }
}
