package com.cu.framework.basic.support.utils;


import com.cu.framework.basic.logger.request.RequestLogger;
import org.junit.Assert;
import org.junit.Test;

public class MdKillerTest {

    @Test
    public void rendersMetadataSections(){
        RequestLogger requestLogger = new RequestLogger()
                .setIp("127.0.0.1")
                .setMethod("POST")
                .setUrl("/test/metadata")
                .setTraceId("trace-1")
                .setExecMillisecond(2000);

        String markdown = MarkdownUtil.of()
                .bigTitle("ip地址")
                .text(requestLogger.getIp())
                .bigTitle("请求方法")
                .text(requestLogger.getMethod())
                .bigTitle("url")
                .text(requestLogger.getUrl())
                .bigTitle("traceId")
                .text(requestLogger.getTraceId())
                .bigTitle("耗时")
                .text(requestLogger.getExecMillisecond() + "ms")
                .build();

        Assert.assertTrue(markdown.contains("127.0.0.1"));
        Assert.assertTrue(markdown.contains("POST"));
        Assert.assertTrue(markdown.contains("/test/metadata"));
        Assert.assertTrue(markdown.contains("trace-1"));
        Assert.assertTrue(markdown.contains("2000ms"));
        Assert.assertFalse(markdown.contains("headers"));
        Assert.assertFalse(markdown.contains("params"));
        Assert.assertFalse(markdown.contains("body"));
    }

}
