package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.exception.AuthEntityException;
import com.cu.framework.auth.core.entity.IFlagAuthEntity;
import com.cu.framework.auth.core.entity.AuthConstant;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 部门角色结合使用的标记
 *
 * @author kewen
 * @since 2024-09-05
 */
public class DeptRole implements IFlagAuthEntity {
    private static final long serialVersionUID = 1243051459093859539L;
    private static final Logger log = LoggerFactory.getLogger(DeptRole.class);
    /**
     * 组合权限中部门部分的位置
     */
    private static final int DEPT_POSITION = 0;
    /**
     * 组合权限中角色部分的位置
     */
    private static final int ROLE_POSITION = 1;
    /**
     * 组合权限中的部门部分，序列化时位于权限字符串位置 0
     */
    private Dept dept;
    /**
     * 组合权限中的角色部分，序列化时位于权限字符串位置 1
     */
    private Role role;

    public DeptRole() {
    }

    public DeptRole(Dept dept, Role role) {
        this.dept = dept;
        this.role = role;
    }

    @Override
    public String flag() {
        return "DEPT" + AuthConstant.AUTH_SUB_SPLIT + "ROLE";
    }

    public void deSerialize(int pos, String posAuth, String posDescription) {
        // 1-1 第一个为部门，第二个为角色
        if (pos == DEPT_POSITION) {
            if (dept == null) {
                dept = new Dept();
            }
            dept.deSerialize(pos, posAuth, posDescription);
        } else if (pos == ROLE_POSITION) {
            if (role == null) {
                role = new Role();
            }
            role.deSerialize(pos, posAuth, posDescription);
        } else {
            log.error("权限字符串格式错误{}-{}-{}", pos, posAuth, posDescription);
            throw new AuthEntityException("权限字符串格式错误");
        }
    }

    @Override
    public Pair<String, String> serialize(int pos) {
        if (pos == DEPT_POSITION) {
            return dept.serialize(0);
        } else if (pos == ROLE_POSITION) {
            return role.serialize(0);
        } else {
            throw new AuthEntityException("权限转换错误");
        }
    }

    /**
     * 组合权限中的部门部分，序列化时位于权限字符串位置 0
     */
    public Dept getDept() {
        return this.dept;
    }

    /**
     * 组合权限中的角色部分，序列化时位于权限字符串位置 1
     */
    public Role getRole() {
        return this.role;
    }

    /**
     * 组合权限中的部门部分，序列化时位于权限字符串位置 0
     */
    public void setDept(final Dept dept) {
        this.dept = dept;
    }

    /**
     * 组合权限中的角色部分，序列化时位于权限字符串位置 1
     */
    public void setRole(final Role role) {
        this.role = role;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeptRole)) return false;
        final DeptRole other = (DeptRole) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$dept = this.getDept();
        final Object other$dept = other.getDept();
        if (this$dept == null ? other$dept != null : !this$dept.equals(other$dept)) return false;
        final Object this$role = this.getRole();
        final Object other$role = other.getRole();
        if (this$role == null ? other$role != null : !this$role.equals(other$role)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof DeptRole;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $dept = this.getDept();
        result = result * PRIME + ($dept == null ? 43 : $dept.hashCode());
        final Object $role = this.getRole();
        result = result * PRIME + ($role == null ? 43 : $role.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeptRole(dept=" + this.getDept() + ", role=" + this.getRole() + ")";
    }
}
