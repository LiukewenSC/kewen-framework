package com.cu.framework.sample.authcore.authobject;

import com.cu.framework.auth.core.entity.AuthConstant;
import com.cu.framework.auth.core.entity.IFlagAuthEntity;
import com.cu.framework.auth.core.exception.AuthEntityException;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 部门+角色的组合权限实体，权限串形如 {@code DEPT_ROLE__100_20}，
 * 描述形如 {@code DEPT_ROLE__研发部_资产角色}。
 * <p>
 * {@link com.cu.framework.auth.core.entity.AbstractIdNameFlagAuthEntity} 只支持单个 ID+Name，
 * 多位组合要直接实现 {@link IFlagAuthEntity}：标记里含一个 {@code AUTH_SUB_SPLIT} 就代表两个位置，
 * 位置 0 交部门、位置 1 交角色。本示例只需要"部门+角色"这一种组合，
 * 所以四个字段摊平放这里，不再为它单独建部门实体
 *
 * @author kewen
 * @since 2026-10-20
 */
public class DeptRole implements IFlagAuthEntity {
    private static final long serialVersionUID = 1L;
    /**
     * 组合权限中部门部分的位置
     */
    private static final int DEPT_POSITION = 0;
    /**
     * 组合权限中角色部分的位置
     */
    private static final int ROLE_POSITION = 1;
    /**
     * 组合权限标记：两个下划线分隔的组成部分，决定收发时的位置数为 2
     */
    public static final String FLAG = "DEPT" + AuthConstant.AUTH_SUB_SPLIT + "ROLE";
    /**
     * 位置 0：部门ID
     */
    private Long deptId;
    /**
     * 位置 0：部门名
     */
    private String deptName;
    /**
     * 位置 1：角色ID，与 {@link DemoRole} 保持同一形态（字符串）
     */
    private String roleId;
    /**
     * 位置 1：角色名
     */
    private String roleName;

    public DeptRole() {
    }

    public DeptRole(Long deptId, String deptName, String roleId, String roleName) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.roleId = roleId;
        this.roleName = roleName;
    }

    @Override
    public String flag() {
        return FLAG;
    }

    /**
     * 按位置交出 ID 与名字
     */
    @Override
    public Pair<String, String> serialize(int pos) {
        if (pos == DEPT_POSITION) {
            if (deptId == null) {
                throw new AuthEntityException("组合权限缺少部门部分: " + FLAG);
            }
            return Pair.of(String.valueOf(deptId), deptName);
        }
        if (pos == ROLE_POSITION) {
            return Pair.of(roleId, roleName);
        }
        throw new AuthEntityException("权限位置超出组合长度: " + pos);
    }

    /**
     * 按位置回填字段
     */
    @Override
    public void deSerialize(int pos, String posAuth, String posDescription) {
        if (pos == DEPT_POSITION) {
            this.deptId = Long.valueOf(posAuth);
            this.deptName = posDescription;
        } else if (pos == ROLE_POSITION) {
            this.roleId = posAuth;
            this.roleName = posDescription;
        } else {
            throw new AuthEntityException("权限字符串格式错误: " + pos + "-" + posAuth);
        }
    }

    /**
     * 位置 0：部门ID
     */
    public Long getDeptId() {
        return this.deptId;
    }

    /**
     * 位置 0：部门名
     */
    public String getDeptName() {
        return this.deptName;
    }

    /**
     * 位置 1：角色ID，与 {@link DemoRole} 保持同一形态（字符串）
     */
    public String getRoleId() {
        return this.roleId;
    }

    /**
     * 位置 1：角色名
     */
    public String getRoleName() {
        return this.roleName;
    }

    /**
     * 位置 0：部门ID
     */
    public void setDeptId(final Long deptId) {
        this.deptId = deptId;
    }

    /**
     * 位置 0：部门名
     */
    public void setDeptName(final String deptName) {
        this.deptName = deptName;
    }

    /**
     * 位置 1：角色ID，与 {@link DemoRole} 保持同一形态（字符串）
     */
    public void setRoleId(final String roleId) {
        this.roleId = roleId;
    }

    /**
     * 位置 1：角色名
     */
    public void setRoleName(final String roleName) {
        this.roleName = roleName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeptRole)) return false;
        final DeptRole other = (DeptRole) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$deptId = this.getDeptId();
        final Object other$deptId = other.getDeptId();
        if (this$deptId == null ? other$deptId != null : !this$deptId.equals(other$deptId)) return false;
        final Object this$deptName = this.getDeptName();
        final Object other$deptName = other.getDeptName();
        if (this$deptName == null ? other$deptName != null : !this$deptName.equals(other$deptName)) return false;
        final Object this$roleId = this.getRoleId();
        final Object other$roleId = other.getRoleId();
        if (this$roleId == null ? other$roleId != null : !this$roleId.equals(other$roleId)) return false;
        final Object this$roleName = this.getRoleName();
        final Object other$roleName = other.getRoleName();
        if (this$roleName == null ? other$roleName != null : !this$roleName.equals(other$roleName)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof DeptRole;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $deptId = this.getDeptId();
        result = result * PRIME + ($deptId == null ? 43 : $deptId.hashCode());
        final Object $deptName = this.getDeptName();
        result = result * PRIME + ($deptName == null ? 43 : $deptName.hashCode());
        final Object $roleId = this.getRoleId();
        result = result * PRIME + ($roleId == null ? 43 : $roleId.hashCode());
        final Object $roleName = this.getRoleName();
        result = result * PRIME + ($roleName == null ? 43 : $roleName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeptRole(deptId=" + this.getDeptId() + ", deptName=" + this.getDeptName() + ", roleId=" + this.getRoleId() + ", roleName=" + this.getRoleName() + ")";
    }
}
