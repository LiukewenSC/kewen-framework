package com.cu.framework.basic.support.log.persistent;

import java.time.LocalDate;

/**
 * 按天粒度的访问统计结果，由 {@link RequestLogService#visitStatistic} 基于请求日志表汇总得到
 *
 * @param day       统计所属的日期
 * @param ipCount   当日去重后的访问 IP 数
 * @param userCount 当日去重后的访问用户数
 * @author kewen
 * @since 2023-04-27
 */
public record TodayStatisticResp(LocalDate day, Integer ipCount, Integer userCount) {
}
