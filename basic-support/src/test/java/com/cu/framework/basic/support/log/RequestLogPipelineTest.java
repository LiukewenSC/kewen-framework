package com.cu.framework.basic.support.log;

import com.alibaba.fastjson.JSON;
import com.cu.framework.basic.logger.RequestLoggerFilter;
import com.cu.framework.basic.logger.request.RequestLogger;
import com.cu.framework.basic.logger.request.RequestLoggerEvent;
import com.cu.framework.basic.support.mp.entity.SysRequestLog;
import com.cu.framework.basic.support.mp.service.SysRequestLogMpService;
import com.cu.framework.basic.support.notify.fangtang.FangTangMessageClient;
import com.cu.framework.basic.support.notify.fangtang.FangTangMessageDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 请求经过过滤器进入两个监听器后，敏感内容不会出现在事件、方糖消息或落库记录中
 * @author kewen
 * @since 2026-12-30
 */
public class RequestLogPipelineTest {

    private static final String SENSITIVE_HEADER = "Bearer pipeline-header-secret";
    private static final String SENSITIVE_PARAM = "pipeline-param-secret";
    private static final String SENSITIVE_BODY = "{\"password\":\"pipeline-body-secret\"}";

    @Test
    public void sensitiveRequestContentNeverReachesEventFangTangOrDatabase() throws Exception {
        List<SysRequestLog> saved = new ArrayList<>();
        SysRequestLogMpService service = (SysRequestLogMpService) Proxy.newProxyInstance(
                SysRequestLogMpService.class.getClassLoader(),
                new Class<?>[]{SysRequestLogMpService.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        saved.add((SysRequestLog) args[0]);
                        return true;
                    }
                    return null;
                });
        RequestLogDatabasePersistentListener databaseListener = new RequestLogDatabasePersistentListener(service);
        RecordingFangTangMessageClient client = new RecordingFangTangMessageClient();
        RequestLogFangTangMessageListener fangTangListener = new RequestLogFangTangMessageListener();
        fangTangListener.setFangTangMessageClient(client);
        fangTangListener.applicationName = "sample";

        List<RequestLoggerEvent> events = new ArrayList<>();
        ApplicationEventPublisher publisher = event -> {
            RequestLoggerEvent loggerEvent = (RequestLoggerEvent) event;
            events.add(loggerEvent);
            fangTangListener.onApplicationEvent(loggerEvent);
            databaseListener.onApplicationEvent(loggerEvent);
        };
        RequestLoggerFilter filter = new RequestLoggerFilter();
        filter.setApplicationEventPublisher(publisher);

        byte[] originalBody = SENSITIVE_BODY.getBytes(StandardCharsets.UTF_8);
        HttpServletRequest request = request(originalBody);
        FilterChain chain = (req, res) -> Assert.assertArrayEquals(originalBody, req.getInputStream().readAllBytes());
        filter.doFilter(request, response(), chain);

        Assert.assertEquals(1, events.size());
        RequestLogger requestLogger = events.get(0).getRequestLogger();
        Assert.assertEquals(1, saved.size());
        Assert.assertEquals(1, client.messages.size());

        String eventText = requestLogger.toString();
        String fangTangText = JSON.toJSONString(client.messages.get(0));
        String databaseText = JSON.toJSONString(saved.get(0));
        for (String outlet : List.of(eventText, fangTangText, databaseText)) {
            Assert.assertTrue(outlet.contains("203.0.113.77"));
            Assert.assertFalse(outlet.contains("pipeline-header-secret"));
            Assert.assertFalse(outlet.contains(SENSITIVE_PARAM));
            Assert.assertFalse(outlet.contains("pipeline-body-secret"));
        }
        Assert.assertTrue(fangTangText.contains("/api/pipeline"));
        Assert.assertTrue(databaseText.contains("/api/pipeline"));
    }

    private HttpServletRequest request(byte[] body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", SENSITIVE_HEADER);
        headers.put("x-forwarded-for", "203.0.113.77");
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
                    case "getRequestURI" -> "/api/pipeline";
                    case "getMethod" -> "POST";
                    case "getRemoteAddr" -> "203.0.113.77";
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

    private static class RecordingFangTangMessageClient extends FangTangMessageClient {
        private final List<FangTangMessageDTO> messages = new ArrayList<>();

        @Override
        public void sendMessage(FangTangMessageDTO entity) {
            messages.add(entity);
        }
    }
}
