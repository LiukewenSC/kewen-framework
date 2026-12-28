package com.cu.framework.auth.core.data;

/**
 * 数据范围数据库字段定义
 * @author kewen
 * @since 2023-12-04
 */
public class AuthDataDO {
    /**
     * 数据权限记录的主键ID。
     * 由查询按列的实际类型读回，删除时原样绑定，不参与业务数据ID的类型判断
     */
    private Object id;
    /**
     * 业务功能
     */
    private String businessFunction;
    /**
     * 业务ID存储，取自查询结果，类型随业务主键
     */
    private Object dataId;
    /**
     * 操作
     */
    private String operate;
    /**
     * 权限存储
     */
    private String authority;
    /**
     * 权限描述
     */
    private String description;

    public AuthDataDO(String businessFunction, Object dataId, String operate, String authority, String description) {
        this.businessFunction = businessFunction;
        this.dataId = dataId;
        this.operate = operate;
        this.authority = authority;
        this.description = description;
    }

    public AuthDataDO(Object id, String businessFunction, Object dataId, String operate, String authority, String description) {
        this(businessFunction, dataId, operate, authority, description);
        this.id = id;
    }

    /**
     * 数据权限记录的主键ID。
     * 由查询按列的实际类型读回，删除时原样绑定，不参与业务数据ID的类型判断
     */
    public Object getId() {
        return this.id;
    }

    /**
     * 业务功能
     */
    public String getBusinessFunction() {
        return this.businessFunction;
    }

    /**
     * 业务ID存储，取自查询结果，类型随业务主键
     */
    public Object getDataId() {
        return this.dataId;
    }

    /**
     * 操作
     */
    public String getOperate() {
        return this.operate;
    }

    /**
     * 权限存储
     */
    public String getAuthority() {
        return this.authority;
    }

    /**
     * 权限描述
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 数据权限记录的主键ID。
     * 由查询按列的实际类型读回，删除时原样绑定，不参与业务数据ID的类型判断
     * @return {@code this}.
     */
    public AuthDataDO setId(final Object id) {
        this.id = id;
        return this;
    }

    /**
     * 业务功能
     * @return {@code this}.
     */
    public AuthDataDO setBusinessFunction(final String businessFunction) {
        this.businessFunction = businessFunction;
        return this;
    }

    /**
     * 业务ID存储，取自查询结果，类型随业务主键
     * @return {@code this}.
     */
    public AuthDataDO setDataId(final Object dataId) {
        this.dataId = dataId;
        return this;
    }

    /**
     * 操作
     * @return {@code this}.
     */
    public AuthDataDO setOperate(final String operate) {
        this.operate = operate;
        return this;
    }

    /**
     * 权限存储
     * @return {@code this}.
     */
    public AuthDataDO setAuthority(final String authority) {
        this.authority = authority;
        return this;
    }

    /**
     * 权限描述
     * @return {@code this}.
     */
    public AuthDataDO setDescription(final String description) {
        this.description = description;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AuthDataDO)) return false;
        final AuthDataDO other = (AuthDataDO) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$businessFunction = this.getBusinessFunction();
        final Object other$businessFunction = other.getBusinessFunction();
        if (this$businessFunction == null ? other$businessFunction != null : !this$businessFunction.equals(other$businessFunction)) return false;
        final Object this$dataId = this.getDataId();
        final Object other$dataId = other.getDataId();
        if (this$dataId == null ? other$dataId != null : !this$dataId.equals(other$dataId)) return false;
        final Object this$operate = this.getOperate();
        final Object other$operate = other.getOperate();
        if (this$operate == null ? other$operate != null : !this$operate.equals(other$operate)) return false;
        final Object this$authority = this.getAuthority();
        final Object other$authority = other.getAuthority();
        if (this$authority == null ? other$authority != null : !this$authority.equals(other$authority)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof AuthDataDO;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $businessFunction = this.getBusinessFunction();
        result = result * PRIME + ($businessFunction == null ? 43 : $businessFunction.hashCode());
        final Object $dataId = this.getDataId();
        result = result * PRIME + ($dataId == null ? 43 : $dataId.hashCode());
        final Object $operate = this.getOperate();
        result = result * PRIME + ($operate == null ? 43 : $operate.hashCode());
        final Object $authority = this.getAuthority();
        result = result * PRIME + ($authority == null ? 43 : $authority.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AuthDataDO(id=" + this.getId() + ", businessFunction=" + this.getBusinessFunction() + ", dataId=" + this.getDataId() + ", operate=" + this.getOperate() + ", authority=" + this.getAuthority() + ", description=" + this.getDescription() + ")";
    }
}
