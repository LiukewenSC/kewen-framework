package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.entity.AbstractIdNameFlagAuthEntity;

/**
 * @author kewen
 * @descrpition
 * @since 2023-12-26
 */
public class Role extends AbstractIdNameFlagAuthEntity<Long> {
    private static final long serialVersionUID = 7783176371589001528L;

    public Role() {
        super();
    }

    public Role(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String flag() {
        return "ROLE";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Role)) return false;
        final Role other = (Role) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof Role;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Role()";
    }
}
