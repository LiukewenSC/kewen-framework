package com.cu.framework.basic.model;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author kewen
 * @descrpition
 * @since 2023-04-06
 */
public class IdsReq {
    /**
     * ID 列表参数，@NotEmpty 非空校验
     */
    @NotEmpty
    protected List<Long> ids;
    public IdsReq() {
    }

    /**
     * ID 列表参数，@NotEmpty 非空校验
     */
    public List<Long> getIds() {
        return this.ids;
    }

    /**
     * ID 列表参数，@NotEmpty 非空校验
     */
    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof IdsReq)) return false;
        final IdsReq other = (IdsReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof IdsReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "IdsReq(ids=" + this.getIds() + ")";
    }
}
