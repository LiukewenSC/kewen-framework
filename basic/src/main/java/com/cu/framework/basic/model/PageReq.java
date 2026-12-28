package com.cu.framework.basic.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 分页请求参数，包含页码、页面大小与模糊搜索关键字，并提供从 0 开始的偏移量计算
 * @author kewen
 * @since 2024-08-29
 */
public class PageReq {
    /**
     * 页码，从1开始
     */
    @NotNull
    private Integer page;
    /**
     * 页面大小
     */
    @NotNull
    private Integer size;
    /**
     * 模糊搜索关键字
     */
    protected String search;

    /**
     * 从0开始
     * @return
     */
    public Integer getOffset() {
        return (page - 1) * size;
    }
    public PageReq() {
    }

    /**
     * 页码，从1开始
     */
    public Integer getPage() {
        return this.page;
    }

    /**
     * 页面大小
     */
    public Integer getSize() {
        return this.size;
    }

    /**
     * 模糊搜索关键字
     */
    public String getSearch() {
        return this.search;
    }

    /**
     * 页码，从1开始
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    /**
     * 页面大小
     */
    public void setSize(final Integer size) {
        this.size = size;
    }

    /**
     * 模糊搜索关键字
     */
    public void setSearch(final String search) {
        this.search = search;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PageReq)) return false;
        final PageReq other = (PageReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$search = this.getSearch();
        final Object other$search = other.getSearch();
        if (this$search == null ? other$search != null : !this$search.equals(other$search)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof PageReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $search = this.getSearch();
        result = result * PRIME + ($search == null ? 43 : $search.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PageReq(page=" + this.getPage() + ", size=" + this.getSize() + ", search=" + this.getSearch() + ")";
    }
}
