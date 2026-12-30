package com.cu.framework.basic.utils;

import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.exception.JsonException;
import org.junit.Assert;
import org.junit.Test;
import tools.jackson.core.type.TypeReference;

import java.util.Arrays;
import java.util.List;

/**
 * JsonUtil 测试：序列化、反序列化、泛型集合、空值与失败异常类型
 *
 * @author kewen
 * @since 2026-12-30
 */
public class JsonUtilTest {

    public record MaskConfig(String type, Integer prefix, Integer suffix) {
    }

    public static class BrokenBean {
        public String getValue() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void serializesAndDeserializesRecord() {
        MaskConfig config = new MaskConfig("PHONE", null, null);

        String json = JsonUtil.toJson(config);

        Assert.assertEquals("{\"type\":\"PHONE\",\"prefix\":null,\"suffix\":null}", json);
        Assert.assertEquals(config, JsonUtil.fromJson(json, MaskConfig.class));
        Assert.assertEquals(new MaskConfig("CUSTOM", 2, 1),
                JsonUtil.fromJson("{\"type\":\"CUSTOM\",\"prefix\":2,\"suffix\":1}", MaskConfig.class));
    }

    @Test
    public void deserializesGenericCollection() {
        List<MaskConfig> configs = JsonUtil.fromJson(
                "[{\"type\":\"PHONE\"},{\"type\":\"CUSTOM\",\"prefix\":2,\"suffix\":1}]",
                new TypeReference<List<MaskConfig>>() {
                });
        Assert.assertEquals(Arrays.asList(new MaskConfig("PHONE", null, null),
                new MaskConfig("CUSTOM", 2, 1)), configs);
    }

    @Test
    public void nullAndBlankInputsReturnNull() {
        Assert.assertNull(JsonUtil.toJson(null));
        Assert.assertNull(JsonUtil.fromJson(null, MaskConfig.class));
        Assert.assertNull(JsonUtil.fromJson("   ", MaskConfig.class));
        Assert.assertNull(JsonUtil.fromJson(null, new TypeReference<List<MaskConfig>>() {
        }));
    }

    @Test
    public void invalidJsonThrowsJsonExceptionNotBizException() {
        try {
            JsonUtil.fromJson("{bad-json", MaskConfig.class);
            Assert.fail("非法 JSON 应抛 JsonException");
        } catch (JsonException ex) {
            Assert.assertEquals("JSON反序列化失败", ex.getMessage());
            Assert.assertNotNull(ex.getCause());
            Assert.assertFalse("JsonUtil 不应抛出业务异常", BizException.class.isInstance(ex));
        }
        try {
            JsonUtil.fromJson("[bad-json", new TypeReference<List<MaskConfig>>() {
            });
            Assert.fail("非法集合 JSON 应抛 JsonException");
        } catch (JsonException ex) {
            Assert.assertEquals("JSON反序列化失败", ex.getMessage());
            Assert.assertFalse(BizException.class.isInstance(ex));
        }
    }

    @Test
    public void serializationFailureThrowsJsonExceptionNotBizException() {
        try {
            JsonUtil.toJson(new BrokenBean());
            Assert.fail("序列化失败应抛 JsonException");
        } catch (JsonException ex) {
            Assert.assertEquals("JSON序列化失败", ex.getMessage());
            Assert.assertNotNull(ex.getCause());
            Assert.assertFalse("JsonUtil 不应抛出业务异常", BizException.class.isInstance(ex));
        }
    }
}
