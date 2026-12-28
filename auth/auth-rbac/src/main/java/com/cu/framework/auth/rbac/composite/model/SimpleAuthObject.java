package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.entity.AbstractAuthObject;
import com.cu.framework.auth.core.entity.FlatteningAuthority;
import com.cu.framework.auth.core.entity.IFlagAuthEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 配置权限对象集合体，设置权限的时候此传入此结构体
 * @author kewen
 * @since 2023-12-27
 */
public class SimpleAuthObject extends AbstractAuthObject {
    private static final long serialVersionUID = 842909202036381753L;
    /**
     * 用户集合
     */
    protected List<User> users = new ArrayList<>();
    /**
     * 角色集合
     */
    protected List<Role> roles = new ArrayList<>();
    /**
     * 部门集合
     */
    protected List<Dept> depts = new ArrayList<>();
    protected List<ParentDept> relationDepts = new ArrayList<>();
    /**
     * 部门角色集合
     */
    protected List<DeptRole> deptRoles = new ArrayList<>();

    public void addUsers(User... users) {
        this.users.addAll(Arrays.asList(users));
    }

    public void addDepts(Dept... depts) {
        this.depts.addAll(Arrays.asList(depts));
    }

    public void addRoles(Role... roles) {
        this.roles.addAll(Arrays.asList(roles));
    }

    public void addDeptRoles(DeptRole... roles) {
        this.deptRoles.addAll(Arrays.asList(roles));
    }

    public void addRelationDepts(ParentDept... relationDepts) {
        this.relationDepts.addAll(Arrays.asList(relationDepts));
    }

    /**
     * 将 users、roles、depts、deptRoles 中所有权限实体的权限字符串汇总为 BaseAuth 集合（Set 去重），
     * 并回调 addAnotherBashAuth 供子类追加其他权限
     * @return 汇总后的基础权限集合
     */
    @Override
    public Collection<FlatteningAuthority> listBaseAuth() {
        Collection<FlatteningAuthority> flatteningAuthorities = new HashSet<>();
        if (users != null) {
            for (User user : users) {
                flatteningAuthorities.add(user.getAuth());
            }
        }
        if (roles != null) {
            for (Role role : roles) {
                flatteningAuthorities.add(role.getAuth());
            }
        }
        if (depts != null) {
            for (Dept dept : depts) {
                flatteningAuthorities.add(dept.getAuth());
            }
        }
        if (deptRoles != null) {
            for (DeptRole deptRole : deptRoles) {
                flatteningAuthorities.add(deptRole.getAuth());
            }
        }
        if (relationDepts != null) {
            for (ParentDept relationDept : relationDepts) {
                flatteningAuthorities.add(relationDept.getAuth());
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
                users.add(((User) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof Role) {
                roles.add(((Role) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof Dept) {
                depts.add(((Dept) abstractAuthEntity));
            } else if (abstractAuthEntity instanceof ParentDept) {
                relationDepts.add(((ParentDept) abstractAuthEntity));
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleAuthObject)) return false;
        final SimpleAuthObject other = (SimpleAuthObject) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$users = this.getUsers();
        final Object other$users = other.getUsers();
        if (this$users == null ? other$users != null : !this$users.equals(other$users)) return false;
        final Object this$roles = this.getRoles();
        final Object other$roles = other.getRoles();
        if (this$roles == null ? other$roles != null : !this$roles.equals(other$roles)) return false;
        final Object this$depts = this.getDepts();
        final Object other$depts = other.getDepts();
        if (this$depts == null ? other$depts != null : !this$depts.equals(other$depts)) return false;
        final Object this$relationDepts = this.getRelationDepts();
        final Object other$relationDepts = other.getRelationDepts();
        if (this$relationDepts == null ? other$relationDepts != null : !this$relationDepts.equals(other$relationDepts)) return false;
        final Object this$deptRoles = this.getDeptRoles();
        final Object other$deptRoles = other.getDeptRoles();
        if (this$deptRoles == null ? other$deptRoles != null : !this$deptRoles.equals(other$deptRoles)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof SimpleAuthObject;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $users = this.getUsers();
        result = result * PRIME + ($users == null ? 43 : $users.hashCode());
        final Object $roles = this.getRoles();
        result = result * PRIME + ($roles == null ? 43 : $roles.hashCode());
        final Object $depts = this.getDepts();
        result = result * PRIME + ($depts == null ? 43 : $depts.hashCode());
        final Object $relationDepts = this.getRelationDepts();
        result = result * PRIME + ($relationDepts == null ? 43 : $relationDepts.hashCode());
        final Object $deptRoles = this.getDeptRoles();
        result = result * PRIME + ($deptRoles == null ? 43 : $deptRoles.hashCode());
        return result;
    }
    public SimpleAuthObject() {
    }

    /**
     * 用户集合
     */
    public List<User> getUsers() {
        return this.users;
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
    public List<Dept> getDepts() {
        return this.depts;
    }
    public List<ParentDept> getRelationDepts() {
        return this.relationDepts;
    }

    /**
     * 部门角色集合
     */
    public List<DeptRole> getDeptRoles() {
        return this.deptRoles;
    }

    /**
     * 用户集合
     */
    public void setUsers(final List<User> users) {
        this.users = users;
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
    public void setDepts(final List<Dept> depts) {
        this.depts = depts;
    }
    public void setRelationDepts(final List<ParentDept> relationDepts) {
        this.relationDepts = relationDepts;
    }

    /**
     * 部门角色集合
     */
    public void setDeptRoles(final List<DeptRole> deptRoles) {
        this.deptRoles = deptRoles;
    }

    @Override
    public String toString() {
        return "SimpleAuthObject(users=" + this.getUsers() + ", roles=" + this.getRoles() + ", depts=" + this.getDepts() + ", relationDepts=" + this.getRelationDepts() + ", deptRoles=" + this.getDeptRoles() + ")";
    }
}
