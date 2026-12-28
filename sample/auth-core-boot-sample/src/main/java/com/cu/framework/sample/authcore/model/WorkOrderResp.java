package com.cu.framework.sample.authcore.model;

import com.cu.framework.basic.utils.BeanUtil;
import com.cu.framework.sample.authcore.entity.WorkOrder;

import java.util.List;

/**
 * 工单响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
public record WorkOrderResp(
        Long id,
        String title,
        Long customerId,
        Long bookingCustomerId,
        Integer amount,
        String status,
        List<WorkOrderResp> sameCustomerOrders) {

    public static WorkOrderResp from(WorkOrder workOrder) {
        return BeanUtil.toBean(workOrder, WorkOrderResp.class);
    }
}
