package com.cu.framework.sample.authcore.entity;

import java.util.List;

/**
 * 示例业务表 demo_work_order 的行。
 * <p>
 * 两个客户外键分别指向 demo_customer 的两个别名实例，用于验证 tableAlias 能把权限条件
 * 精确挂到同表的那一个实例上；sameCustomerOrders 由映射文件的嵌套查询填充，用于验证嵌套声明
 *
 * @author kewen
 * @since 2026-10-20
 */
public class WorkOrder {
    /**
     * 主键，同时是数据权限里的业务数据ID
     */
    private Long id;
    /**
     * 工单标题
     */
    private String title;
    /**
     * 归属客户ID，多表语句中的别名 cu
     */
    private Long customerId;
    /**
     * 下单客户ID，多表语句中的别名 cb
     */
    private Long bookingCustomerId;
    /**
     * 金额
     */
    private Integer amount;
    /**
     * 状态
     */
    private String status;
    /**
     * 同一归属客户下的工单，由被声明的嵌套查询填充
     */
    private List<WorkOrder> sameCustomerOrders;
    public WorkOrder() {
    }

    /**
     * 主键，同时是数据权限里的业务数据ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 工单标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 归属客户ID，多表语句中的别名 cu
     */
    public Long getCustomerId() {
        return this.customerId;
    }

    /**
     * 下单客户ID，多表语句中的别名 cb
     */
    public Long getBookingCustomerId() {
        return this.bookingCustomerId;
    }

    /**
     * 金额
     */
    public Integer getAmount() {
        return this.amount;
    }

    /**
     * 状态
     */
    public String getStatus() {
        return this.status;
    }

    /**
     * 同一归属客户下的工单，由被声明的嵌套查询填充
     */
    public List<WorkOrder> getSameCustomerOrders() {
        return this.sameCustomerOrders;
    }

    /**
     * 主键，同时是数据权限里的业务数据ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 工单标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 归属客户ID，多表语句中的别名 cu
     */
    public void setCustomerId(final Long customerId) {
        this.customerId = customerId;
    }

    /**
     * 下单客户ID，多表语句中的别名 cb
     */
    public void setBookingCustomerId(final Long bookingCustomerId) {
        this.bookingCustomerId = bookingCustomerId;
    }

    /**
     * 金额
     */
    public void setAmount(final Integer amount) {
        this.amount = amount;
    }

    /**
     * 状态
     */
    public void setStatus(final String status) {
        this.status = status;
    }

    /**
     * 同一归属客户下的工单，由被声明的嵌套查询填充
     */
    public void setSameCustomerOrders(final List<WorkOrder> sameCustomerOrders) {
        this.sameCustomerOrders = sameCustomerOrders;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WorkOrder)) return false;
        final WorkOrder other = (WorkOrder) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$customerId = this.getCustomerId();
        final Object other$customerId = other.getCustomerId();
        if (this$customerId == null ? other$customerId != null : !this$customerId.equals(other$customerId)) return false;
        final Object this$bookingCustomerId = this.getBookingCustomerId();
        final Object other$bookingCustomerId = other.getBookingCustomerId();
        if (this$bookingCustomerId == null ? other$bookingCustomerId != null : !this$bookingCustomerId.equals(other$bookingCustomerId)) return false;
        final Object this$amount = this.getAmount();
        final Object other$amount = other.getAmount();
        if (this$amount == null ? other$amount != null : !this$amount.equals(other$amount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$sameCustomerOrders = this.getSameCustomerOrders();
        final Object other$sameCustomerOrders = other.getSameCustomerOrders();
        if (this$sameCustomerOrders == null ? other$sameCustomerOrders != null : !this$sameCustomerOrders.equals(other$sameCustomerOrders)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof WorkOrder;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $customerId = this.getCustomerId();
        result = result * PRIME + ($customerId == null ? 43 : $customerId.hashCode());
        final Object $bookingCustomerId = this.getBookingCustomerId();
        result = result * PRIME + ($bookingCustomerId == null ? 43 : $bookingCustomerId.hashCode());
        final Object $amount = this.getAmount();
        result = result * PRIME + ($amount == null ? 43 : $amount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $sameCustomerOrders = this.getSameCustomerOrders();
        result = result * PRIME + ($sameCustomerOrders == null ? 43 : $sameCustomerOrders.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WorkOrder(id=" + this.getId() + ", title=" + this.getTitle() + ", customerId=" + this.getCustomerId() + ", bookingCustomerId=" + this.getBookingCustomerId() + ", amount=" + this.getAmount() + ", status=" + this.getStatus() + ", sameCustomerOrders=" + this.getSameCustomerOrders() + ")";
    }
}
