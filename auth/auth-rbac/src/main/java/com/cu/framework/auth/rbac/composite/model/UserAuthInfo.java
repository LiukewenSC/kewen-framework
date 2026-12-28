package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.entity.AbstractAuthObject;
import com.cu.framework.auth.core.entity.FlatteningAuthority;
import com.cu.framework.auth.core.entity.IFlagAuthEntity;
import com.cu.framework.auth.rbac.composite.SysUserComposite;
import com.cu.framework.basic.exception.BizException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户权限体集合体
 * @author kewen
 * @since 2026-10-22
 */
public class UserAuthInfo extends AbstractAuthObject {
    private static final long serialVersionUID = 842909202036381753L;
    /**
     * 权限体所属的用户 ID。它同时是 resultMap 的父行鉴别列：根节点没有鉴别列时，
     * MyBatis 会把嵌套集合的鉴别列并进父行键，隶属多个部门（或多个角色）的用户会被拆成多个权限体，
     * 单值返回的查询随即抛 TooManyResults
     */
    protected Long userId;
    /**
     * 用户集合
     */
    protected User user;
    /**
     * 角色集合
     */
    protected List<Role> roles = new ArrayList<>();
    /**
     * 部门集合
     */
    protected List<DeptWithParents> depts = new ArrayList<>();
    /**
     * 部门角色集合
     */
    protected List<DeptRole> deptRoles = new ArrayList<>();

    public void addDepts(DeptWithParents... depts) {
        this.depts.addAll(Arrays.asList(depts));
    }

    public void addRoles(Role... roles) {
        this.roles.addAll(Arrays.asList(roles));
    }

    public void addDeptRoles(DeptRole... roles) {
        this.deptRoles.addAll(Arrays.asList(roles));
    }

    /**
     * 将 user、roles、depts（含各自的上级链）、deptRoles 中所有权限实体的权限字符串汇总为 BaseAuth 集合（Set 去重），
     * 并回调 addAnotherBashAuth 供子类追加其他权限
     * @return 汇总后的基础权限集合，只在用户需要匹配权限字符串的时候使用，不会有逆向操作，因此可以放心构建；
     * 当需要扩展用户权限时，如需要支持跨层级的部门+角色、如支持角色树等，可以扩展此处；
     * 用户本身缺失时返回空集合：连用户都装载不出来的权限体，其任何权限都不可信，
     * 让它参与判定等于把装载层的缺陷伪装成数据问题
     */
    @Override
    public Collection<FlatteningAuthority> listBaseAuth() {
        if (user == null) {
            return Collections.emptySet();
        }
        Collection<FlatteningAuthority> flatteningAuthorities = new HashSet<>();
        flatteningAuthorities.add(user.getAuth());
        if (roles != null) {
            for (Role role : roles) {
                flatteningAuthorities.add(role.getAuth());
            }
        }
        if (depts != null) {
            for (DeptWithParents dept : depts) {
                flatteningAuthorities.add(dept.getAuth());
                if (dept.getParents() != null) {
                    for (ParentDept parent : dept.getParents()) {
                        flatteningAuthorities.add(parent.getAuth());
                    }
                }
            }
        }
        if (deptRoles != null) {
            for (DeptRole deptRole : deptRoles) {
                flatteningAuthorities.add(deptRole.getAuth());
            }
        }
        addAnotherBashAuth(flatteningAuthorities);
        return flatteningAuthorities;
    }

    /**
     * 添加其他权限对象，若子类继承可以扩展这里，也可以覆写listBaseAuth()
     * @param flatteningAuthorities
     */
    protected void addAnotherBashAuth(Collection<FlatteningAuthority> flatteningAuthorities) {
    }

    @Override
    protected void setBaseAuth(List<IFlagAuthEntity> abstractAuthEntities) {
        for (IFlagAuthEntity abstractAuthEntity : abstractAuthEntities) {
            if (abstractAuthEntity instanceof User) {
                setUser(((User) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof Role) {
                roles.add(((Role) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof DeptWithParents) {
                depts.add(((DeptWithParents) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof DeptRole) {
                deptRoles.add(((DeptRole) abstractAuthEntity));
            } else {
                setAnotherBaseAuth(abstractAuthEntity);
            }
        }
    }

    /**
     * 设置其他权限对象，若子类需要的话可以扩展这里，也可以覆写 setBaseAuth()
     * @param abstractAuthEntity
     */
    protected void setAnotherBaseAuth(IFlagAuthEntity abstractAuthEntity) {
    }

    /**
     * 装载期填充：为每个部门展开严格上级链，并把部门与角色两两组合成部门角色权限。
     * 可重复调用——两个集合都是先清空再写入，同一个权限体被装载多次不会累积。
     * @param sysUserComposite 上级链的查询入口
     */
    public void fillUserAuth(SysUserComposite sysUserComposite) {
        List<Role> roles1 = getRoles();
        List<DeptWithParents> depts1 = getDepts();
        deptRoles.clear();
        for (DeptWithParents dept : depts1) {
            List<ParentDept> parents = dept.getParents();
            parents.clear();
            for (Role role : roles1) {
                deptRoles.add(new DeptRole(dept, role));
            }
            List<ParentDept> parentChain = sysUserComposite.listAncestorDepts(dept.getId());
            if (parentChain != null) {
                parents.addAll(parentChain);
            }
        }
    }

    /**
     * 用户权限不应该逆向，因为没有场景会根据用户的扁平化权限查询实际的权限；
     *
     * @param flatteningAuthority 基础权限
     * @return
     */
    @Override
    public IFlagAuthEntity parseBaseAuth(FlatteningAuthority flatteningAuthority) {
        throw new BizException("用户权限不应该逆向");
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserAuthInfo)) return false;
        final UserAuthInfo other = (UserAuthInfo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$roles = this.getRoles();
        final Object other$roles = other.getRoles();
        if (this$roles == null ? other$roles != null : !this$roles.equals(other$roles)) return false;
        final Object this$depts = this.getDepts();
        final Object other$depts = other.getDepts();
        if (this$depts == null ? other$depts != null : !this$depts.equals(other$depts)) return false;
        final Object this$deptRoles = this.getDeptRoles();
        final Object other$deptRoles = other.getDeptRoles();
        if (this$deptRoles == null ? other$deptRoles != null : !this$deptRoles.equals(other$deptRoles)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof UserAuthInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $roles = this.getRoles();
        result = result * PRIME + ($roles == null ? 43 : $roles.hashCode());
        final Object $depts = this.getDepts();
        result = result * PRIME + ($depts == null ? 43 : $depts.hashCode());
        final Object $deptRoles = this.getDeptRoles();
        result = result * PRIME + ($deptRoles == null ? 43 : $deptRoles.hashCode());
        return result;
    }
    public UserAuthInfo() {
    }

    /**
     * 权限体所属的用户 ID。它同时是 resultMap 的父行鉴别列：根节点没有鉴别列时，
     * MyBatis 会把嵌套集合的鉴别列并进父行键，隶属多个部门（或多个角色）的用户会被拆成多个权限体，
     * 单值返回的查询随即抛 TooManyResults
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 用户集合
     */
    public User getUser() {
        return this.user;
    }

    /**
     * 角色集合
     */
    public List<Role> getRoles() {
        return this.roles;
    }

    /**
     * 部门集合
     */
    public List<DeptWithParents> getDepts() {
        return this.depts;
    }

    /**
     * 部门角色集合
     */
    public List<DeptRole> getDeptRoles() {
        return this.deptRoles;
    }

    /**
     * 权限体所属的用户 ID。它同时是 resultMap 的父行鉴别列：根节点没有鉴别列时，
     * MyBatis 会把嵌套集合的鉴别列并进父行键，隶属多个部门（或多个角色）的用户会被拆成多个权限体，
     * 单值返回的查询随即抛 TooManyResults
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 用户集合
     */
    public void setUser(final User user) {
        this.user = user;
    }

    /**
     * 角色集合
     */
    public void setRoles(final List<Role> roles) {
        this.roles = roles;
    }

    /**
     * 部门集合
     */
    public void setDepts(final List<DeptWithParents> depts) {
        this.depts = depts;
    }

    /**
     * 部门角色集合
     */
    public void setDeptRoles(final List<DeptRole> deptRoles) {
        this.deptRoles = deptRoles;
    }

    @Override
    public String toString() {
        return "UserAuthInfo(userId=" + this.getUserId() + ", user=" + this.getUser() + ", roles=" + this.getRoles() + ", depts=" + this.getDepts() + ", deptRoles=" + this.getDeptRoles() + ")";
    }
}
