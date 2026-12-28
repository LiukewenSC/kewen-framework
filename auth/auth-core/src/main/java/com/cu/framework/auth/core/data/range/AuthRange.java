package com.cu.framework.auth.core.data.range;

import com.cu.framework.auth.core.entity.FlatteningAuthority;
import java.util.Collection;

/**
 * 范围查询定义
 * @author kewen
 * @since 2024-08-08
 */
class AuthRange {
    /**
     * 应用/模块标识
     */
    private String businessFunction;
    /**
     * 操作 unified  modify update 等
     */
    private String operate;
    /**
     * 表名，在多个表联查的时候指定哪一个表执行
     */
    private String table;
    /**
     * 表别名
     */
    private String tableAlias;
    /**
     * 业务主键名 一般为 id
     */
    private String dataIdColumn;
    /**
     * 用户权限字符串
     */
    private Collection<FlatteningAuthority> authorities;
    /**
     * 权限匹配方式， IN或者exists
     */
    private MatchMethod matchMethod;

    /**
     * 复制出一份不含权限集合的声明副本。
     * 缓存中保存的是多条语句共用的声明模板，执行期必须先复制再写入当次请求的权限集合，
     * 否则会污染缓存、把权限范围跨请求共享。
     * @return 仅含注解静态信息的新实例
     */
    AuthRange copy() {
        return new AuthRange().setBusinessFunction(businessFunction).setOperate(operate).setTable(table).setTableAlias(tableAlias).setDataIdColumn(dataIdColumn).setMatchMethod(matchMethod);
    }
    public AuthRange() {
    }

    /**
     * 应用/模块标识
     */
    public String getBusinessFunction() {
        return this.businessFunction;
    }

    /**
     * 操作 unified  modify update 等
     */
    public String getOperate() {
        return this.operate;
    }

    /**
     * 表名，在多个表联查的时候指定哪一个表执行
     */
    public String getTable() {
        return this.table;
    }

    /**
     * 表别名
     */
    public String getTableAlias() {
        return this.tableAlias;
    }

    /**
     * 业务主键名 一般为 id
     */
    public String getDataIdColumn() {
        return this.dataIdColumn;
    }

    /**
     * 用户权限字符串
     */
    public Collection<FlatteningAuthority> getAuthorities() {
        return this.authorities;
    }

    /**
     * 权限匹配方式， IN或者exists
     */
    public MatchMethod getMatchMethod() {
        return this.matchMethod;
    }

    /**
     * 应用/模块标识
     * @return {@code this}.
     */
    public AuthRange setBusinessFunction(final String businessFunction) {
        this.businessFunction = businessFunction;
        return this;
    }

    /**
     * 操作 unified  modify update 等
     * @return {@code this}.
     */
    public AuthRange setOperate(final String operate) {
        this.operate = operate;
        return this;
    }

    /**
     * 表名，在多个表联查的时候指定哪一个表执行
     * @return {@code this}.
     */
    public AuthRange setTable(final String table) {
        this.table = table;
        return this;
    }

    /**
     * 表别名
     * @return {@code this}.
     */
    public AuthRange setTableAlias(final String tableAlias) {
        this.tableAlias = tableAlias;
        return this;
    }

    /**
     * 业务主键名 一般为 id
     * @return {@code this}.
     */
    public AuthRange setDataIdColumn(final String dataIdColumn) {
        this.dataIdColumn = dataIdColumn;
        return this;
    }

    /**
     * 用户权限字符串
     * @return {@code this}.
     */
    public AuthRange setAuthorities(final Collection<FlatteningAuthority> authorities) {
        this.authorities = authorities;
        return this;
    }

    /**
     * 权限匹配方式， IN或者exists
     * @return {@code this}.
     */
    public AuthRange setMatchMethod(final MatchMethod matchMethod) {
        this.matchMethod = matchMethod;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AuthRange)) return false;
        final AuthRange other = (AuthRange) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$businessFunction = this.getBusinessFunction();
        final Object other$businessFunction = other.getBusinessFunction();
        if (this$businessFunction == null ? other$businessFunction != null : !this$businessFunction.equals(other$businessFunction)) return false;
        final Object this$operate = this.getOperate();
        final Object other$operate = other.getOperate();
        if (this$operate == null ? other$operate != null : !this$operate.equals(other$operate)) return false;
        final Object this$table = this.getTable();
        final Object other$table = other.getTable();
        if (this$table == null ? other$table != null : !this$table.equals(other$table)) return false;
        final Object this$tableAlias = this.getTableAlias();
        final Object other$tableAlias = other.getTableAlias();
        if (this$tableAlias == null ? other$tableAlias != null : !this$tableAlias.equals(other$tableAlias)) return false;
        final Object this$dataIdColumn = this.getDataIdColumn();
        final Object other$dataIdColumn = other.getDataIdColumn();
        if (this$dataIdColumn == null ? other$dataIdColumn != null : !this$dataIdColumn.equals(other$dataIdColumn)) return false;
        final Object this$authorities = this.getAuthorities();
        final Object other$authorities = other.getAuthorities();
        if (this$authorities == null ? other$authorities != null : !this$authorities.equals(other$authorities)) return false;
        final Object this$matchMethod = this.getMatchMethod();
        final Object other$matchMethod = other.getMatchMethod();
        if (this$matchMethod == null ? other$matchMethod != null : !this$matchMethod.equals(other$matchMethod)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof AuthRange;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $businessFunction = this.getBusinessFunction();
        result = result * PRIME + ($businessFunction == null ? 43 : $businessFunction.hashCode());
        final Object $operate = this.getOperate();
        result = result * PRIME + ($operate == null ? 43 : $operate.hashCode());
        final Object $table = this.getTable();
        result = result * PRIME + ($table == null ? 43 : $table.hashCode());
        final Object $tableAlias = this.getTableAlias();
        result = result * PRIME + ($tableAlias == null ? 43 : $tableAlias.hashCode());
        final Object $dataIdColumn = this.getDataIdColumn();
        result = result * PRIME + ($dataIdColumn == null ? 43 : $dataIdColumn.hashCode());
        final Object $authorities = this.getAuthorities();
        result = result * PRIME + ($authorities == null ? 43 : $authorities.hashCode());
        final Object $matchMethod = this.getMatchMethod();
        result = result * PRIME + ($matchMethod == null ? 43 : $matchMethod.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AuthRange(businessFunction=" + this.getBusinessFunction() + ", operate=" + this.getOperate() + ", table=" + this.getTable() + ", tableAlias=" + this.getTableAlias() + ", dataIdColumn=" + this.getDataIdColumn() + ", authorities=" + this.getAuthorities() + ", matchMethod=" + this.getMatchMethod() + ")";
    }
}
