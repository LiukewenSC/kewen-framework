package com.cu.framework.basic.model;

import jakarta.validation.constraints.NotNull;

/**
 * @author kewen
 * @descrpition
 * @since 2023-04-06
 */
public class IdReq {
    /**
     * ID 参数，@NotNull 非空校验
     */
    @NotNull
    protected Long id;
    public IdReq() {
    }

    /**
     * ID 参数，@NotNull 非空校验
     */
    public Long getId() {
        return this.id;
    }

    /**
     * ID 参数，@NotNull 非空校验
     */
    public void setId(final Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof IdReq)) return false;
        final IdReq other = (IdReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof IdReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "IdReq(id=" + this.getId() + ")";
    }
}
