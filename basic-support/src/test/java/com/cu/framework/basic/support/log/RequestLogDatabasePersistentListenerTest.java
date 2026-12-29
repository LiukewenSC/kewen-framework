package com.cu.framework.basic.support.log;

import com.alibaba.fastjson.JSON;
import com.cu.framework.basic.logger.request.RequestLogger;
import com.cu.framework.basic.support.mp.entity.SysRequestLog;
import com.cu.framework.basic.support.mp.service.SysRequestLogMpService;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 请求日志落库只持久化元数据的契约
 * @author kewen
 * @since 2026-12-30
 */
public class RequestLogDatabasePersistentListenerTest {

    @Test
    public void persistsMetadataOnly() throws Exception {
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
        RequestLogDatabasePersistentListener listener = new RequestLogDatabasePersistentListener(service);

        listener.save(new RequestLogger()
                .setIp("198.51.100.7")
                .setMethod("PUT")
                .setUrl("/api/profile")
                .setTraceId("trace-db")
                .setExecMillisecond(45));

        Assert.assertEquals(1, saved.size());
        SysRequestLog log = saved.get(0);
        Assert.assertEquals("198.51.100.7", log.getIpAddress());
        Assert.assertEquals("PUT", log.getMethod());
        Assert.assertEquals("/api/profile", log.getApi_path());
        Assert.assertEquals("trace-db", log.getTraceId());
        Assert.assertEquals(Integer.valueOf(45), log.getMillisecond());
        List<String> fieldNames = Arrays.stream(SysRequestLog.class.getDeclaredFields()).map(Field::getName).toList();
        Assert.assertFalse(fieldNames.contains("params"));
        Assert.assertFalse(fieldNames.contains("body"));
        Assert.assertFalse(JSON.toJSONString(log).contains("params"));
        Assert.assertFalse(JSON.toJSONString(log).contains("body"));
    }
}
