package com.cu.framework.sample.authcore.entity;

/**
 * 示例业务表 demo_asset 的行。主键列名故意不是 id，用于验证 dataIdColumn 声明
 *
 * @author kewen
 * @since 2026-10-20
 */
public class Asset {
    /**
     * 主键，列名 asset_id
     */
    private Long assetId;
    /**
     * 资产名称
     */
    private String name;
    /**
     * 所属部门
     */
    private String dept;
    public Asset() {
    }

    /**
     * 主键，列名 asset_id
     */
    public Long getAssetId() {
        return this.assetId;
    }

    /**
     * 资产名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 所属部门
     */
    public String getDept() {
        return this.dept;
    }

    /**
     * 主键，列名 asset_id
     */
    public void setAssetId(final Long assetId) {
        this.assetId = assetId;
    }

    /**
     * 资产名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 所属部门
     */
    public void setDept(final String dept) {
        this.dept = dept;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Asset)) return false;
        final Asset other = (Asset) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$assetId = this.getAssetId();
        final Object other$assetId = other.getAssetId();
        if (this$assetId == null ? other$assetId != null : !this$assetId.equals(other$assetId)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$dept = this.getDept();
        final Object other$dept = other.getDept();
        if (this$dept == null ? other$dept != null : !this$dept.equals(other$dept)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof Asset;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $assetId = this.getAssetId();
        result = result * PRIME + ($assetId == null ? 43 : $assetId.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $dept = this.getDept();
        result = result * PRIME + ($dept == null ? 43 : $dept.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "Asset(assetId=" + this.getAssetId() + ", name=" + this.getName() + ", dept=" + this.getDept() + ")";
    }
}
