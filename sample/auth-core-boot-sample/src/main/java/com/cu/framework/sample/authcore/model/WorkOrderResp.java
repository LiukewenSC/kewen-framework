package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.WorkOrder;
import lombok.Data;

import java.util.List;

/**
 * 工单响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class WorkOrderResp {

    /** 主键 */
    private Long id;

    /** 工单标题 */
    private String title;

    /** 归属客户 ID */
    private Long customerId;

    /** 下单客户 ID */
    private Long bookingCustomerId;

    /** 金额 */
    private Integer amount;

    /** 状态 */
    private String status;

    /** 同一归属客户下的工单 */
    private List<WorkOrderResp> sameCustomerOrders;

    public static WorkOrderResp from(WorkOrder workOrder) {
        return BeanUtil.toBean(workOrder, WorkOrderResp.class);
    }
}
