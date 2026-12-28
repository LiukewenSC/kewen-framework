package com.cu.framework.auth.rbac.extension;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.cu.framework.auth.rbac.model.resp.UserResetPasswordResp;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.auth.rbac.mp.entity.SysUserCredential;
import com.cu.framework.auth.rbac.mp.service.SysUserCredentialMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.basic.exception.BizException;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Proxy;
import java.time.LocalDateTime;

/**
 * 管理员重置用户密码服务测试：密码规则、随机生成、凭证 upsert 与既有状态保留。
 * 通过动态代理模拟领域服务，不依赖数据库。
 *
 * @author kewen
 * @since 2026-12-26
 */
public class RbacOrganizationPasswordResetTest {

    @BeforeClass
    public static void initTableInfo() {
        // 让 Lambda Wrapper 可在无 MyBatis 会话的单元测试中解析实体列名
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), SysUserCredential.class);
    }

    private static final PasswordEncoder ENCODER = new PasswordEncoder() {
        @Override
        public String encode(CharSequence rawPassword) {
            return "ENC(" + rawPassword + ")";
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return encode(rawPassword).equals(encodedPassword);
        }
    };

    private static final class CredentialState {
        SysUserCredential stored;
        int saveCount;
        int updateCount;
        LambdaUpdateWrapper<SysUserCredential> lastUpdateWrapper;
    }

    private static RbacOrganizationService service(SysUser user, CredentialState state) {
        return new RbacOrganizationService(
                userService(user),
                null,
                null,
                null,
                null,
                credentialService(state),
                ENCODER);
    }

    private static SysUserMpService userService(SysUser user) {
        return (SysUserMpService) Proxy.newProxyInstance(
                RbacOrganizationPasswordResetTest.class.getClassLoader(),
                new Class<?>[]{SysUserMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getById":
                            return user != null && user.getId().equals(args[0]) ? user : null;
                        case "toString":
                            return "FakeSysUserMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    @SuppressWarnings("unchecked")
    private static SysUserCredentialMpService credentialService(CredentialState state) {
        return (SysUserCredentialMpService) Proxy.newProxyInstance(
                RbacOrganizationPasswordResetTest.class.getClassLoader(),
                new Class<?>[]{SysUserCredentialMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getOne":
                            if (args.length == 1 && args[0] instanceof Wrapper) {
                                return state.stored;
                            }
                            throw new UnsupportedOperationException("getOne/" + args.length);
                        case "save":
                            state.stored = (SysUserCredential) args[0];
                            state.saveCount++;
                            return true;
                        case "update":
                            state.lastUpdateWrapper = (LambdaUpdateWrapper<SysUserCredential>) args[0];
                            state.updateCount++;
                            return true;
                        case "toString":
                            return "FakeSysUserCredentialMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    private static SysUser user(long id) {
        return new SysUser().setId(id).setUsername("user" + id);
    }

    private static void assertBizException(String expectedMessagePart, Runnable action) {
        try {
            action.run();
            Assert.fail("预期抛出 BizException");
        } catch (BizException ex) {
            if (expectedMessagePart != null) {
                Assert.assertTrue("异常信息应包含: " + expectedMessagePart + "，实际: " + ex.getMessage(),
                        ex.getMessage() != null && ex.getMessage().contains(expectedMessagePart));
            }
        }
    }

    @Test
    public void specifiedPasswordInsertsCredentialAndDoesNotEchoPlaintext() {
        CredentialState state = new CredentialState();
        UserResetPasswordResp resp = service(user(7L), state).resetPassword(7L, "abc123");

        Assert.assertEquals(Boolean.FALSE, resp.getGenerated());
        Assert.assertNull("指定密码时不得回传明文", resp.getPassword());
        Assert.assertEquals(1, state.saveCount);
        Assert.assertEquals(0, state.updateCount);
        Assert.assertEquals(Long.valueOf(7L), state.stored.getUserId());
        Assert.assertEquals("ENC(abc123)", state.stored.getPassword());
        Assert.assertEquals(Boolean.TRUE, state.stored.getEnabled());
    }

    @Test
    public void blankPasswordGeneratesTwelveCharUnambiguousPassword() {
        for (String blank : new String[]{null, "", "   "}) {
            CredentialState state = new CredentialState();
            UserResetPasswordResp resp = service(user(7L), state).resetPassword(7L, blank);

            Assert.assertEquals("空白密码应走后台生成: [" + blank + "]", Boolean.TRUE, resp.getGenerated());
            Assert.assertNotNull(resp.getPassword());
            Assert.assertEquals(12, resp.getPassword().length());
            for (char ch : resp.getPassword().toCharArray()) {
                Assert.assertTrue("生成密码不应包含易混淆字符: " + ch,
                        RbacOrganizationService.GENERATED_PASSWORD_ALPHABET.indexOf(ch) >= 0);
            }
            Assert.assertEquals("存储的应是编码后的生成密码",
                    "ENC(" + resp.getPassword() + ")", state.stored.getPassword());
            Assert.assertEquals(Boolean.TRUE, state.stored.getEnabled());
            Assert.assertEquals(1, state.saveCount);
        }
    }

    @Test
    public void invalidSpecifiedPasswordLengthIsRejectedWithoutTouchingCredential() {
        SysUserCredential existing = new SysUserCredential()
                .setId(1L).setUserId(7L).setPassword("OLD");
        CredentialState state = new CredentialState();
        state.stored = existing;
        RbacOrganizationService service = service(user(7L), state);

        assertBizException("6-64", () -> service.resetPassword(7L, "12345"));
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 65; i++) {
            tooLong.append('a');
        }
        assertBizException("6-64", () -> service.resetPassword(7L, tooLong.toString()));

        Assert.assertEquals("长度非法不应保存新凭证", 0, state.saveCount);
        Assert.assertEquals("长度非法不应更新凭证", 0, state.updateCount);
        Assert.assertEquals("原密码哈希应保持不变", "OLD", state.stored.getPassword());
    }

    @Test
    public void missingUserIsRejectedWithoutTouchingCredential() {
        CredentialState state = new CredentialState();
        assertBizException("用户不存在",
                () -> service(null, state).resetPassword(404L, "abc123"));
        Assert.assertEquals(0, state.saveCount);
        Assert.assertEquals(0, state.updateCount);
        Assert.assertNull(state.stored);
    }

    @Test
    public void existingCredentialIsUpdatedByPasswordOnlyAndKeepsState() {
        LocalDateTime lockedUntil = LocalDateTime.of(2026, 1, 2, 3, 4);
        SysUserCredential existing = new SysUserCredential()
                .setId(99L)
                .setUserId(7L)
                .setPassword("OLD")
                .setEnabled(Boolean.FALSE)
                .setAccountLockedDeadline(lockedUntil);
        CredentialState state = new CredentialState();
        state.stored = existing;

        UserResetPasswordResp resp = service(user(7L), state).resetPassword(7L, "newpass");

        Assert.assertEquals(Boolean.FALSE, resp.getGenerated());
        Assert.assertNull(resp.getPassword());
        Assert.assertEquals("已有凭证应更新而非新增", 0, state.saveCount);
        Assert.assertEquals(1, state.updateCount);
        Assert.assertNotNull(state.lastUpdateWrapper);
        Assert.assertTrue("更新语句只应设置密码字段",
                state.lastUpdateWrapper.getSqlSet().contains("password"));
        Assert.assertTrue("更新参数应使用编码后的新密码",
                state.lastUpdateWrapper.getParamNameValuePairs().containsValue("ENC(newpass)"));
        Assert.assertFalse("重置密码不得自动启用被禁用账号", existing.getEnabled());
        Assert.assertEquals("重置密码不得改动锁定截止时间", lockedUntil, existing.getAccountLockedDeadline());
        Assert.assertEquals("不应直接修改实体上的原密码字段", "OLD", existing.getPassword());
    }
}
