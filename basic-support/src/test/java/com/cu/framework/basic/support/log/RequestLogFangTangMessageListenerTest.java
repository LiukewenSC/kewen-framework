package com.cu.framework.basic.support.log;

import com.cu.framework.basic.logger.request.RequestLogger;
import com.cu.framework.basic.logger.request.RequestLoggerEvent;
import com.cu.framework.basic.support.notify.fangtang.FangTangMessageClient;
import com.cu.framework.basic.support.notify.fangtang.FangTangMessageDTO;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * 方糖监听器只推送元数据的契约
 * @author kewen
 * @since 2026-12-30
 */
public class RequestLogFangTangMessageListenerTest {

    @Test
    public void pushesMetadataOnlyAndDeduplicatesByIp() {
        RecordingFangTangMessageClient client = new RecordingFangTangMessageClient();
        RequestLogFangTangMessageListener listener = new RequestLogFangTangMessageListener();
        listener.setFangTangMessageClient(client);
        listener.applicationName = "sample";

        RequestLogger requestLogger = new RequestLogger()
                .setIp("203.0.113.10")
                .setMethod("POST")
                .setUrl("/api/orders")
                .setTraceId("trace-fangtang")
                .setExecMillisecond(321);
        listener.onApplicationEvent(new RequestLoggerEvent(requestLogger));
        listener.onApplicationEvent(new RequestLoggerEvent(requestLogger));

        Assert.assertEquals(1, client.messages.size());
        FangTangMessageDTO message = client.messages.get(0);
        Assert.assertTrue(message.title().contains("sample"));
        Assert.assertTrue(message.title().contains("203.0.113.10"));
        String desp = message.desp();
        Assert.assertTrue(desp.contains("203.0.113.10"));
        Assert.assertTrue(desp.contains("POST"));
        Assert.assertTrue(desp.contains("/api/orders"));
        Assert.assertTrue(desp.contains("trace-fangtang"));
        Assert.assertTrue(desp.contains("321ms"));
        Assert.assertFalse(desp.contains("headers"));
        Assert.assertFalse(desp.contains("params"));
        Assert.assertFalse(desp.contains("body"));
        Assert.assertFalse(desp.contains("Authorization"));
        Assert.assertFalse(desp.contains("password"));
    }

    private static class RecordingFangTangMessageClient extends FangTangMessageClient {
        private final List<FangTangMessageDTO> messages = new ArrayList<>();

        @Override
        public void sendMessage(FangTangMessageDTO entity) {
            messages.add(entity);
        }
    }
}
