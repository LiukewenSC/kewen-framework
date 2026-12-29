package com.cu.framework.basic.logger;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import com.cu.framework.basic.filter.EarlyRequestFilter;
import com.cu.framework.basic.logger.request.RequestLoggerEvent;
import com.cu.framework.basic.logger.request.RequestLogger;
import com.cu.framework.basic.logger.trace.TraceContext;
import com.cu.framework.basic.utils.RequestIpUtil;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 请求日志过滤器，只采集请求元数据，不读取请求头、参数或请求体
 * @author kewen
 * @since 2023-04-26
 */
@Order(3)
public class RequestLoggerFilter implements EarlyRequestFilter, ApplicationEventPublisherAware {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggerFilter.class);
    ApplicationEventPublisher applicationEventPublisher;

    /**
     * 采集请求的 IP、方法、路径与 traceId，放行后统计执行耗时；
     * 在 finally 中打印只含元数据的请求日志，并发布 RequestLoggerEvent 供监听方使用
     */
    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        RequestLogger requestLogger = new RequestLogger()
                .setTraceId(TraceContext.get())
                .setIp(RequestIpUtil.getIp(request))
                .setUrl(request.getRequestURI())
                .setMethod(request.getMethod());
        //记录请求和执行时长
        long start = System.currentTimeMillis();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long end = System.currentTimeMillis();
            int millisecond = (int) (end - start);
            requestLogger.setExecMillisecond(millisecond);
            log.info("请求ip:{},请求方法:{},请求路径:{},traceId:{},耗时:{}ms", requestLogger.getIp(), requestLogger.getMethod(), requestLogger.getUrl(), requestLogger.getTraceId(), requestLogger.getExecMillisecond());
            //发布请求事件
            applicationEventPublisher.publishEvent(new RequestLoggerEvent(requestLogger));
        }
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}
