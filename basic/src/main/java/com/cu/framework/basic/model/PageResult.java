package com.cu.framework.basic.model;

import java.util.List;

/**
 * @author kewen
 * @descrpition 分页返回
 * @since 2023-03-29
 */
public class PageResult<T> {
    /**
     * 页码
     */
    private Integer page;
    /**
     * 页面大小
     */
    private Integer size;
    /**
     * 总记录数
     */
    private Integer total;
    /**
     * 当前页数据列表
     */
    private List<T> data;

    /**
     * 静态工厂方法，构建分页返回结果
     * @param page 页码
     * @param size 页面大小
     * @param total 总记录数
     * @param data 当前页数据列表
     * @param <T> 数据类型
     * @return 组装完成的分页结果
     */
    public static <T> PageResult<T> of(Integer page, Integer size, Integer total, List<T> data) {
        PageResult<T> result = new PageResult<>();
        result.setPage(page);
        result.setSize(size);
        result.setTotal(total);
        result.setData(data);
        return result;
    }
    public PageResult() {
    }

    /**
     * 页码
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
     * 总记录数
     */
    public Integer getTotal() {
        return this.total;
    }

    /**
     * 当前页数据列表
     */
    public List<T> getData() {
        return this.data;
    }

    /**
     * 页码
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
     * 总记录数
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    /**
     * 当前页数据列表
     */
    public void setData(final List<T> data) {
        this.data = data;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PageResult)) return false;
        final PageResult<?> other = (PageResult<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof PageResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PageResult(page=" + this.getPage() + ", size=" + this.getSize() + ", total=" + this.getTotal() + ", data=" + this.getData() + ")";
    }
}
