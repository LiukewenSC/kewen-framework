package com.cu.framework.auth.rbac.composite.model;

import com.cu.framework.auth.core.entity.AbstractIdNameFlagAuthEntity;
import java.util.ArrayList;
import java.util.List;

/**
 * @author kewen
 * @descrpition
 * @since 2023-12-26
 */
public class DeptWithParents extends Dept {
    private static final long serialVersionUID = 6638347959892346419L;
    private List<ParentDept> parents = new ArrayList<>();

    public DeptWithParents() {
        super();
    }

    public DeptWithParents(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeptWithParents)) return false;
        final DeptWithParents other = (DeptWithParents) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$parents = this.getParents();
        final Object other$parents = other.getParents();
        if (this$parents == null ? other$parents != null : !this$parents.equals(other$parents)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof DeptWithParents;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $parents = this.getParents();
        result = result * PRIME + ($parents == null ? 43 : $parents.hashCode());
        return result;
    }
    public List<ParentDept> getParents() {
        return this.parents;
    }
    public void setParents(final List<ParentDept> parents) {
        this.parents = parents;
    }

    @Override
    public String toString() {
        return "DeptWithParents(parents=" + this.getParents() + ")";
    }
}
