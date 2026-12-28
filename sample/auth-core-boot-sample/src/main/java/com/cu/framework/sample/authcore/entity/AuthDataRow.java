package com.cu.framework.sample.authcore.entity;

/**
 * 权限槽位表 demo_auth_data 的读回行，只用于观察，不参与框架读写
 *
 * @author kewen
 * @since 2026-10-20
 */
public class AuthDataRow {
    /**
     * 主键
     */
    private Long pk;
    /**
     * 业务功能
     */
    private String bizModule;
    /**
     * 业务数据ID
     */
    private Long bizDataId;
    /**
     * 操作类型
     */
    private String action;
    /**
     * 权限字符串
     */
    private String authStr;
    /**
     * 权限描述
     */
    private String authDesc;
    public AuthDataRow() {
    }

    /**
     * 主键
     */
    public Long getPk() {
        return this.pk;
    }

    /**
     * 业务功能
     */
    public String getBizModule() {
        return this.bizModule;
    }

    /**
     * 业务数据ID
     */
    public Long getBizDataId() {
        return this.bizDataId;
    }

    /**
     * 操作类型
     */
    public String getAction() {
        return this.action;
    }

    /**
     * 权限字符串
     */
    public String getAuthStr() {
        return this.authStr;
    }

    /**
     * 权限描述
     */
    public String getAuthDesc() {
        return this.authDesc;
    }

    /**
     * 主键
     */
    public void setPk(final Long pk) {
        this.pk = pk;
    }

    /**
     * 业务功能
     */
    public void setBizModule(final String bizModule) {
        this.bizModule = bizModule;
    }

    /**
     * 业务数据ID
     */
    public void setBizDataId(final Long bizDataId) {
        this.bizDataId = bizDataId;
    }

    /**
     * 操作类型
     */
    public void setAction(final String action) {
        this.action = action;
    }

    /**
     * 权限字符串
     */
    public void setAuthStr(final String authStr) {
        this.authStr = authStr;
    }

    /**
     * 权限描述
     */
    public void setAuthDesc(final String authDesc) {
        this.authDesc = authDesc;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AuthDataRow)) return false;
        final AuthDataRow other = (AuthDataRow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pk = this.getPk();
        final Object other$pk = other.getPk();
        if (this$pk == null ? other$pk != null : !this$pk.equals(other$pk)) return false;
        final Object this$bizDataId = this.getBizDataId();
        final Object other$bizDataId = other.getBizDataId();
        if (this$bizDataId == null ? other$bizDataId != null : !this$bizDataId.equals(other$bizDataId)) return false;
        final Object this$bizModule = this.getBizModule();
        final Object other$bizModule = other.getBizModule();
        if (this$bizModule == null ? other$bizModule != null : !this$bizModule.equals(other$bizModule)) return false;
        final Object this$action = this.getAction();
        final Object other$action = other.getAction();
        if (this$action == null ? other$action != null : !this$action.equals(other$action)) return false;
        final Object this$authStr = this.getAuthStr();
        final Object other$authStr = other.getAuthStr();
        if (this$authStr == null ? other$authStr != null : !this$authStr.equals(other$authStr)) return false;
        final Object this$authDesc = this.getAuthDesc();
        final Object other$authDesc = other.getAuthDesc();
        if (this$authDesc == null ? other$authDesc != null : !this$authDesc.equals(other$authDesc)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof AuthDataRow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pk = this.getPk();
        result = result * PRIME + ($pk == null ? 43 : $pk.hashCode());
        final Object $bizDataId = this.getBizDataId();
        result = result * PRIME + ($bizDataId == null ? 43 : $bizDataId.hashCode());
        final Object $bizModule = this.getBizModule();
        result = result * PRIME + ($bizModule == null ? 43 : $bizModule.hashCode());
        final Object $action = this.getAction();
        result = result * PRIME + ($action == null ? 43 : $action.hashCode());
        final Object $authStr = this.getAuthStr();
        result = result * PRIME + ($authStr == null ? 43 : $authStr.hashCode());
        final Object $authDesc = this.getAuthDesc();
        result = result * PRIME + ($authDesc == null ? 43 : $authDesc.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AuthDataRow(pk=" + this.getPk() + ", bizModule=" + this.getBizModule() + ", bizDataId=" + this.getBizDataId() + ", action=" + this.getAction() + ", authStr=" + this.getAuthStr() + ", authDesc=" + this.getAuthDesc() + ")";
    }
}
