package com.cu.framework.basic.support;

import com.cu.framework.basic.model.Result;
import com.cu.framework.basic.support.log.persistent.RequestLogService;
import com.cu.framework.basic.support.log.persistent.TodayStatisticResp;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;

/**
 * @author kewen
 * @since 2023-04-27
 */
@RestController
@RequestMapping("/request")
public class BasicSupportEndpoint {
    private final RequestLogService requestLogService;

    /**
     * 访问统计
     * @return
     */
    @GetMapping("/visitStatistic")
    public Result<List<TodayStatisticResp>> visitStatistic(@RequestParam(value = "startDate", required = false) LocalDate startDate, @RequestParam(value = "endDate", required = false) LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now();
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<TodayStatisticResp> resp = requestLogService.visitStatistic(startDate, endDate);
        return Result.success(resp);
    }
    public BasicSupportEndpoint(final RequestLogService requestLogService) {
        this.requestLogService = requestLogService;
    }
}
