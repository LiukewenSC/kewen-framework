package com.cu.framework.auth.rbac.model.resp;

import com.cu.framework.auth.rbac.mp.entity.SysDept;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门响应：在部门基础字段上附带直属成员数
 *
 * @author kewen
 * @since 2026-12-26
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DeptResp extends SysDept {

    /** 直属成员数（主要部门或兼任部门为该部门的去重用户数） */
    private Integer userCount = 0;
}
