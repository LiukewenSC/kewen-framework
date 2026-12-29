package com.cu.framework.basic.logger;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.cu.framework.basic.logger.request.RequestLogger;
import com.cu.framework.basic.logger.request.RequestLoggerEvent;
import com.cu.framework.basic.logger.trace.TraceContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 请求日志过滤器的元数据采集与本地日志脱敏契约
 * @author kewen
 * @since 2026-12-30
 */
public class RequestLoggerFilterTest {

    private static final String SENSITIVE_HEADER = "Bearer header-secret";
    private static final String SENSITIVE_PARAM = "param-secret";
    private static final String SENSITIVE_BODY = "{\"password\":\"body-secret\"}";

    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    private final Logger filterLogger = (Logger) LoggerFactory.getLogger(RequestLoggerFilter.class);
    private Level previousLevel;

    @After
    public void tearDown() {
        TraceContext.remove();
        if (appender.isStarted()) {
            appender.stop();
        }
        filterLogger.detachAppender(appender);
        if (previousLevel != null) {
            filterLogger.setLevel(previousLevel);
        }
    }

    @Test
    public void capturesMetadataOnlyAndKeepsRequestBodyReadable() throws Exception {
        TraceContext.set("trace-request-log");
        appender.start();
        previousLevel = filterLogger.getLevel();
        filterLogger.setLevel(Level.INFO);
        filterLogger.addAppender(appender);

        byte[] originalBody = SENSITIVE_BODY.getBytes(StandardCharsets.UTF_8);
        HttpServletRequest request = request(originalBody);
        AtomicReference<HttpServletRequest> downstreamRequest = new AtomicReference<>();
        AtomicReference<byte[]> downstreamBody = new AtomicReference<>();
        FilterChain chain = (req, res) -> {
            downstreamRequest.set((HttpServletRequest) req);
            downstreamBody.set(req.getInputStream().readAllBytes());
        };

        List<Object> events = new ArrayList<>();
        ApplicationEventPublisher publisher = events::add;
        RequestLoggerFilter filter = new RequestLoggerFilter();
        filter.setApplicationEventPublisher(publisher);
        filter.doFilter(request, response(), chain);

        Assert.assertSame("过滤器不应再包装原始请求", request, downstreamRequest.get());
        Assert.assertArrayEquals("业务链路应读取到原始请求体", originalBody, downstreamBody.get());
        Assert.assertEquals(1, events.size());
        RequestLoggerEvent event = (RequestLoggerEvent) events.get(0);
        RequestLogger logger = event.getRequestLogger();
        Assert.assertEquals("trace-request-log", logger.getTraceId());
        Assert.assertEquals("10.0.0.1", logger.getIp());
        Assert.assertEquals("POST", logger.getMethod());
        Assert.assertEquals("/test/sensitive", logger.getUrl());
        Assert.assertTrue(logger.getExecMillisecond() >= 0);
        Assert.assertFalse(logger.toString().contains("header-secret"));
        Assert.assertFalse(logger.toString().contains(SENSITIVE_PARAM));
        Assert.assertFalse(logger.toString().contains("body-secret"));

        Assert.assertFalse(appender.list.isEmpty());
        for (ILoggingEvent logEvent : appender.list) {
            String message = logEvent.getFormattedMessage();
            Assert.assertTrue(message.contains("10.0.0.1"));
            Assert.assertTrue(message.contains("POST"));
            Assert.assertTrue(message.contains("/test/sensitive"));
            Assert.assertTrue(message.contains("trace-request-log"));
            Assert.assertFalse(message.contains("header-secret"));
            Assert.assertFalse(message.contains(SENSITIVE_PARAM));
            Assert.assertFalse(message.contains("body-secret"));
        }
    }

    private HttpServletRequest request(byte[] body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", SENSITIVE_HEADER);
        headers.put("x-forwarded-for", "10.0.0.1");
        Map<String, String[]> parameters = Collections.singletonMap("token", new String[]{SENSITIVE_PARAM});
        ByteArrayInputStream bodyStream = new ByteArrayInputStream(body);
        ServletInputStream inputStream = new ServletInputStream() {
            @Override
            public int read() {
                return bodyStream.read();
            }

            @Override
            public boolean isFinished() {
                return bodyStream.available() == 0;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
            }
        };
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getHeader" -> headers.get((String) args[0]);
                    case "getHeaderNames" -> Collections.enumeration(headers.keySet());
                    case "getParameterMap" -> parameters;
                    case "getContentType" -> "application/json";
                    case "getInputStream" -> inputStream;
                    case "getRequestURI" -> "/test/sensitive";
                    case "getMethod" -> "POST";
                    case "getRemoteAddr" -> "10.0.0.1";
                    default -> method.getReturnType().isPrimitive() ? primitiveDefault(method.getReturnType()) : null;
                });
    }

    private HttpServletResponse response() {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> method.getReturnType().isPrimitive() ? primitiveDefault(method.getReturnType()) : null);
    }

    private Object primitiveDefault(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        if (type == char.class) return '\0';
        return null;
    }
}
