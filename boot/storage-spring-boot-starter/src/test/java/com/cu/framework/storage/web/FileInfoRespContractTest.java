package com.cu.framework.storage.web;

import com.cu.framework.storage.core.model.FileInfo;
import com.cu.framework.storage.web.model.FileInfoResp;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;
import java.util.TreeSet;

/**
 * FileInfo 响应字段兼容性测试
 *
 * @author kewen
 * @since 2026-12-26
 */
public class FileInfoRespContractTest {

    @Test
    public void responseModelKeepsOriginalFields() {
        Assert.assertEquals(fieldNames(FileInfo.class), fieldNames(FileInfoResp.class));
    }

    private Set<String> fieldNames(Class<?> type) {
        Set<String> fields = new TreeSet<>();
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                fields.add(field.getName());
            }
        }
        return fields;
    }
}
