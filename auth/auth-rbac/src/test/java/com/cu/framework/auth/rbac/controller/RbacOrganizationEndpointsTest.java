package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.core.menu.MenuApiEntity;
import com.cu.framework.auth.core.menu.MenuApiGeneratorProcessor;
import com.cu.framework.auth.rbac.extension.RbacMenuApiService;
import com.cu.framework.auth.rbac.model.MenuTypeConstant;
import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.req.UserResetPasswordReq;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 组织机构关联端点路径与注解约束测试：固定字面量路径、无路径变量、继承父菜单权限
 *
 * @author kewen
 * @since 2026-12-26
 */
public class RbacOrganizationEndpointsTest {

    private static final Pattern FIXED_PATH = Pattern.compile("^[A-Z]+ /[a-zA-Z0-9_./-]+$");

    private static Map<String, Method> endpointMethods(Class<?> controllerClass) throws NoSuchFieldException {
        RequestMapping classMapping = controllerClass.getAnnotation(RequestMapping.class);
        Assert.assertNotNull("控制器应声明类级 RequestMapping", classMapping);
        String prefix = classMapping.value().length > 0 ? classMapping.value()[0] : "";
        Map<String, Method> result = new LinkedHashMap<>();
        // 使用声明方法父类遍历以兼容代理类
        for (Method method : controllerClass.getDeclaredMethods()) {
            GetMapping get = method.getAnnotation(GetMapping.class);
            PostMapping post = method.getAnnotation(PostMapping.class);
            if (get == null && post == null) {
                continue;
            }
            String httpMethod = get != null ? "GET" : "POST";
            String[] paths = get != null ? get.value() : post.value();
            for (String path : paths) {
                result.put(httpMethod + " " + prefix + path, method);
            }
        }
        return result;
    }

    @Test
    public void allOrganizationEndpointsUseFixedLiteralPathsWithoutPathVariables() throws Exception {
        for (Class<?> controller : new Class<?>[]{
                RbacUserController.class, RbacRoleController.class, RbacDeptController.class}) {
            for (String endpoint : endpointMethods(controller).keySet()) {
                Assert.assertTrue("接口路径不得包含路径变量或占位符: " + endpoint,
                        FIXED_PATH.matcher(endpoint).matches());
            }
        }
    }

    @Test
    public void newAssociationEndpointsExist() throws Exception {
        Map<String, Method> userEndpoints = endpointMethods(RbacUserController.class);
        Assert.assertTrue(userEndpoints.containsKey("GET /rbac/user/dept/list"));
        Assert.assertTrue(userEndpoints.containsKey("POST /rbac/user/dept/save"));
        Assert.assertTrue(userEndpoints.containsKey("GET /rbac/user/detail/list"));
        Assert.assertTrue(userEndpoints.containsKey("GET /rbac/user/detail/page"));
        Assert.assertTrue("既有用户轻量列表端点必须保留", userEndpoints.containsKey("GET /rbac/user/list"));
        Assert.assertTrue("既有用户轻量分页端点必须保留", userEndpoints.containsKey("GET /rbac/user/page"));

        Map<String, Method> roleEndpoints = endpointMethods(RbacRoleController.class);
        Assert.assertTrue(roleEndpoints.containsKey("GET /rbac/role/user/list"));
        Assert.assertTrue(roleEndpoints.containsKey("POST /rbac/role/user/save"));
        Assert.assertTrue(roleEndpoints.containsKey("GET /rbac/role/detail/list"));
        Assert.assertTrue(roleEndpoints.containsKey("GET /rbac/role/detail/page"));
        Assert.assertTrue("既有角色轻量列表端点必须保留", roleEndpoints.containsKey("GET /rbac/role/list"));
        Assert.assertTrue("既有角色轻量分页端点必须保留", roleEndpoints.containsKey("GET /rbac/role/page"));

        Map<String, Method> deptEndpoints = endpointMethods(RbacDeptController.class);
        Assert.assertTrue(deptEndpoints.containsKey("GET /rbac/dept/user/list"));
        Assert.assertTrue(deptEndpoints.containsKey("GET /rbac/dept/detail/list"));
        Assert.assertTrue(deptEndpoints.containsKey("GET /rbac/dept/detail/page"));
        Assert.assertTrue("既有部门轻量列表端点必须保留", deptEndpoints.containsKey("GET /rbac/dept/list"));
        Assert.assertTrue("既有部门轻量分页端点必须保留", deptEndpoints.containsKey("GET /rbac/dept/page"));
    }

    @Test
    public void newAssociationEndpointsAreGovernedByAuthMenu() throws Exception {
        assertAuthMenu(new Method[]{
                endpointMethods(RbacUserController.class).get("GET /rbac/user/dept/list"),
                endpointMethods(RbacUserController.class).get("POST /rbac/user/dept/save"),
                endpointMethods(RbacUserController.class).get("GET /rbac/user/detail/list"),
                endpointMethods(RbacUserController.class).get("GET /rbac/user/detail/page"),
                endpointMethods(RbacUserController.class).get("POST /rbac/user/resetPassword"),
                endpointMethods(RbacRoleController.class).get("GET /rbac/role/user/list"),
                endpointMethods(RbacRoleController.class).get("POST /rbac/role/user/save"),
                endpointMethods(RbacRoleController.class).get("GET /rbac/role/detail/list"),
                endpointMethods(RbacRoleController.class).get("GET /rbac/role/detail/page"),
                endpointMethods(RbacDeptController.class).get("GET /rbac/dept/user/list"),
                endpointMethods(RbacDeptController.class).get("GET /rbac/dept/detail/list"),
                endpointMethods(RbacDeptController.class).get("GET /rbac/dept/detail/page")
        });
    }

    @Test
    public void resetPasswordEndpointUsesFixedPathAndInheritsRbacUserParent() throws Exception {
        Method method = endpointMethods(RbacUserController.class).get("POST /rbac/user/resetPassword");
        Assert.assertNotNull("应存在固定路径 POST /rbac/user/resetPassword", method);

        Map<String, MenuApiEntity> rows = generateMenuRows(
                new HandlerMethod(new RbacUserController(null, null),
                        RbacUserController.class.getMethod("resetPassword", UserResetPasswordReq.class)),
                "/rbac/user/resetPassword");
        MenuApiEntity entity = rows.get("/rbac/user/resetPassword");
        Assert.assertNotNull("应生成重置密码接口菜单项", entity);
        Assert.assertEquals("用户相关>重置用户密码", entity.getName());
        Assert.assertEquals("父路径应指向用户管理接口节点", "/rbac/user", entity.getParentPath());
        Assert.assertEquals("作为非根子节点应以父权限为准",
                MenuTypeConstant.AuthType.PARENT.getCode(),
                new RbacMenuApiService(null).fillAuthType(1L));
    }

    @SuppressWarnings("unchecked")
    private Map<String, MenuApiEntity> generateMenuRows(HandlerMethod handlerMethod, String pattern) {
        MenuApiGeneratorProcessor processor = new MenuApiGeneratorProcessor();
        Map<RequestMappingInfo, HandlerMethod> handlerMethods = new LinkedHashMap<>();
        handlerMethods.put(RequestMappingInfo.paths(pattern).build(), handlerMethod);
        Field handlerMethodsField = ReflectionUtils.findField(MenuApiGeneratorProcessor.class, "handlerMethods");
        ReflectionUtils.makeAccessible(handlerMethodsField);
        ReflectionUtils.setField(handlerMethodsField, processor, handlerMethods);
        Method process = ReflectionUtils.findMethod(MenuApiGeneratorProcessor.class, "process");
        ReflectionUtils.makeAccessible(process);
        ReflectionUtils.invokeMethod(process, processor);
        Field menuApiMap = ReflectionUtils.findField(MenuApiGeneratorProcessor.class, "menuApiMap");
        ReflectionUtils.makeAccessible(menuApiMap);
        return (Map<String, MenuApiEntity>) ReflectionUtils.getField(menuApiMap, processor);
    }

    private void assertAuthMenu(Method[] methods) {
        for (Method method : methods) {
            Assert.assertNotNull("新增端点应声明 @AuthMenu 以便登记菜单权限: " + method.getName(),
                    method.getAnnotation(AuthMenu.class));
            Assert.assertNotNull("新增端点应声明 @AuthMenuDoc 名称: " + method.getName(),
                    method.getAnnotation(AuthMenuDoc.class));
        }
    }

    @Test
    public void userAddReqCarriesDepartmentAssignmentFields() throws Exception {
        Field primary = UserAddReq.class.getDeclaredField("primaryDeptId");
        Field extras = UserAddReq.class.getDeclaredField("extraDeptIds");
        Assert.assertEquals(Long.class, primary.getType());
        Assert.assertEquals(java.util.List.class, extras.getType());
    }
}
