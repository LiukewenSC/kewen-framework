package com.cu.framework.auth.rbac.security;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.rbac.extension.DictValueService;
import com.cu.framework.authentication.exception.NoLoginException;
import com.cu.framework.authentication.model.SecurityUser;
import com.cu.framework.authentication.model.SecurityUserAuthority;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.Result;
import org.junit.After;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 当前用户端点的身份投影、字典读取与路径契约：只返回页面需要的字段，不泄露密码；
 * 字典读取只读当前登录人本人的 USER 字典指定编码，不挂 @AuthMenu，未登录走 401，加密读取失败不回退。
 *
 * @author kewen
 * @since 2026-10-27
 */
public class RbacCurrentUserEndpointTest {

    @After
    public void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private static void loginAs(long userId) {
        SecurityUser user = new SecurityUser()
                .setId(userId)
                .setUsername("user-" + userId)
                .setUserAuthorities(Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    @Test
    public void returnsIdentityWithoutPassword() {
        SecurityUser user = new SecurityUser()
                .setId(1L)
                .setName("系统用户")
                .setNickName("kewen")
                .setUsername("kewen")
                .setPhone("15708479468")
                .setEmail("kewen@example.com")
                .setAvatarFileId(99L)
                .setGender("1")
                .setPassword("{bcrypt}secret")
                .setLoginTime(LocalDateTime.of(2026, 10, 27, 12, 0, 0))
                .setUserAuthorities(Arrays.asList(new SecurityUserAuthority("ROLE__1", "超级管理员")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));

        Result<RbacCurrentUserResp> result = new RbacCurrentUserEndpoint(new StubDictValueService()).currentUser();

        assertEquals(Integer.valueOf(200), result.getCode());
        RbacCurrentUserResp data = result.getData();
        assertNotNull(data);
        assertEquals(Long.valueOf(1L), data.id());
        assertEquals("系统用户", data.name());
        assertEquals("kewen", data.nickName());
        assertEquals("kewen", data.username());
        assertEquals("15708479468", data.phone());
        assertEquals("kewen@example.com", data.email());
        assertEquals(Long.valueOf(99L), data.avatarFileId());
        assertEquals("1", data.gender());
        assertEquals(1, data.authorities().size());
        assertEquals("ROLE__1", data.authorities().get(0).getAuthority());
        assertEquals(LocalDateTime.of(2026, 10, 27, 12, 0, 0), data.loginTime());
        for (Field field : RbacCurrentUserResp.class.getDeclaredFields()) {
            assertNotEquals("当前用户响应不得包含密码字段", "password", field.getName());
        }
    }

    @Test(expected = NoLoginException.class)
    public void currentUserThrowsNoLoginWhenNotAuthenticated() {
        SecurityContextHolder.clearContext();
        new RbacCurrentUserEndpoint(new StubDictValueService()).currentUser();
    }

    @Test
    public void mappingUsesConfigurableCurrentUserPath() throws NoSuchMethodException {
        GetMapping mapping = RbacCurrentUserEndpoint.class
                .getMethod("currentUser")
                .getAnnotation(GetMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"${cu.security.current-user-url:/currentUser}"}, mapping.value());
    }

    @Test
    public void returnsOnlyRequestedValuesOfCurrentUser() throws Exception {
        loginAs(7L);
        StubDictValueService stub = new StubDictValueService();
        stub.result.put("synologyUsername", "ai-debug");
        stub.result.put("synologyPassword", "test-password");
        RbacCurrentUserEndpoint endpoint = new RbacCurrentUserEndpoint(stub);

        Result<Map<String, String>> result = endpoint.currentUserDicts(
                " synologyUsername, synologyPassword ,synologyUsername,, ");

        assertEquals(Integer.valueOf(200), result.getCode());
        assertEquals("ai-debug", result.getData().get("synologyUsername"));
        assertEquals("test-password", result.getData().get("synologyPassword"));
        assertEquals(2, result.getData().size());
        assertEquals("USER", stub.lastType);
        assertEquals(Long.valueOf(7L), stub.lastTargetId);
        assertEquals(Arrays.asList("synologyUsername", "synologyPassword"), stub.lastCodes);
        assertEquals(1, stub.calls);
    }

    @Test
    public void blankOrMissingCodesReturnEmptyWithoutReading() {
        loginAs(7L);
        StubDictValueService stub = new StubDictValueService();
        stub.result.put("synologyUsername", "ai-debug");
        RbacCurrentUserEndpoint endpoint = new RbacCurrentUserEndpoint(stub);

        assertTrue(endpoint.currentUserDicts(null).getData().isEmpty());
        assertTrue(endpoint.currentUserDicts("   ").getData().isEmpty());
        assertTrue(endpoint.currentUserDicts(" , , ").getData().isEmpty());
        assertEquals("空 codes 不应访问字典策略", 0, stub.calls);
    }

    @Test(expected = NoLoginException.class)
    public void currentUserDictsThrowsNoLoginWhenNotAuthenticated() {
        SecurityContextHolder.clearContext();
        new RbacCurrentUserEndpoint(new StubDictValueService()).currentUserDicts("synologyUsername");
    }

    @Test
    public void encryptedFailurePropagatesWithoutFallback() {
        loginAs(7L);
        StubDictValueService stub = new StubDictValueService();
        stub.failure = new BizException("字典值解密失败");
        RbacCurrentUserEndpoint endpoint = new RbacCurrentUserEndpoint(stub);

        try {
            endpoint.currentUserDicts("synologyPassword");
            fail("解密失败应向上抛出业务异常");
        } catch (BizException ex) {
            assertTrue(ex.getMessage().contains("字典值解密失败"));
        }
        assertEquals(1, stub.calls);
    }

    @Test
    public void currentUserDictsUsesPlaintextChannelForDisplayEncryptedValues() {
        loginAs(9L);
        StubDictValueService stub = new StubDictValueService();
        stub.result.put("phone", "13812345678");
        RbacCurrentUserEndpoint endpoint = new RbacCurrentUserEndpoint(stub);

        Result<Map<String, String>> result = endpoint.currentUserDicts("phone");

        assertEquals(Integer.valueOf(200), result.getCode());
        assertEquals("本人通道返回未脱敏明文", "13812345678", result.getData().get("phone"));
        assertEquals("USER", stub.lastType);
        assertEquals(Long.valueOf(9L), stub.lastTargetId);
        assertEquals(Collections.singletonList("phone"), stub.lastCodes);
        assertEquals(1, stub.calls);
    }

    @Test
    public void dictMappingUsesConfigurablePathAndOnlyCodesParameter() throws Exception {
        Method method = RbacCurrentUserEndpoint.class
                .getMethod("currentUserDicts", String.class);
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"${cu.security.current-user-url:/currentUser}/dicts"}, mapping.value());
        assertEquals("端点只能接收 codes 参数，不能接收目标用户标识", 1, method.getParameterCount());
        RequestParam requestParam = method.getParameters()[0].getAnnotation(RequestParam.class);
        assertNotNull(requestParam);
        assertEquals("codes", requestParam.value());
        assertNull("端点不挂类级 @AuthMenu", RbacCurrentUserEndpoint.class.getAnnotation(AuthMenu.class));
        assertNull("端点不挂方法级 @AuthMenu", method.getAnnotation(AuthMenu.class));
    }

    @Test
    public void securityConfigRegistersEndpointBean() {
        StubDictValueService stub = new StubDictValueService();
        RbacCurrentUserEndpoint endpoint =
                new RbacSecurityConfig().rbacCurrentUserEndpoint(stub);
        assertNotNull(endpoint);
    }

    private static final class StubDictValueService extends DictValueService {
        private String lastType;
        private Long lastTargetId;
        private List<String> lastCodes = Collections.emptyList();
        private final Map<String, String> result = new LinkedHashMap<>();
        private RuntimeException failure;
        private int calls;

        private StubDictValueService() {
            super(null, null, Collections.emptyList(), null, null);
        }

        @Override
        public Map<String, String> mapValuesByTarget(String type, Long targetId, Collection<String> codes) {
            throw new AssertionError("本人通道不得走通用脱敏读取入口");
        }

        @Override
        public Map<String, String> mapPlainValuesByTarget(String type, Long targetId, Collection<String> codes) {
            calls++;
            lastType = type;
            lastTargetId = targetId;
            lastCodes = new ArrayList<>(codes);
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }
}
