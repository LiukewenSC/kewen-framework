package com.cu.framework.sample.basic.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 日期参数绑定模型
 *
 * @param localDate     日期
 * @param localDateTime 日期时间
 * @author kewen
 * @since 2023-04-27
 */
public record LocalDateParam(LocalDate localDate, LocalDateTime localDateTime) {
}
