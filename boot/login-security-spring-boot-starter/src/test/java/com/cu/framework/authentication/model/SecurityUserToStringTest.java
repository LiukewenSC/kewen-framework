package com.cu.framework.authentication.model;

import org.junit.Assert;
import org.junit.Test;

/**
 * SecurityUser 敏感字段不进入 toString 测试
 *
 * @author kewen
 * @since 2026-12-26
 */
public class SecurityUserToStringTest {

    @Test
    public void passwordAndTokenAreExcludedFromToString() {
        SecurityUser user = new SecurityUser()
                .setUsername("tester")
                .setPassword("super-secret")
                .setToken("secret-token");
        String text = user.toString();
        Assert.assertFalse(text, text.contains("super-secret"));
        Assert.assertFalse(text, text.contains("secret-token"));
        Assert.assertTrue(text.contains("username=tester"));
    }
}
