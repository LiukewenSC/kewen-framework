package com.cu.framework.basic.model;

import com.cu.framework.basic.exception.ErrorType;
import com.cu.framework.basic.logger.trace.TraceResult;
import com.cu.framework.basic.utils.BeanUtil;
import org.junit.Assert;
import org.junit.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

/**
 * 纯数据模型迁移 record 后的转换与统一响应信封契约回归
 */
public class RecordConversionAndEnvelopeContractTest {

    public record SampleRecord(Long id, String name) {
    }

    public static class SourceBean {
        private Long id;
        private String name;

        public SourceBean(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    public static class MutableTarget {
        private Long id;
        private String name;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void beanUtilConvertsIntoRecordAndListOfRecords() {
        SampleRecord record = BeanUtil.toBean(new SourceBean(7L, "alice"), SampleRecord.class);
        Assert.assertEquals(Long.valueOf(7L), record.id());
        Assert.assertEquals("alice", record.name());

        List<SampleRecord> list = BeanUtil.toList(
                Arrays.asList(new SourceBean(1L, "a"), new SourceBean(2L, "b")), SampleRecord.class);
        Assert.assertEquals(2, list.size());
        Assert.assertEquals(Long.valueOf(2L), list.get(1).id());
        Assert.assertEquals("b", list.get(1).name());
    }

    @Test
    public void beanUtilConvertsRecordIntoMutableBean() {
        MutableTarget target = BeanUtil.toBean(new SampleRecord(9L, "bob"), MutableTarget.class);
        Assert.assertEquals(Long.valueOf(9L), target.getId());
        Assert.assertEquals("bob", target.getName());
    }

    @Test
    public void successEnvelopeKeepsNullDataAndOmitsErrorType() {
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(Result.success());

        Assert.assertTrue(json, json.contains("\"code\":200"));
        Assert.assertTrue(json, json.contains("\"success\":true"));
        Assert.assertTrue(json, json.contains("\"message\":\"成功\""));
        Assert.assertTrue(json, json.contains("\"data\":null"));
        Assert.assertFalse(json, json.contains("errorType"));
    }

    @Test
    public void failedEnvelopeCarriesErrorType() {
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(Result.failed(ErrorType.VALIDATION, "参数错误"));

        Assert.assertTrue(json, json.contains("\"success\":false"));
        Assert.assertTrue(json, json.contains("\"errorType\":\"VALIDATION\""));
        Assert.assertTrue(json, json.contains("\"data\":null"));
    }

    @Test
    public void traceResultKeepsEnvelopeContract() {
        ObjectMapper mapper = new ObjectMapper();

        String successJson = mapper.writeValueAsString(TraceResult.of(Result.success(), "trace-1"));
        Assert.assertTrue(successJson, successJson.contains("\"traceId\":\"trace-1\""));
        Assert.assertTrue(successJson, successJson.contains("\"data\":null"));
        Assert.assertFalse(successJson, successJson.contains("errorType"));

        String failedJson = mapper.writeValueAsString(TraceResult.of(
                Result.failed(ErrorType.DATABASE, "数据库操作失败，请稍后重试"), "trace-2"));
        Assert.assertTrue(failedJson, failedJson.contains("\"traceId\":\"trace-2\""));
        Assert.assertTrue(failedJson, failedJson.contains("\"errorType\":\"DATABASE\""));
    }
}
