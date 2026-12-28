package com.cu.framework.auth.rbac.mp.entity;

import org.junit.Assert;
import org.junit.Test;

/**
 * 实体 toString 与敏感字段排除测试
 *
 * @author kewen
 * @since 2026-12-26
 */
public class EntityToStringTest {

    @Test
    public void userEntityProvidesToString() {
        SysUser user = new SysUser().setUsername("tester").setName("Test");
        Assert.assertTrue(user.toString().contains("username=tester"));
    }

    @Test
    public void credentialPasswordIsExcludedFromToString() {
        SysUserCredential credential = new SysUserCredential()
                .setUserId(1L)
                .setPassword("super-secret");
        String text = credential.toString();
        Assert.assertFalse(text, text.contains("super-secret"));
        Assert.assertTrue(text.contains("userId=1"));
    }
}
