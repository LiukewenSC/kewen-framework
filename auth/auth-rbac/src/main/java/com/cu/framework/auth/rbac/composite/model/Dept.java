package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.entity.AbstractIdNameFlagAuthEntity;

/**
 * @author kewen
 * @descrpition
 * @since 2023-12-26
 */
public class Dept extends AbstractIdNameFlagAuthEntity<Long> {
    private static final long serialVersionUID = 6638347959892346419L;

    public Dept() {
        super();
    }

    public Dept(Long id, String name) {
        super();
        this.id = id;
        this.name = name;
    }

    /**
     * 权限标记
     * @return
     */
    @Override
    public String flag() {
        return "DEPT";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Dept)) return false;
        final Dept other = (Dept) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof Dept;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Dept()";
    }
}
