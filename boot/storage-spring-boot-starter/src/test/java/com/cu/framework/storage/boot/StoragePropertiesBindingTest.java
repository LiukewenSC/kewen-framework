package com.cu.framework.storage.boot;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * StorageProperties 配置绑定兼容性测试
 *
 * @author kewen
 * @since 2026-12-26
 */
public class StoragePropertiesBindingTest {

    private StorageProperties bind(Map<String, String> properties) {
        ConfigurationPropertySource source = new MapConfigurationPropertySource(properties);
        return new Binder(source)
                .bind("cu.storage", Bindable.of(StorageProperties.class))
                .get();
    }

    @Test
    public void legacyIsPublicKeyStillBinds() {
        Map<String, String> properties = new LinkedHashMap<>();
        properties.put("cu.storage.is-public", "false");
        Assert.assertEquals(Boolean.FALSE, bind(properties).getPublicSpaceEnabled());
    }

    @Test
    public void canonicalPublicSpaceEnabledKeyBinds() {
        Map<String, String> properties = new LinkedHashMap<>();
        properties.put("cu.storage.public-space-enabled", "false");
        Assert.assertEquals(Boolean.FALSE, bind(properties).getPublicSpaceEnabled());
    }
}
