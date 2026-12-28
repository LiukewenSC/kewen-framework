package com.cu.framework.sample.authcore.entity;

/**
 * 一条"某张表现在有多少行"的观察结果，用于验证种子脚本可重复执行不产生重复行
 *
 * @author kewen
 * @since 2026-10-20
 */
public class TableCount {
    /**
     * 表名
     */
    private String tableName;
    /**
     * 行数
     */
    private Integer rowCount;
    public TableCount() {
    }

    /**
     * 表名
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 行数
     */
    public Integer getRowCount() {
        return this.rowCount;
    }

    /**
     * 表名
     */
    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    /**
     * 行数
     */
    public void setRowCount(final Integer rowCount) {
        this.rowCount = rowCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TableCount)) return false;
        final TableCount other = (TableCount) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$rowCount = this.getRowCount();
        final Object other$rowCount = other.getRowCount();
        if (this$rowCount == null ? other$rowCount != null : !this$rowCount.equals(other$rowCount)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof TableCount;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $rowCount = this.getRowCount();
        result = result * PRIME + ($rowCount == null ? 43 : $rowCount.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TableCount(tableName=" + this.getTableName() + ", rowCount=" + this.getRowCount() + ")";
    }
}
